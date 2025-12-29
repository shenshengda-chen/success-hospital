package com.hsc.hospital.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
// 拦截器配置
@Component
public class InterceptorConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(
                        new JwtInterceptor())
                .addPathPatterns("/**")
                //文件导出
                .excludePathPatterns("/patient/pdf")
                //登录
                .excludePathPatterns("/**/login")
                //病患注册
                .excludePathPatterns("/**/addPatient")
                // Swagger相关路径
                .excludePathPatterns("/swagger-resources/**", "/swagger-ui.html/**", "/v2/api-docs", "/webjars/**");
    }
    // 测试用，放行所有路径
//    @Override
//    public void addInterceptors(InterceptorRegistry registry) {
//        registry.addInterceptor(
//                        new JwtInterceptor())
//                .excludePathPatterns("/**");
//    }
}
//设置拦截范围