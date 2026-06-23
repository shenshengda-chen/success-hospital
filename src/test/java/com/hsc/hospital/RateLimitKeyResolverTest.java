package com.hsc.hospital;

import com.hsc.hospital.aspect.annotation.RateLimit;
import com.hsc.hospital.aspect.annotation.RateLimitIdSource;
import com.hsc.hospital.aspect.util.RateLimitKeyResolver;
import com.hsc.hospital.entity.dto.request.AddPatientRequest;
import com.hsc.hospital.utils.JwtUtil;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RateLimitKeyResolverTest {

    @Mock
    private ProceedingJoinPoint joinPoint;

    @Mock
    private MethodSignature methodSignature;

    private final RateLimitKeyResolver resolver = new RateLimitKeyResolver();

    @BeforeEach
    void setUp() {
        when(joinPoint.getSignature()).thenReturn(methodSignature);
        when(methodSignature.getDeclaringTypeName()).thenReturn("com.hsc.hospital.controller.PatientUserController");
        when(methodSignature.getName()).thenReturn("login");
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void resolveBucketKey_fromRequestParam() throws NoSuchMethodException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setParameter("pId", "100");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        RateLimit rateLimit = loginMethod().getAnnotation(RateLimit.class);
        String bucketKey = resolver.resolveBucketKey(joinPoint, rateLimit);

        assertTrue(bucketKey.contains(":pId:100"));
    }

    @Test
    void resolveBucketKey_fromJwtClaim() throws NoSuchMethodException {
        Map<String, String> claims = new HashMap<>();
        claims.put("pId", "200");
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("token", JwtUtil.generateToken(claims));
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        RateLimit rateLimit = addOrderMethod().getAnnotation(RateLimit.class);
        String bucketKey = resolver.resolveBucketKey(joinPoint, rateLimit);

        assertTrue(bucketKey.contains(":pId:200"));
    }

    @Test
    void resolveBucketKey_fromMethodArg() throws NoSuchMethodException {
        AddPatientRequest request = new AddPatientRequest();
        request.setPId(300);
        when(joinPoint.getArgs()).thenReturn(new Object[]{request});

        RateLimit rateLimit = addPatientMethod().getAnnotation(RateLimit.class);
        String bucketKey = resolver.resolveBucketKey(joinPoint, rateLimit);

        assertTrue(bucketKey.contains(":pId:300"));
    }

    @Test
    void resolveBucketKey_fallsBackToIpWhenUserMissing() throws NoSuchMethodException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("192.168.1.10");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        RateLimit rateLimit = loginMethod().getAnnotation(RateLimit.class);
        String bucketKey = resolver.resolveBucketKey(joinPoint, rateLimit);

        assertTrue(bucketKey.contains(":pId:ip:192.168.1.10"));
    }

    @RateLimit(qps = 10, idSource = RateLimitIdSource.REQUEST_PARAM, idKey = "pId")
    private void loginStub() {
    }

    @RateLimit(qps = 30, idSource = RateLimitIdSource.JWT, idKey = "pId")
    private void addOrderStub() {
    }

    @RateLimit(qps = 5, idSource = RateLimitIdSource.METHOD_ARG, idKey = "pId")
    private void addPatientStub(AddPatientRequest request) {
    }

    private Method loginMethod() throws NoSuchMethodException {
        return RateLimitKeyResolverTest.class.getDeclaredMethod("loginStub");
    }

    private Method addOrderMethod() throws NoSuchMethodException {
        return RateLimitKeyResolverTest.class.getDeclaredMethod("addOrderStub");
    }

    private Method addPatientMethod() throws NoSuchMethodException {
        return RateLimitKeyResolverTest.class.getDeclaredMethod("addPatientStub", AddPatientRequest.class);
    }
}
