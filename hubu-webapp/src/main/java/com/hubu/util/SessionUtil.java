package com.hubu.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

public final class SessionUtil {

    // 获取当前登录用户名
    public static String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return null; // 未登录
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof UserDetails) {
            // 已登录用户，返回用户名（登录名）
            return ((UserDetails) principal).getUsername();
        } else {
            // 匿名用户或其他情况
            return principal.toString();
        }
    }

}
