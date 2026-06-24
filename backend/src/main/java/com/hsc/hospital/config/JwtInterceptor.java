package com.hsc.hospital.config;

import com.auth0.jwt.exceptions.AlgorithmMismatchException;
import com.auth0.jwt.exceptions.SignatureVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hsc.hospital.utils.JwtUtil;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

import lombok.extern.slf4j.Slf4j;

// jwt 拦截器JwtInterceptor的核心职责是JWT令牌验证，这个验证逻辑只需要在请求到达Controller之前完成：
// 如果令牌有效，放行请求继续处理
// 如果令牌无效，直接拦截请求并返回错误信息
// 验证通过后，后续的业务处理不需要JwtInterceptor参与，因此不需要实现postHandle和afterCompletion方法。
// 主要负责在请求到达Controller之前验证JWT令牌的有效性，确保只有携带有效令牌的请求才能访问受保护的资源。
@Slf4j
public class JwtInterceptor implements HandlerInterceptor {

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
      throws Exception {
    Map<String, Object> map = new HashMap<>();
    // 获取请求头中的令牌
    String token = request.getHeader("token");
    try {
      JwtUtil.verify(token); // 验证令牌
      return true;
    } catch (SignatureVerificationException e) {
      if (log.isErrorEnabled()) {
        log.error("无效签名", e);
      }
      map.put("msg", "无效签名！");
    } catch (TokenExpiredException e) {
      if (log.isErrorEnabled()) {
        log.error("token过期", e);
      }
      map.put("msg", "token过期！");
    } catch (AlgorithmMismatchException e) {
      if (log.isErrorEnabled()) {
        log.error("token算法不一致", e);
      }
      map.put("msg", "token算法不一致！");
    } catch (Exception e) {
      if (log.isErrorEnabled()) {
        log.error("token无效", e);
      }
      map.put("msg", "token无效！");
    }
    map.put("state", false);
    String json = new ObjectMapper().writeValueAsString(map);
    response.setContentType("application/json;charset=UTF-8");
    response.getWriter().println(json);

    return false;
  }
}
