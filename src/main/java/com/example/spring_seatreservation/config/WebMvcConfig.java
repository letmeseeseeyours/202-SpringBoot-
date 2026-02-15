package com.example.spring_seatreservation.config;

import com.example.spring_seatreservation.interceptor.JwtInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC配置类
 * 配置拦截器和跨域
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    /**
     * 配置拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")  // 拦截所有请求
                .excludePathPatterns(
                        "/auth/login",      // 登录接口
                        "/auth/register",   // 注册接口
                        "/test/**",         // 测试接口
                        "/error",           // 错误页面
                        "/favicon.ico",     // 图标
                        "/doc.html",        // Swagger文档
                        "/swagger-resources/**",  // Swagger资源
                        "/webjars/**",      // Swagger资源
                        "/v2/api-docs",     // Swagger API文档
                        "/v3/api-docs",     // Swagger API文档
                        "/swagger-ui.html", // Swagger UI
                        "/swagger-ui/**",   // Swagger UI
                        "/uploads/**",      // 上传文件访问路径
                        "/reservation/seats",     // 座位查询接口（不需要Token）
                        "/reservation/seats/**",  // 座位相关接口（不需要Token）
                        "/review/seat/**",        // 座位评价查询（不需要Token）
                        "/review/feedback/seat/**" // 座位反馈查询（不需要Token）
                );
    }

    /**
     * 配置跨域
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")  // 允许所有源
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}

