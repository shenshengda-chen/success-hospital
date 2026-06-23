package com.hsc.hospital;

import com.hsc.hospital.cache.AcquireSlotResult;
import com.hsc.hospital.cache.CacheEvictService;
import com.hsc.hospital.cache.SlotCacheService;
import com.hsc.hospital.common.exception.ArrangeNotFoundException;
import com.hsc.hospital.common.exception.DuplicateOrderException;
import com.hsc.hospital.common.exception.OrderSaveException;
import com.hsc.hospital.common.exception.SlotExhaustedException;
import com.hsc.hospital.entity.convert.OrderConvert;
import com.hsc.hospital.entity.dto.request.AddOrderRequest;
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
import static org.mockito.ArgumentMatchers.eq;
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
    @Mock
    private OrderConvert orderConvert;

    @InjectMocks
    private OrderServiceImpl orderService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(orderService, "baseMapper", orderMapper);
        when(orderConvert.toPo(any(AddOrderRequest.class))).thenAnswer(invocation -> {
            AddOrderRequest request = invocation.getArgument(0);
            Orders order = new Orders();
            order.setPId(request.getPId());
            order.setDId(request.getDId() == null ? 0 : request.getDId());
            order.setOStart(request.getOStart());
            order.setORecord(request.getORecord());
            return order;
        });
    }

    @Test
    void addOrder_throwsSlotExhaustedWhenAcquireReturnsZero() {
        when(slotCacheService.acquireSlot(eq("ar1"), any())).thenReturn(new AcquireSlotResult(0, null));

        assertThrows(SlotExhaustedException.class, () -> orderService.addOrder(buildRequest(), "ar1"));
        verify(arrangeMapper, never()).decreaseRemainingSlots("ar1");
    }

    @Test
    void addOrder_throwsArrangeNotFoundWhenLoaderFails() {
        when(slotCacheService.acquireSlot(eq("ar1"), any())).thenThrow(new ArrangeNotFoundException());

        assertThrows(ArrangeNotFoundException.class, () -> orderService.addOrder(buildRequest(), "ar1"));
        verify(slotCacheService, never()).incrSlot("ar1");
    }

    @Test
    void addOrder_throwsArrangeNotFoundOnFastPathWithoutArrange() {
        when(slotCacheService.acquireSlot(eq("ar1"), any())).thenReturn(new AcquireSlotResult(1, null));
        when(arrangeMapper.selectArrangeForUpdate("ar1")).thenReturn(null);

        assertThrows(ArrangeNotFoundException.class, () -> orderService.addOrder(buildRequest(), "ar1"));
        verify(slotCacheService).incrSlot("ar1");
    }

    @Test
    void addOrder_throwsDuplicateOrder() {
        Arrange arrange = buildArrange();

        when(slotCacheService.acquireSlot(eq("ar1"), any())).thenReturn(new AcquireSlotResult(1, arrange));
        when(orderMapper.selectList(any())).thenReturn(Collections.singletonList(new Orders()));

        assertThrows(DuplicateOrderException.class, () -> orderService.addOrder(buildRequest(), "ar1"));
        verify(slotCacheService).incrSlot("ar1");
        verify(arrangeMapper, never()).decreaseRemainingSlots("ar1");
    }

    @Test
    void addOrder_throwsOrderSaveExceptionWhenSaveFails() {
        Arrange arrange = buildArrange();

        when(slotCacheService.acquireSlot(eq("ar1"), any())).thenReturn(new AcquireSlotResult(1, arrange));
        when(orderMapper.selectList(any())).thenReturn(Collections.emptyList());
        when(arrangeMapper.decreaseRemainingSlots("ar1")).thenReturn(1);
        when(orderMapper.insert(any(Orders.class))).thenReturn(0);

        assertThrows(OrderSaveException.class, () -> orderService.addOrder(buildRequest(), "ar1"));
        verify(arrangeMapper).increaseRemainingSlots("ar1");
        verify(slotCacheService).incrSlot("ar1");
    }

    private Arrange buildArrange() {
        Arrange arrange = new Arrange();
        arrange.setArId("ar1");
        arrange.setArTime("2026-06-23");
        arrange.setDId(100);
        arrange.setRemainingSlots(5);
        return arrange;
    }

    private AddOrderRequest buildRequest() {
        AddOrderRequest request = new AddOrderRequest();
        request.setPId(1);
        request.setOStart(O_START);
        return request;
    }
}
