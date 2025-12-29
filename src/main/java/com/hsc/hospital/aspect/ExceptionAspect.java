package com.hsc.hospital.aspect;

import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ExceptionAspect {
    private static final Logger log = LoggerFactory.getLogger(ExceptionAspect.class);

    // 切入点：匹配所有Controller层的方法
    @Pointcut("execution(* com.hsc.hospital.controller..*.*(..))")
    public void controllerMethodPointcut() {}

    // 异常通知：捕获Controller层方法抛出的异常
    @AfterThrowing(pointcut = "controllerMethodPointcut()", throwing = "ex")
    public void handleControllerException(Throwable ex) {
        log.error("Controller层方法执行异常，类型：{}，信息：{}",
                ex.getClass().getSimpleName(),
                ex.getMessage(),
                ex);
    }
}
