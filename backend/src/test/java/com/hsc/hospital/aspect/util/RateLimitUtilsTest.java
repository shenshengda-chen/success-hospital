package com.hsc.hospital.aspect.util;

import com.hsc.hospital.aspect.annotation.RateLimit;
import com.hsc.hospital.aspect.annotation.RateLimitIdSource;
import com.hsc.hospital.utils.JwtUtil;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class RateLimitUtilsTest {

    @Test
    public void testRateLimitUtils() throws InterruptedException {
        String key = "testKey";
        // qps = 2
        assertTrue(RateLimitUtils.tryAcquire(key, 2));
        assertTrue(RateLimitUtils.tryAcquire(key, 2));
        assertFalse(RateLimitUtils.tryAcquire(key, 2));
        
        Thread.sleep(1000); // Wait for refill
        assertTrue(RateLimitUtils.tryAcquire(key, 2));
    }

    @Test
    public void testRateLimitKeyResolver_RequestParam() throws Exception {
        RateLimitKeyResolver resolver = new RateLimitKeyResolver();
        
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setParameter("userId", "123");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        
        ProceedingJoinPoint jp = mock(ProceedingJoinPoint.class);
        MethodSignature signature = mock(MethodSignature.class);
        when(jp.getSignature()).thenReturn(signature);
        when(signature.getMethod()).thenReturn(this.getClass().getMethod("dummyMethodParam"));
        when(signature.getDeclaringTypeName()).thenReturn("RateLimitUtilsTest");
        when(signature.getName()).thenReturn("dummyMethodParam");

        RateLimit rateLimit = this.getClass().getMethod("dummyMethodParam").getAnnotation(RateLimit.class);
        String bucket = resolver.resolveBucketKey(jp, rateLimit);
        assertEquals("RateLimitUtilsTest.dummyMethodParam:userId:123", bucket);
        
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    public void testRateLimitKeyResolver_JWT() throws Exception {
        RateLimitKeyResolver resolver = new RateLimitKeyResolver();
        
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("token", JwtUtil.generateToken(java.util.Collections.singletonMap("userId", "456")));
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        
        ProceedingJoinPoint jp = mock(ProceedingJoinPoint.class);
        MethodSignature signature = mock(MethodSignature.class);
        when(jp.getSignature()).thenReturn(signature);
        when(signature.getMethod()).thenReturn(this.getClass().getMethod("dummyMethodJwt"));
        when(signature.getDeclaringTypeName()).thenReturn("RateLimitUtilsTest");
        when(signature.getName()).thenReturn("dummyMethodJwt");

        RateLimit rateLimit = this.getClass().getMethod("dummyMethodJwt").getAnnotation(RateLimit.class);
        String bucket = resolver.resolveBucketKey(jp, rateLimit);
        assertEquals("RateLimitUtilsTest.dummyMethodJwt:userId:456", bucket);
        
        RequestContextHolder.resetRequestAttributes();
    }

    static class DummyArg {
        public String getUserId() { return "789"; }
    }

    @Test
    public void testRateLimitKeyResolver_MethodArg() throws Exception {
        RateLimitKeyResolver resolver = new RateLimitKeyResolver();
        
        ProceedingJoinPoint jp = mock(ProceedingJoinPoint.class);
        MethodSignature signature = mock(MethodSignature.class);
        when(jp.getSignature()).thenReturn(signature);
        when(signature.getMethod()).thenReturn(this.getClass().getMethod("dummyMethodArg", DummyArg.class));
        when(signature.getDeclaringTypeName()).thenReturn("RateLimitUtilsTest");
        when(signature.getName()).thenReturn("dummyMethodArg");
        when(jp.getArgs()).thenReturn(new Object[]{new DummyArg()});

        RateLimit rateLimit = this.getClass().getMethod("dummyMethodArg", DummyArg.class).getAnnotation(RateLimit.class);
        String bucket = resolver.resolveBucketKey(jp, rateLimit);
        assertEquals("RateLimitUtilsTest.dummyMethodArg:userId:789", bucket);
    }

    @RateLimit(qps = 10, idSource = RateLimitIdSource.REQUEST_PARAM, idKey = "userId")
    public void dummyMethodParam() {}

    @RateLimit(qps = 10, idSource = RateLimitIdSource.JWT, idKey = "userId")
    public void dummyMethodJwt() {}

    @RateLimit(qps = 10, idSource = RateLimitIdSource.METHOD_ARG, idKey = "userId")
    public void dummyMethodArg(DummyArg arg) {}
}
