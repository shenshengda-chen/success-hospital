package com.hsc.hospital.cache;

public final class CacheKeyConstants {

    private static final String PREFIX = "hospital:";

    private CacheKeyConstants() {
    }

    public static String sectionList() {
        return PREFIX + "section:list";
    }

    public static String doctorBySection(String section) {
        return PREFIX + "doctor:section:" + section;
    }

    public static String arrange(String arTime, String section) {
        return PREFIX + "arrange:" + arTime + ":" + section;
    }

    public static String noticeList(String targetType) {
        return PREFIX + "notice:list:" + targetType;
    }

    public static String slot(String arId) {
        return PREFIX + "slot:" + arId;
    }

    public static String slotLock(String arId) {
        return PREFIX + "lock:slot:" + arId;
    }
}
