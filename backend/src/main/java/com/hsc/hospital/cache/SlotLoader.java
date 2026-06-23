package com.hsc.hospital.cache;

@FunctionalInterface
public interface SlotLoader {

    SlotSnapshot load(String arId);
}
