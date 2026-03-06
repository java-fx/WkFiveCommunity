package com.hubu.exception;

import org.springframework.security.core.AuthenticationException;

/**
 * 登录失败异常
 */
public class LoginFailException extends AuthenticationException {

    public LoginFailException(String msg, Throwable cause) {
        super(msg, cause);
    }

    public LoginFailException(String msg) {
        super(msg);
    }
}
