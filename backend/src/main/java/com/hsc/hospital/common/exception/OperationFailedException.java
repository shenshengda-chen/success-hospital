package com.hsc.hospital.common.exception;

public class OperationFailedException extends BusinessException {

    public OperationFailedException() {
        super(ErrorCode.OPERATION_FAILED);
    }

    public OperationFailedException(String customMsg) {
        super(ErrorCode.OPERATION_FAILED, customMsg);
    }
}
