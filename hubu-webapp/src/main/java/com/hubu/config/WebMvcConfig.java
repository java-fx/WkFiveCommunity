// 配置拦截器
package com.hubu.config;

import com.hubu.interceptor.AccessLogInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 配置拦截器的核心代码，主要功能是注册并配置访问日志拦截器（AccessLogInterceptor）
 * <p>
 * 当用户访问/api/下的任何接口（如/api/user/list、/api/order/create等）时，拦截器会自动记录：
 * 请求的 URL、HTTP 方法（GET/POST 等）
 * 访问者的 IP 地址
 * 响应状态码（200/404/500 等）
 * 请求处理耗时（接口执行时间）
 * 登录和登出接口不会被拦截，避免重复记录（因为登录登出日志已在专门的AuthenticationService中处理）。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private AccessLogInterceptor accessLogInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(accessLogInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/login", "/api/auth/logout","/api/screen/*");

    }
}