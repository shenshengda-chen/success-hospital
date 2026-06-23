package com.hsc.hospital.cache;

import com.hsc.hospital.entity.po.Arrange;
import lombok.Value;

@Value
public class SlotSnapshot {

    int remaining;
    String arTime;
    Arrange arrange;

    public static SlotSnapshot from(Arrange arrange) {
        return new SlotSnapshot(arrange.getRemainingSlots(), arrange.getArTime(), arrange);
    }
}
