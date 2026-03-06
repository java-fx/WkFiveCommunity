package com.hubu.util;

import jakarta.annotation.Nonnull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * 从容器中获取单个bean
 */
@Slf4j
@Component // 关键：添加@Component注解，确保Spring能扫描并初始化该类
public final class AppContext implements ApplicationContextAware {

    private static ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(@Nonnull ApplicationContext applicationContext) throws BeansException {
        if (AppContext.applicationContext == null) {
            AppContext.applicationContext = applicationContext;
            log.info("ApplicationContext初始化成功");
        }
    }

    // 获取applicationContext
    private static ApplicationContext getApplicationContext() {
        if (applicationContext == null) {
            throw new IllegalStateException("ApplicationContext尚未初始化，请检查AppContext是否被Spring管理");
        }
        return applicationContext;
    }

    //通过name获取 Bean.
    public static Object getBean(String name) {
        try {
            return getApplicationContext().getBean(name);
        } catch (Exception e) {
            log.error("获取Bean失败，name: {}", name, e);
            throw e;
        }
    }

    // 通过class获取Bean.
    public static <T> T getBean(Class<T> clazz) {
        try {
            return getApplicationContext().getBean(clazz);
        } catch (Exception e) {
            log.error("获取Bean失败，class: {}", clazz.getName(), e);
            throw e;
        }
    }

    // 通过name,以及Clazz返回指定的Bean
    public static <T> T getBean(String name, Class<T> clazz) {
        try {
            return getApplicationContext().getBean(name, clazz);
        } catch (Exception e) {
            log.error("获取Bean失败，name: {}, class: {}", name, clazz.getName(), e);
            throw e;
        }
    }
}
