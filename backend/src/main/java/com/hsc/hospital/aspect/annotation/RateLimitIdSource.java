package com.hsc.hospital.aspect.annotation;

/**
 * 限流用户标识来源
 */
public enum RateLimitIdSource {
    /** 从 Header token 解析 JWT claim */
    JWT,
    /** 从 @RequestParam 读取，用于 login 等无 token 场景 */
    REQUEST_PARAM,
    /** 从方法 POJO 参数字段读取 */
    METHOD_ARG
}
