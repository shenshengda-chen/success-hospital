package com.hsc.hospital.aspect.util;

import com.hsc.hospital.aspect.annotation.RateLimit;
import com.hsc.hospital.aspect.annotation.RateLimitIdSource;
import com.hsc.hospital.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;

@Slf4j
@Component
public class RateLimitKeyResolver {

    public String resolveBucketKey(ProceedingJoinPoint joinPoint, RateLimit rateLimit) {
        String methodKey = joinPoint.getSignature().getDeclaringTypeName() + "." + joinPoint.getSignature().getName();
        HttpServletRequest request = currentRequest();
        String userId = resolveUserId(joinPoint, rateLimit, request);
        if (StringUtils.isBlank(userId)) {
            userId = "ip:" + resolveClientIp(request);
            log.debug("限流 key 降级为 IP: {}", userId);
        }
        return methodKey + ":" + rateLimit.idKey() + ":" + userId;
    }

    private String resolveUserId(ProceedingJoinPoint joinPoint, RateLimit rateLimit, HttpServletRequest request) {
        switch (rateLimit.idSource()) {
            case JWT:
                return resolveFromJwt(request, rateLimit.idKey());
            case REQUEST_PARAM:
                return resolveFromRequestParam(request, rateLimit.idKey(), joinPoint);
            case METHOD_ARG:
                return resolveFromMethodArg(joinPoint, rateLimit.idKey());
            default:
                return null;
        }
    }

    private String resolveFromJwt(HttpServletRequest request, String idKey) {
        if (request == null) {
            return null;
        }
        String token = request.getHeader("token");
        if (StringUtils.isBlank(token)) {
            return null;
        }
        try {
            return JwtUtil.verify(token).getClaim(idKey).asString();
        } catch (Exception e) {
            log.debug("JWT 解析用户标识失败: {}", e.getMessage());
            return null;
        }
    }

    private String resolveFromRequestParam(HttpServletRequest request, String idKey, ProceedingJoinPoint joinPoint) {
        if (request != null) {
            String param = request.getParameter(idKey);
            if (StringUtils.isNotBlank(param)) {
                return param;
            }
        }
        return resolveFromMethodParameters(joinPoint, idKey);
    }

    private String resolveFromMethodParameters(ProceedingJoinPoint joinPoint, String idKey) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String[] parameterNames = signature.getParameterNames();
        Object[] args = joinPoint.getArgs();
        if (parameterNames == null) {
            return null;
        }
        for (int i = 0; i < parameterNames.length; i++) {
            if (idKey.equals(parameterNames[i]) && args[i] != null) {
                return String.valueOf(args[i]);
            }
        }
        return null;
    }

    private String resolveFromMethodArg(ProceedingJoinPoint joinPoint, String idKey) {
        for (Object arg : joinPoint.getArgs()) {
            if (arg == null || isServletType(arg)) {
                continue;
            }
            String value = readFieldValue(arg, idKey);
            if (StringUtils.isNotBlank(value)) {
                return value;
            }
        }
        return null;
    }

    private String readFieldValue(Object target, String fieldName) {
        String getterName = "get" + Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);
        try {
            Method getter = target.getClass().getMethod(getterName);
            Object value = getter.invoke(target);
            return value == null ? null : String.valueOf(value);
        } catch (Exception e) {
            log.debug("读取限流字段失败: {}.{}", target.getClass().getSimpleName(), fieldName);
            return null;
        }
    }

    private boolean isServletType(Object arg) {
        return arg instanceof HttpServletRequest
                || arg instanceof HttpServletResponse;
    }

    private HttpServletRequest currentRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes == null ? null : attributes.getRequest();
    }

    private String resolveClientIp(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }
        String ip = request.getHeader("X-Forwarded-For");
        if (StringUtils.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (StringUtils.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (StringUtils.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
