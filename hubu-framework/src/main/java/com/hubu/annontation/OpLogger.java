package com.hubu.annontation;

import java.lang.annotation.*;

/**
 * 定义系统操作的日志
 *
 * @author fengx
 * @version 1.0
 * @since 2019/1/10 10:08
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OpLogger {
    String value() default "";
}
