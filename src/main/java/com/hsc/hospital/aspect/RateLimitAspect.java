package com.hsc.hospital.aspect;

import com.hsc.hospital.aspect.annotation.RateLimit;
import com.hsc.hospital.aspect.util.RateLimitKeyResolver;
import com.hsc.hospital.aspect.util.RateLimitUtils;
import com.hsc.hospital.common.R;
import com.hsc.hospital.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * 按用户 ID 维度的限流切面
 */
@Slf4j
@Aspect
@Component
@Order(1)
@RequiredArgsConstructor
public class RateLimitAspect {

    private final RateLimitKeyResolver keyResolver;

    @Pointcut("@annotation(com.hsc.hospital.aspect.annotation.RateLimit)")
    public void rateLimitPointcut() {}

    @Around("rateLimitPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RateLimit rateLimit = method.getAnnotation(RateLimit.class);

        String bucketKey = keyResolver.resolveBucketKey(joinPoint, rateLimit);
        if (!RateLimitUtils.tryAcquire(bucketKey, rateLimit.qps())) {
            log.warn("用户限流: key={}, qps={}", bucketKey, rateLimit.qps());
            return R.fail(ErrorCode.RATE_LIMITED.getCode(), rateLimit.message());
        }
        return joinPoint.proceed();
    }
}
