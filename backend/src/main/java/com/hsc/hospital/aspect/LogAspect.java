package com.hsc.hospital.aspect;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
@Order(2)
public class LogAspect {
  private static final Logger LOG = LoggerFactory.getLogger(LogAspect.class);

  /** 切入点：所有Controller层的方法 */
  @Pointcut("execution(* com.hsc.hospital.controller..*.*(..))")
  public void controllerPointcut() {}

  /** 环绕通知：记录Controller方法的入参、出参、执行时间以及请求信息 */
  @Around("controllerPointcut()")
  public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
    // 获取请求信息
    String requestUrl = "";
    String method = "";
    String ip = "";

    try {
      ServletRequestAttributes attributes =
          (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
      if (attributes != null) {
        HttpServletRequest request = attributes.getRequest();
        requestUrl = request.getRequestURL().toString();
        method = request.getMethod();
        ip = getClientIpAddress(request);
      }
    } catch (Exception e) {
      if (LOG.isWarnEnabled()) {
        LOG.warn("获取请求信息失败: {}", e.getMessage());
      }
    }

    // 获取方法信息
    String methodName = joinPoint.getSignature().getName();
    String className = joinPoint.getTarget().getClass().getSimpleName();

    // 记录入参
    Object[] args = joinPoint.getArgs();
    if (LOG.isInfoEnabled()) {
      LOG.info("【请求信息】URL: {}, Method: {}, IP: {}", requestUrl, method, ip);
      LOG.info("【Controller调用】类：{}，方法：{}，入参：{}", className, methodName, Arrays.toString(args));
    }

    // 执行方法并计时
    long startTime = System.currentTimeMillis();
    Object result = joinPoint.proceed();
    long endTime = System.currentTimeMillis();

    // 记录出参和执行时间
    if (LOG.isInfoEnabled()) {
      LOG.info(
          "【Controller返回】类：{}，方法：{}，出参：{}，执行时间：{}ms",
          className,
          methodName,
          result,
          endTime - startTime);
    }

    return result;
  }

  /** 获取客户端真实IP地址 */
  private String getClientIpAddress(HttpServletRequest request) {
    String ip = request.getHeader("X-Forwarded-For");
    if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
      ip = request.getHeader("Proxy-Client-IP");
    }
    if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
      ip = request.getHeader("WL-Proxy-Client-IP");
    }
    if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
      ip = request.getHeader("HTTP_CLIENT_IP");
    }
    if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
      ip = request.getHeader("HTTP_X_FORWARDED_FOR");
    }
    if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
      ip = request.getRemoteAddr();
    }
    return ip;
  }
}
