package com.hubu.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/demo")
public class DemoController {

    // 所有认证用户可访问
    @GetMapping("/public")
    public String publicEndpoint() {
        return "这是所有认证用户都能访问的接口";
    }

    // 仅USER角色可访问
    @GetMapping("/user")
    @PreAuthorize("hasRole('USER')")
    public String userEndpoint() {
        return "这是USER角色可访问的接口";
    }

    // 仅ADMIN角色可访问
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminEndpoint() {
        return "这是ADMIN角色可访问的接口";
    }
}
