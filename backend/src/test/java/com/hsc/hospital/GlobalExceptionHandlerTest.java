package com.hsc.hospital;

import com.hsc.hospital.common.R;
import com.hsc.hospital.common.exception.BusinessException;
import com.hsc.hospital.common.exception.DuplicateOrderException;
import com.hsc.hospital.common.exception.ErrorCode;
import com.hsc.hospital.common.exception.GlobalExceptionHandler;
import com.hsc.hospital.common.exception.SlotExhaustedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void handleBusiness_returnsBusinessMessage() {
        R<?> response = handler.handleBusiness(new SlotExhaustedException());
        assertEquals(ErrorCode.SLOT_EXHAUSTED.getCode(), response.getStatus());
        assertEquals("号源已满", response.getMsg());
        assertEquals(Boolean.FALSE, response.getData());
    }

    @Test
    void handleBusiness_duplicateOrder() {
        R<?> response = handler.handleBusiness(new DuplicateOrderException());
        assertEquals(ErrorCode.DUPLICATE_ORDER.getCode(), response.getStatus());
        assertEquals("当前时间段存在未诊断的挂号单", response.getMsg());
    }

    @Test
    void handleUnknown_hidesInternalDetails() {
        R<?> response = handler.handleUnknown(new RuntimeException("jdbc connection refused"));
        assertEquals(ErrorCode.INTERNAL_ERROR.getCode(), response.getStatus());
        assertEquals(ErrorCode.INTERNAL_ERROR.getMessage(), response.getMsg());
        assertFalse(response.getMsg().contains("jdbc"));
    }

    @Test
    void businessException_customMessage() {
        BusinessException ex = new BusinessException(ErrorCode.OPERATION_FAILED, "自定义失败");
        R<?> response = handler.handleBusiness(ex);
        assertEquals(ErrorCode.OPERATION_FAILED.getCode(), response.getStatus());
        assertEquals("自定义失败", response.getMsg());
    }
}
