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
import com.hsc.hospital.entity.po.Arrange;
import com.hsc.hospital.entity.po.Orders;
import com.hsc.hospital.entity.vo.OrderArrangeVo;
import com.hsc.hospital.entity.vo.OrdersPageVo;
import com.hsc.hospital.mapper.ArrangeMapper;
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
    @Override
    public OrdersPageVo findOrdersPages(Integer pageNum, Integer pageSize, String query) {
        //分页条件
        Page<Orders> page = new Page<>(pageNum, pageSize);

        //查询条件
        LambdaQueryWrapper<Orders> lambdaQuery = Wrappers.<Orders>lambdaQuery()
                .like(Orders::getPId, query);

        //分页查询
        IPage<Orders> iPage = this.page(page, lambdaQuery);

        //组装分页结果
        OrdersPageVo pageVo = new OrdersPageVo();
        pageVo.populatePage(iPage);

        return pageVo;
    }
    @Override
    public Boolean deleteOrder(Integer oId) {
        return this.removeById(oId);
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean addOrder(Orders order, String arId) {
        // 1. 使用悲观锁查询排班信息（FOR UPDATE会锁定该行）
        Arrange arrange = arrangeMapper.selectArrangeForUpdate(arId);
        if (arrange == null) {
            throw new RuntimeException("排班信息不存在");
        }

        // 2. 检查剩余号源
        if (arrange.getRemainingSlots() <= 0) {
            return Boolean.FALSE; // 号源已满
        }

        String oStart = order.getOStart().substring(0, 22);
        // 3. 查询患者当前时间段是否有未诊断的挂号单
        List<Orders> existOrders = lambdaQuery()
                .eq(Orders::getPId, order.getPId())
                .eq(Orders::getOStart, oStart)
                .eq(Orders::getOState, 0)
                .list();

        if(CollUtil.isNotEmpty(existOrders)){
            return Boolean.FALSE;
        }

        // 4. 扣减号源（此时其他线程被阻塞）
        int updateCount = arrangeMapper.decreaseRemainingSlots(arId);
        if (updateCount == 0) {
            // 扣减失败，说明号源已被其他线程占用
            return Boolean.FALSE;
        }

        // 5. 创建挂号单
        order.setOId(RandomUtil.randomInt(1000, 9999));
        order.setOState(0);
        order.setOPriceState(0);
        order.setOStart(oStart);

        boolean saveResult = this.save(order);
        if (!saveResult) {
            // 挂号单保存失败，回滚号源
            arrangeMapper.increaseRemainingSlots(arId);
            throw new RuntimeException("挂号单保存失败");
        }

        return Boolean.TRUE;
    }
    @Override
    public List<Orders> findOrderByPid(Integer pId) {
        return orderMapper.findOrderByPid(pId);
    }
    @Override
    public Orders findOrderByOid(Integer oId) {
        return orderMapper.findOrderByOid(oId);
    }
    @Override
    public List<Orders> findOrderByNull(Integer dId, String oStart) {
        return orderMapper.findOrderByNull(dId, oStart);
    }
    @Override
    public Boolean updateOrder(Orders orders) {
        //设置挂号单状态
        orders.setOState(1);

        //设置挂号单结束时间
        orders.setOEnd(DateUtil.now());

        //更新
        return this.updateById(orders);
    }
    @Override
    public Boolean updatePrice(Integer oId) {
        return lambdaUpdate()
                //更新缴费状态1
                .set(Orders::getOPriceState, 1)
                //更新费用0
                .set(Orders::getOTotalPrice, 0.00)
                .update();
    }
    @Override
    public OrdersPageVo findOrderFinish(
            Integer pageNum, Integer pageSize, String pid, Integer dId
    ) {
        //分页条件
        Page<Orders> page = new Page<>(pageNum, pageSize);

        //查询条件
        LambdaQueryWrapper<Orders> lambdaQuery = Wrappers.<Orders>lambdaQuery()
                //模糊匹配病患id
                .like(Orders::getPId, pid)
                //医生id
                .eq(Orders::getDId, dId)
                //状态1
                .eq(Orders::getOState, 1)
                //按状态降序
                .orderByDesc(Orders::getOState);

        //分页查询
        IPage<Orders> iPage = this.page(page, lambdaQuery);

        //组装结果
        OrdersPageVo pageVo = new OrdersPageVo();
        pageVo.populatePage(iPage);

        return pageVo;
    }
    public OrdersPageVo findOrderByDid(
            Integer pageNum, Integer pageSize, String pId, Integer dId
    ) {
        //分页条件
        Page<Orders> page = new Page<>(pageNum, pageSize);

        //查询条件
        LambdaQueryWrapper<Orders> lambdaQuery = Wrappers.<Orders>lambdaQuery()
                //模糊匹配病患id
                .like(Orders::getPId, pId)
                //医生id
                .eq(Orders::getDId, dId)
                //按状态降序
                .orderByDesc(Orders::getOState);

        //分页查询
        IPage<Orders> iPage = this.page(page, lambdaQuery);

        //组装结果
        OrdersPageVo pageVo = new OrdersPageVo();
        pageVo.populatePage(iPage);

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

    public List<String> countOrderGender() {
        return orderMapper.orderGender();
    }

    public Boolean updateOrderByAdd(Orders order) {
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
        //查询排班信息
        Arrange arrange = arrangeMapper.selectById(arId);

        OrderArrangeVo orderArrangeVo = new OrderArrangeVo();
        orderArrangeVo.setOrderDate(arrange.getArTime());

        return orderArrangeVo;
    }

    @Override
    public List<String> countOrderSection() {
        //过去20天开始时间
        LocalDate beginDate = LocalDate.now().minusDays(20);
        String startTime = beginDate.format(DateTimeFormatter.ofPattern(DatePattern.NORM_DATE_PATTERN));
        String endTime = DateUtil.now();

        return this.orderMapper.orderSection(startTime, endTime);
    }
}
