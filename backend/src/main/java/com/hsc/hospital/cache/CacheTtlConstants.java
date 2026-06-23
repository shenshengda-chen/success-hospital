package com.hsc.hospital.cache;

public final class CacheTtlConstants {

    public static final long SECTION_LIST = 24 * 3600L;
    public static final long DOCTOR_SECTION = 3600L;
    public static final long ARRANGE = 30 * 60L;
    public static final long NOTICE_LIST = 10 * 60L;

    private CacheTtlConstants() {
    }
}
