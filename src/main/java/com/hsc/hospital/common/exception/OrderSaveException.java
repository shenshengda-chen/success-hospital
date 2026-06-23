package com.hsc.hospital.common.exception;

public class OrderSaveException extends BusinessException {

    public OrderSaveException() {
        super(ErrorCode.ORDER_SAVE_FAILED);
    }
}
