package com.hsc.hospital.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hsc.hospital.cache.CacheEvictService;
import com.hsc.hospital.cache.SlotCacheService;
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
import com.hsc.hospital.service.serviceImpl.OrderServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceImplTest {

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private ArrangeMapper arrangeMapper;

    @Mock
    private DoctorUserMapper doctorUserMapper;

    @Mock
    private SlotCacheService slotCacheService;

    @Mock
    private CacheEvictService cacheEvictService;

    @Mock
    private OrderConvert orderConvert;

    @InjectMocks
    @Spy
    private OrderServiceImpl orderService;

    @Test
    public void testDeleteOrder() {
        doReturn(true).when(orderService).removeById(1);
        Boolean result = orderService.deleteOrder(1);
        assertTrue(result);
    }

    @Test
    public void testFindOrderByPid() {
        Orders order = new Orders();
        when(orderMapper.findOrderByPid(1)).thenReturn(Collections.singletonList(order));
        
        OrderVo vo = new OrderVo();
        when(orderConvert.toVoList(anyList())).thenReturn(Collections.singletonList(vo));
        
        List<OrderVo> result = orderService.findOrderByPid(1);
        assertEquals(1, result.size());
    }

    @Test
    public void testFindOrderByOid() {
        Orders order = new Orders();
        order.setOId(1);
        when(orderMapper.findOrderByOid(1)).thenReturn(order);
        Orders result = orderService.findOrderByOid(1);
        assertNotNull(result);
        assertEquals(1, result.getOId());
    }

    @Test
    public void testUpdateOrder() {
        UpdateOrderRequest req = new UpdateOrderRequest();
        Orders order = new Orders();
        when(orderConvert.toPo(req)).thenReturn(order);
        doReturn(true).when(orderService).updateById(order);

        Boolean res = orderService.updateOrder(req);
        assertTrue(res);
        assertEquals(1, order.getOState());
        assertNotNull(order.getOEnd());
    }

    @Test
    public void testCountOrderPeople() {
        when(orderMapper.orderPeople("2026-06-24")).thenReturn(10);
        Integer res = orderService.countOrderPeople("2026-06-24");
        assertEquals(10, res);
    }
    
    @Test
    public void testCountOrderPeopleByDid() {
        when(orderMapper.orderPeopleByDid("2026-06-24", 1)).thenReturn(5);
        Integer res = orderService.countOrderPeopleByDid("2026-06-24", 1);
        assertEquals(5, res);
    }

    @Test
    public void testFindOrderTime() {
        Arrange arrange = new Arrange();
        arrange.setArTime("2026-06-24");
        when(arrangeMapper.selectById("A1")).thenReturn(arrange);
        
        OrderArrangeVo vo = orderService.findOrderTime("A1");
        assertNotNull(vo);
        assertEquals("2026-06-24", vo.getOrderDate());
    }

    @Test
    public void testFindTotalPrice() {
        Orders order = new Orders();
        order.setOTotalPrice(100.0);
        doReturn(order).when(orderService).getById(1);
        doReturn(true).when(orderService).updateById(order);
        
        Boolean res = orderService.findTotalPrice(1);
        assertTrue(res);
        assertEquals(0, order.getOPriceState());
    }

    @Test
    public void testFindOrdersPages() {
        IPage<Orders> page = new Page<>();
        page.setRecords(Collections.singletonList(new Orders()));
        
        doReturn(page).when(orderService).page(any(Page.class), any(LambdaQueryWrapper.class));
        when(orderConvert.toVoList(anyList())).thenReturn(Collections.emptyList());
        
        OrdersPageVo result = orderService.findOrdersPages(1, 10, "query");
        assertNotNull(result);
    }
}
