package com.hsc.hospital.aspect.annotation;

import java.lang.annotation.*;

/**
 * 按用户 ID 维度的接口限流注解（令牌桶）
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {

    /** 每秒允许调用次数（令牌桶容量上限） */
    int qps() default 5;

    /** 限流提示文案 */
    String message() default "接口调用过于频繁，请稍后再试";

    /** 用户 ID 从哪里取 */
    RateLimitIdSource idSource();

    /**
     * 用户标识字段名：
     * JWT claim / RequestParam 名 / POJO 字段名（如 pId、dId、aId）
     */
    String idKey();
}
