package com.hsc.hospital.aspect;

import com.hsc.hospital.aspect.annotation.RateLimit;
import com.hsc.hospital.aspect.annotation.RateLimitIdSource;
import com.hsc.hospital.aspect.util.RateLimitKeyResolver;
import com.hsc.hospital.aspect.util.RateLimitUtils;
import com.hsc.hospital.common.R;
import com.hsc.hospital.common.exception.ErrorCode;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RateLimitAspectTest {

    @InjectMocks
    private RateLimitAspect rateLimitAspect;

    @Mock
    private RateLimitKeyResolver keyResolver;

    @Mock
    private ProceedingJoinPoint joinPoint;

    @Mock
    private MethodSignature methodSignature;

    @Test
    public void testRateLimitAspect_Pass() throws Throwable {
        Method method = this.getClass().getMethod("dummyMethod");
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(method);
        when(joinPoint.proceed()).thenReturn("success");

        when(keyResolver.resolveBucketKey(any(), any())).thenReturn("bucketKey_pass");

        Object result = rateLimitAspect.around(joinPoint);
        assertEquals("success", result);
        rateLimitAspect.rateLimitPointcut(); // Just for coverage
    }

    @Test
    public void testRateLimitAspect_Fail() throws Throwable {
        Method method = this.getClass().getMethod("dummyMethodFail");
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(method);

        when(keyResolver.resolveBucketKey(any(), any())).thenReturn("bucketKey_fail");
        
        // deplete the bucket
        RateLimitUtils.tryAcquire("bucketKey_fail", 1);
        RateLimitUtils.tryAcquire("bucketKey_fail", 1);

        Object result = rateLimitAspect.around(joinPoint);
        assertTrue(result instanceof R);
        R<?> r = (R<?>) result;
        assertEquals(ErrorCode.RATE_LIMITED.getCode(), r.getStatus());
    }

    @RateLimit(qps = 10, message = "Limited", idSource = RateLimitIdSource.REQUEST_PARAM, idKey = "dummy")
    public void dummyMethod() {}

    @RateLimit(qps = 1, message = "Limited", idSource = RateLimitIdSource.REQUEST_PARAM, idKey = "dummy")
    public void dummyMethodFail() {}
}
