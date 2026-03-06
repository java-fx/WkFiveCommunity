// AccessLogInterceptor.java
package com.hubu.interceptor;

import com.hubu.util.http.HttpUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 访问日志拦截器
 * 基于Spring MVC拦截器机制，记录所有API接口的访问信息
 * 包括请求路径、方法、IP地址、响应状态和处理耗时等，用于系统监控和性能分析
 */
@Component
public class AccessLogInterceptor implements HandlerInterceptor {

    /**
     * 线程本地变量，用于存储每个请求的开始时间
     * 避免多线程环境下的时间戳混乱（每个线程独立存储）
     */
    private final ThreadLocal<Long> startTime = new ThreadLocal<>();

    /**
     * 前置处理方法：在请求进入控制器方法之前执行
     * 主要用于记录请求开始时间，为计算接口耗时做准备
     *
     * @param request  当前HTTP请求对象，包含请求信息
     * @param response 当前HTTP响应对象
     * @param handler  拦截的目标处理器（通常是控制器方法）
     * @return true 表示继续执行后续流程（放行）；false 表示中断请求
     */
    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                             @NonNull Object handler) {
        // 记录请求开始时间（毫秒级时间戳）
        startTime.set(System.currentTimeMillis());
        return true; // 放行请求，允许进入控制器方法
    }

    /**
     * 完成后处理方法：在整个请求完成（包括视图渲染）后执行
     * 主要用于计算请求耗时并记录完整的访问日志
     *
     * @param request  当前HTTP请求对象
     * @param response 当前HTTP响应对象
     * @param handler  拦截的目标处理器
     * @param ex       请求处理过程中抛出的异常（如果有）
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,@NonNull  Object handler, Exception ex) {
        // 计算请求处理耗时（当前时间 - 开始时间）
        long costTime = System.currentTimeMillis() - startTime.get();
        // 清除线程本地变量，避免内存泄漏
        startTime.remove();

        // 构建访问日志信息字符串
        // 包含：请求URL、HTTP方法、客户端IP、响应状态码、处理耗时
        String log = String.format("Access Log - URL: %s, Method: %s, IP: %s, Status: %d, Cost: %dms",
                request.getRequestURI(),       // 请求的资源路径（如/api/user/list）
                request.getMethod(),           // HTTP方法（GET/POST/PUT/DELETE等）
                HttpUtil.getIpAddr(request),   // 客户端IP地址（通过工具类获取）
                response.getStatus(),          // 响应状态码（200/404/500等）
                costTime);                     // 接口处理耗时（毫秒）

        // 实际应用中可通过日志服务将日志持久化到数据库
        // fixme todo示例：accessLogService.save(accessLog);
        // 目前仅做字符串拼接，可根据需要扩展为实体类存储更多信息
    }

}
