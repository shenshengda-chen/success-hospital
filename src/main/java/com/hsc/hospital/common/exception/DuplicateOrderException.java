package com.hsc.hospital.common.exception;

public class DuplicateOrderException extends BusinessException {

    public DuplicateOrderException() {
        super(ErrorCode.DUPLICATE_ORDER);
    }
}
