package com.hsc.hospital.common.exception;

public class SlotExhaustedException extends BusinessException {

    public SlotExhaustedException() {
        super(ErrorCode.SLOT_EXHAUSTED);
    }
}
