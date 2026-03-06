package com.hubu.controller;

import com.hubu.service.AsyncService;
import com.hubu.util.http.HttpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@RestController
@RequestMapping("/test")
public class TestController {

    @Autowired
    private AsyncService asyncService;

    /**
     * 原因分析:
     * ThreadLocal 线程隔离：RequestContextHolder 和 SecurityContextHolder 内部使用 ThreadLocal 存储数据，其生命周期与当前请求线程绑定。
     * 异步线程独立：@Async 会创建新的线程执行任务，新线程无法访问原线程的 ThreadLocal 数据，导致上下文信息丢失。
     * 日志依赖上下文：日志记录（如 LogAspect）依赖这些上下文获取 IP 和用户信息，因此异步线程中记录的日志会出现错误。
     *
     *
     * 解决方案
     * 若需在异步线程中正确记录日志，需手动传递上下文：
     *  // 主线程中获取上下文并传递
     *     String ip = HttpUtil.getIpAddr(...);
     *     String username = ...;
     *     asyncService.asyncBusinessWithContext(ip, username); // 手动传入参数
     *
     * @return
     */
    @GetMapping("/test-async-log")
    public String testAsyncLog() {
        // 同步线程中获取上下文（正常）
        String ip = HttpUtil.getIpAddr(
                ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest()
        );
     //   String username = ((UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getUsername();
        String username = "11";

        // 调用异步方法
        asyncService.asyncBusiness();

        return "操作完成";
    }
}