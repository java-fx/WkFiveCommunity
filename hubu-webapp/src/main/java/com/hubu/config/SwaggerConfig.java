package com.hubu.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 适配springdoc-openapi-starter-webmvc-ui 2.8.11（Spring Boot 3.x）
 * 显式指定OpenAPI 3.0.1版本，解决根节点版本缺失问题
 */
@Configuration
public class SwaggerConfig {

    @Bean
    // 方法名改为customOpenAPI（官方推荐，避免潜在识别问题）
    public OpenAPI customOpenAPI() {
        // 1. 定义JWT安全方案（符合OpenAPI 3.0规范，2.8.11原生支持）
        SecurityScheme jwtScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT") // 标识令牌格式为JWT
                .name("Authorization")
                .description("JWT认证令牌，格式：Bearer {token}");

        // 2. 组件配置：注册安全方案，指定唯一引用ID
        Components components = new Components()
                .addSecuritySchemes("BearerAuth", jwtScheme);

        // 3. 核心：OpenAPI对象显式指定3.0.1版本（2.8.11最优兼容）
        return new OpenAPI()
                .openapi("3.0.1") // 强制生成文档根节点openapi: 3.0.1，彻底解决版本报错
                .components(components)
                // 全局绑定安全方案，所有接口自动显示Authorization头
                .addSecurityItem(new SecurityRequirement().addList("BearerAuth"))
                .info(new Info()
                        .title("万科第五园")
                        .description("万科第五园社区管理系统接口文档")
                        .version("v1.0.0")
                        .contact(new Contact().name("开发团队").email("dev@example.com"))
                        .license(new License().name("MIT License").url("https://opensource.org/licenses/MIT")));
    }
}