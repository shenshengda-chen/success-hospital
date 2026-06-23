package com.hsc.hospital.service.serviceImpl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hsc.hospital.cache.CacheEvictService;
import com.hsc.hospital.cache.AcquireSlotResult;
import com.hsc.hospital.cache.SlotCacheService;
import com.hsc.hospital.cache.SlotSnapshot;
import com.hsc.hospital.common.exception.ArrangeNotFoundException;
import com.hsc.hospital.common.exception.DuplicateOrderException;
import com.hsc.hospital.common.exception.OrderSaveException;
import com.hsc.hospital.common.exception.SlotExhaustedException;
import com.hsc.hospital.entity.convert.OrderConvert;
import com.hsc.hospital.entity.dto.request.AddOrderRequest;
import com.hsc.hospital.entity.dto.request.UpdateOrderRequest;
import com.hsc.hospital.entity.po.Arrange;
import com.hsc.hospital.entity.po.Doctor;
import com.hsc.hospital.entity.po.Orders;
import com.hsc.hospital.entity.vo.OrderArrangeVo;
import com.hsc.hospital.entity.vo.OrderVo;
import com.hsc.hospital.entity.vo.OrdersPageVo;
import com.hsc.hospital.mapper.ArrangeMapper;
import com.hsc.hospital.mapper.DoctorUserMapper;
import com.hsc.hospital.mapper.OrderMapper;
import com.hsc.hospital.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service("OrderService")
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Orders> implements OrderService {

    private final OrderMapper orderMapper;

    private final ArrangeMapper arrangeMapper;

    private final DoctorUserMapper doctorUserMapper;

    private final SlotCacheService slotCacheService;

    private final CacheEvictService cacheEvictService;

    private final OrderConvert orderConvert;

    @Override
    public OrdersPageVo findOrdersPages(Integer pageNum, Integer pageSize, String query) {
        Page<Orders> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Orders> lambdaQuery = Wrappers.<Orders>lambdaQuery()
                .like(Orders::getPId, query);

        IPage<Orders> iPage = this.page(page, lambdaQuery);

        OrdersPageVo pageVo = new OrdersPageVo();
        pageVo.populatePage(iPage, orderConvert.toVoList(iPage.getRecords()));

        return pageVo;
    }

    @Override
    public Boolean deleteOrder(Integer oId) {
        return this.removeById(oId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addOrder(AddOrderRequest request, String arId) {
        Orders order = orderConvert.toPo(request);

        AcquireSlotResult acquired = slotCacheService.acquireSlot(arId, id -> {
            Arrange lockedArrange = arrangeMapper.selectArrangeForUpdate(id);
            if (lockedArrange == null) {
                throw new ArrangeNotFoundException();
            }
            return SlotSnapshot.from(lockedArrange);
        });

        if (!acquired.isSuccess()) {
            throw new SlotExhaustedException();
        }

        Arrange arrange = acquired.getArrange();
        if (arrange == null) {
            arrange = arrangeMapper.selectArrangeForUpdate(arId);
            if (arrange == null) {
                slotCacheService.incrSlot(arId);
                throw new ArrangeNotFoundException();
            }
        }

        if (arrange.getRemainingSlots() <= 0) {
            slotCacheService.incrSlot(arId);
            throw new SlotExhaustedException();
        }

        String oStart = order.getOStart().substring(0, 22);
        List<Orders> existOrders = lambdaQuery()
                .eq(Orders::getPId, order.getPId())
                .eq(Orders::getOStart, oStart)
                .eq(Orders::getOState, 0)
                .list();

        if (CollUtil.isNotEmpty(existOrders)) {
            slotCacheService.incrSlot(arId);
            throw new DuplicateOrderException();
        }

        int updateCount = arrangeMapper.decreaseRemainingSlots(arId);
        if (updateCount == 0) {
            slotCacheService.incrSlot(arId);
            throw new SlotExhaustedException();
        }

        order.setOId(RandomUtil.randomInt(1000, 9999));
        order.setOState(0);
        order.setOPriceState(0);
        order.setOStart(oStart);

        boolean saveResult = this.save(order);
        if (!saveResult) {
            arrangeMapper.increaseRemainingSlots(arId);
            slotCacheService.incrSlot(arId);
            throw new OrderSaveException();
        }

        evictArrangeCache(arrange);
    }

    private void evictArrangeCache(Arrange arrange) {
        Doctor doctor = doctorUserMapper.selectById(arrange.getDId());
        if (doctor != null) {
            cacheEvictService.evictArrange(arrange.getArTime(), doctor.getDSection());
        }
    }

    @Override
    public List<OrderVo> findOrderByPid(Integer pId) {
        return orderConvert.toVoList(orderMapper.findOrderByPid(pId));
    }

    @Override
    public Orders findOrderByOid(Integer oId) {
        return orderMapper.findOrderByOid(oId);
    }

    @Override
    public List<OrderVo> findOrderByNull(Integer dId, String oStart) {
        return orderConvert.toVoList(orderMapper.findOrderByNull(dId, oStart));
    }

    @Override
    public Boolean updateOrder(UpdateOrderRequest request) {
        Orders orders = orderConvert.toPo(request);
        orders.setOState(1);
        orders.setOEnd(DateUtil.now());
        return this.updateById(orders);
    }

    @Override
    public Boolean updatePrice(Integer oId) {
        return lambdaUpdate()
                .set(Orders::getOPriceState, 1)
                .set(Orders::getOTotalPrice, 0.00)
                .update();
    }

    @Override
    public OrdersPageVo findOrderFinish(
            Integer pageNum, Integer pageSize, String pid, Integer dId
    ) {
        Page<Orders> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Orders> lambdaQuery = Wrappers.<Orders>lambdaQuery()
                .like(Orders::getPId, pid)
                .eq(Orders::getDId, dId)
                .eq(Orders::getOState, 1)
                .orderByDesc(Orders::getOState);

        IPage<Orders> iPage = this.page(page, lambdaQuery);

        OrdersPageVo pageVo = new OrdersPageVo();
        pageVo.populatePage(iPage, orderConvert.toVoList(iPage.getRecords()));

        return pageVo;
    }

    @Override
    public OrdersPageVo findOrderByDid(
            Integer pageNum, Integer pageSize, String pId, Integer dId
    ) {
        Page<Orders> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Orders> lambdaQuery = Wrappers.<Orders>lambdaQuery()
                .like(Orders::getPId, pId)
                .eq(Orders::getDId, dId)
                .orderByDesc(Orders::getOState);

        IPage<Orders> iPage = this.page(page, lambdaQuery);

        OrdersPageVo pageVo = new OrdersPageVo();
        pageVo.populatePage(iPage, orderConvert.toVoList(iPage.getRecords()));

        return pageVo;
    }

    @Override
    public Integer countOrderPeople(String oStart) {
        return orderMapper.orderPeople(oStart);
    }

    @Override
    public Integer countOrderPeopleByDid(String oStart, Integer dId) {
        return orderMapper.orderPeopleByDid(oStart, dId);
    }

    public List<OrderVo> countOrderGender() {
        return orderConvert.toVoList(orderMapper.orderGender());
    }

    public Boolean updateOrderByAdd(UpdateOrderRequest request) {
        Orders order = orderConvert.toPo(request);
        if (orderMapper.updateOrderByAdd(order) == 0) {
            return Boolean.FALSE;
        }

        return Boolean.TRUE;
    }

    public Boolean findTotalPrice(int oId) {
        Orders order = this.getById(oId);
        if (order.getOTotalPrice() != 0.00) {
            order.setOPriceState(0);

            this.updateById(order);
            return Boolean.TRUE;
        }

        return Boolean.FALSE;
    }

    @Override
    public OrderArrangeVo findOrderTime(String arId) {
        Arrange arrange = arrangeMapper.selectById(arId);

        OrderArrangeVo orderArrangeVo = new OrderArrangeVo();
        orderArrangeVo.setOrderDate(arrange.getArTime());

        return orderArrangeVo;
    }

    @Override
    public List<OrderVo> countOrderSection() {
        LocalDate beginDate = LocalDate.now().minusDays(20);
        String startTime = beginDate.format(DateTimeFormatter.ofPattern(DatePattern.NORM_DATE_PATTERN));
        String endTime = DateUtil.now();

        return orderConvert.toVoList(this.orderMapper.orderSection(startTime, endTime));
    }
}
