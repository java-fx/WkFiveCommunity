package com.hubu.exception;

import org.springframework.security.core.AuthenticationException;

/**
 * 自定义用户被锁定的异常
 */
public class UserLockedException extends AuthenticationException {

    public UserLockedException(String msg, Throwable cause) {
        super(msg, cause);
    }

    public UserLockedException(String msg) {
        super(msg);
    }
}
