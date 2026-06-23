package com.hsc.hospital.common.exception;

public class ArrangeNotFoundException extends BusinessException {

    public ArrangeNotFoundException() {
        super(ErrorCode.ARRANGE_NOT_FOUND);
    }
}
