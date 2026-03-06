package com.hubu.config;

import jakarta.annotation.Nonnull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;


@Slf4j
public abstract class OnStartApplication implements
        ApplicationListener<ContextRefreshedEvent> {


    @Override
    public void onApplicationEvent(@Nonnull ContextRefreshedEvent contextRefreshedEvent) {
        try {
            onStartLoad();
        } catch (Exception e) {
            log.error("OnStartApplication启动初始化错误", e);
        }
    }

    public abstract void onStartLoad();
}
