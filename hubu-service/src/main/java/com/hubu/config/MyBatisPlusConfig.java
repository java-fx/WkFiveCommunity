package com.hubu.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;

/**
 * 配置分页插件
 */
@Configuration
public class MyBatisPlusConfig {



    /**
     * 配置MyBatis-Plus拦截器
     * 包含分页插件，可根据需要添加其他拦截器
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        // 添加分页插件，指定数据库类型为MySQL
        PaginationInnerInterceptor paginationInterceptor = new PaginationInnerInterceptor(DbType.MYSQL);
        // 设置最大单页限制数量，默认500条，-1不受限制
        paginationInterceptor.setMaxLimit(-1L);

        // 开启 count 的 join 优化,只针对部分 left join
        paginationInterceptor.setOptimizeJoin(true);
        // 启用 overflow：页码超出范围时自动修正
        paginationInterceptor.setOverflow(true);

        // 添加到拦截器列表
        interceptor.setInterceptors(Collections.singletonList(paginationInterceptor));

        // 如需添加其他拦截器，可在此处继续添加
        // 例如：乐观锁插件
        // interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());

        return interceptor;
    }



}