package com.hubu.annotation;

import java.lang.annotation.*;

// 扩展操作日志注解
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperLog {
    String title() default ""; // 模块标题

    String businessType() default ""; // 业务类型（新增、修改、删除等）

    @SuppressWarnings("unused")
    boolean saveResponseData() default true; // 是否保存响应数据
}
