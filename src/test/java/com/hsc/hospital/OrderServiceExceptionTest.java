package com.hsc.hospital;

import com.hsc.hospital.cache.CacheEvictService;
import com.hsc.hospital.cache.SlotCacheService;
import com.hsc.hospital.common.exception.ArrangeNotFoundException;
import com.hsc.hospital.common.exception.DuplicateOrderException;
import com.hsc.hospital.common.exception.OrderSaveException;
import com.hsc.hospital.common.exception.SlotExhaustedException;
import com.hsc.hospital.entity.po.Arrange;
import com.hsc.hospital.entity.po.Orders;
import com.hsc.hospital.mapper.ArrangeMapper;
import com.hsc.hospital.mapper.DoctorUserMapper;
import com.hsc.hospital.mapper.OrderMapper;
import com.hsc.hospital.service.serviceImpl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceExceptionTest {

    private static final String O_START = "2024-12-25 08:30:00.00";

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

    @InjectMocks
    private OrderServiceImpl orderService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(orderService, "baseMapper", orderMapper);
    }

    @Test
    void addOrder_throwsSlotExhaustedWhenRedisReturnsZero() {
        when(slotCacheService.tryDecrSlot("ar1")).thenReturn(0);

        Orders order = new Orders();
        order.setPId(1);
        order.setOStart(O_START);

        assertThrows(SlotExhaustedException.class, () -> orderService.addOrder(order, "ar1"));
        verify(arrangeMapper, never()).selectArrangeForUpdate(anyString());
    }

    @Test
    void addOrder_throwsArrangeNotFound() {
        when(slotCacheService.tryDecrSlot("ar1")).thenReturn(1);
        when(arrangeMapper.selectArrangeForUpdate("ar1")).thenReturn(null);

        Orders order = new Orders();
        order.setPId(1);
        order.setOStart(O_START);

        assertThrows(ArrangeNotFoundException.class, () -> orderService.addOrder(order, "ar1"));
        verify(slotCacheService).incrSlot("ar1");
    }

    @Test
    void addOrder_throwsDuplicateOrder() {
        Arrange arrange = new Arrange();
        arrange.setArId("ar1");
        arrange.setArTime("2026-06-23");
        arrange.setDId(100);
        arrange.setRemainingSlots(5);

        when(slotCacheService.tryDecrSlot("ar1")).thenReturn(1);
        when(arrangeMapper.selectArrangeForUpdate("ar1")).thenReturn(arrange);
        when(orderMapper.selectList(any())).thenReturn(Collections.singletonList(new Orders()));

        Orders order = new Orders();
        order.setPId(1);
        order.setOStart(O_START);

        assertThrows(DuplicateOrderException.class, () -> orderService.addOrder(order, "ar1"));
        verify(slotCacheService).incrSlot("ar1");
        verify(arrangeMapper, never()).decreaseRemainingSlots(anyString());
    }

    @Test
    void addOrder_throwsOrderSaveExceptionWhenSaveFails() {
        Arrange arrange = new Arrange();
        arrange.setArId("ar1");
        arrange.setArTime("2026-06-23");
        arrange.setDId(100);
        arrange.setRemainingSlots(5);

        when(slotCacheService.tryDecrSlot("ar1")).thenReturn(1);
        when(arrangeMapper.selectArrangeForUpdate("ar1")).thenReturn(arrange);
        when(orderMapper.selectList(any())).thenReturn(Collections.emptyList());
        when(arrangeMapper.decreaseRemainingSlots("ar1")).thenReturn(1);
        when(orderMapper.insert(any(Orders.class))).thenReturn(0);

        Orders order = new Orders();
        order.setPId(1);
        order.setOStart(O_START);

        assertThrows(OrderSaveException.class, () -> orderService.addOrder(order, "ar1"));
        verify(arrangeMapper).increaseRemainingSlots("ar1");
        verify(slotCacheService).incrSlot("ar1");
    }
}
