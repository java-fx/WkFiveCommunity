package com.hubu.service;

import com.hubu.util.http.HttpUtil;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 这个是测试异步线程无法继承这些上下文信息，导致日志记录的 IP、用户等信息丢失或错误。
 * 正式环境可以删除
 */
@Service
public class AsyncService {

    // 异步方法：模拟业务逻辑，同时尝试记录日志所需的上下文信息
    @Async // 关键：开启异步线程执行
    public void asyncBusiness() {
        // 尝试获取请求上下文（IP需要从request中获取）
        String ip = "未知";
        try {
            // 异步线程中RequestContextHolder.getRequestAttributes()会返回null
            var requestAttrs = RequestContextHolder.getRequestAttributes();
            if (requestAttrs != null) {
                ip = HttpUtil.getIpAddr(((ServletRequestAttributes) requestAttrs).getRequest());
            }
        } catch (Exception e) {
            ip = "获取失败";
        }

        // 尝试获取当前登录用户
        String username = "匿名";
        try {
            // 异步线程中SecurityContextHolder.getContext()可能为空或无用户信息
            var auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof UserDetails) {
                username = ((UserDetails) auth.getPrincipal()).getUsername();
            }
        } catch (Exception e) {
            username = "获取失败";
        }

        // 模拟日志记录（此时IP和用户名会错误）
    }
}
