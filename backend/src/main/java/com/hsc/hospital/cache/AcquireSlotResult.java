package com.hsc.hospital.cache;

import com.hsc.hospital.entity.po.Arrange;
import lombok.Value;

@Value
public class AcquireSlotResult {

    int slotResult;
    Arrange arrange;

    public boolean isSuccess() {
        return slotResult == 1;
    }
}
