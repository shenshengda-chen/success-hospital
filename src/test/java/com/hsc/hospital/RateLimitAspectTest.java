package com.hsc.hospital;

import com.hsc.hospital.aspect.RateLimitAspect;
import com.hsc.hospital.aspect.annotation.RateLimit;
import com.hsc.hospital.aspect.annotation.RateLimitIdSource;
import com.hsc.hospital.aspect.util.RateLimitKeyResolver;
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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RateLimitAspectTest {

    @Mock
    private RateLimitKeyResolver keyResolver;

    @Mock
    private ProceedingJoinPoint joinPoint;

    @Mock
    private MethodSignature methodSignature;

    @InjectMocks
    private RateLimitAspect rateLimitAspect;

    @Test
    void around_allowsFirstRequestAndBlocksSecond() throws Throwable {
        String bucketKey = "test.aspect:pId:" + UUID.randomUUID();
        Method method = RateLimitAspectTest.class.getDeclaredMethod("limitedStub");
        RateLimit rateLimit = method.getAnnotation(RateLimit.class);

        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getMethod()).thenReturn(method);
        when(keyResolver.resolveBucketKey(joinPoint, rateLimit)).thenReturn(bucketKey);
        when(joinPoint.proceed()).thenReturn(R.ok(Boolean.TRUE));

        Object first = rateLimitAspect.around(joinPoint);
        assertSame(Boolean.TRUE, ((R<?>) first).getData());
        verify(joinPoint).proceed();

        Object second = rateLimitAspect.around(joinPoint);
        R<?> limited = (R<?>) second;
        assertEquals(ErrorCode.RATE_LIMITED.getCode(), limited.getStatus());
        assertEquals("测试限流", limited.getMsg());
    }

    @RateLimit(qps = 1, idSource = RateLimitIdSource.REQUEST_PARAM, idKey = "pId", message = "测试限流")
    private void limitedStub() {
    }
}
