// BeanCopyUtils.java - 简单的Bean拷贝工具
package com.hubu.util;

import org.springframework.beans.BeanUtils;

public class BeanCopyUtils {
    public static <T> T copy(Object source, Class<T> targetClass) {
        if (source == null) {
            return null;
        }
        try {
            T target = targetClass.getDeclaredConstructor().newInstance();
            BeanUtils.copyProperties(source, target);
            return target;
        } catch (Exception e) {
            throw new RuntimeException("Bean拷贝失败", e);
        }
    }
}