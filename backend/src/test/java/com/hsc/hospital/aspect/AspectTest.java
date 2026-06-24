package com.hsc.hospital.aspect;

import com.hsc.hospital.aspect.util.RateLimitKeyResolver;
import com.hsc.hospital.aspect.util.RateLimitUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AspectTest {

    @InjectMocks
    private LogAspect logAspect;

    @Mock
    private ProceedingJoinPoint proceedingJoinPoint;

    @Mock
    private Signature signature;

    @Test
    public void testLogAspect() throws Throwable {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setMethod("GET");
        request.setRequestURI("/test");
        request.addHeader("X-Forwarded-For", "127.0.0.1");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        when(proceedingJoinPoint.getSignature()).thenReturn(signature);
        when(signature.getName()).thenReturn("testMethod");
        when(proceedingJoinPoint.getTarget()).thenReturn(new Object());
        when(proceedingJoinPoint.getArgs()).thenReturn(new Object[]{"arg1"});
        when(proceedingJoinPoint.proceed()).thenReturn("result");

        Object result = logAspect.logAround(proceedingJoinPoint);
        assertEquals("result", result);
        
        // Test pointcut just to invoke it
        logAspect.controllerPointcut();
        
        RequestContextHolder.resetRequestAttributes();
    }
    
    @Test
    public void testLogAspectWithoutRequestAttributes() throws Throwable {
        RequestContextHolder.resetRequestAttributes();
        
        when(proceedingJoinPoint.getSignature()).thenReturn(signature);
        when(signature.getName()).thenReturn("testMethod");
        when(proceedingJoinPoint.getTarget()).thenReturn(new Object());
        when(proceedingJoinPoint.getArgs()).thenReturn(new Object[]{"arg1"});
        when(proceedingJoinPoint.proceed()).thenReturn("result");

        Object result = logAspect.logAround(proceedingJoinPoint);
        assertEquals("result", result);
    }
}
