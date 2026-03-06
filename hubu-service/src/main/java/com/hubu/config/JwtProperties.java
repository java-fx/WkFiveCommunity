package com.hubu.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * JWT配置属性类
 */
@ConfigurationProperties(prefix = "jwt")
@Validated
public record JwtProperties(
        @NotBlank(message = "JWT密钥不能为空")
        String secretKey,

        // 修复：使用@Positive注解验证秒数，而非直接用于Duration
        @Positive(message = "访问令牌过期时间必须为正数")
        long expirationSeconds,

        @Positive(message = "刷新令牌过期时间必须为正数")
        long refreshExpirationSeconds
) {
    /**
     * 将秒转换为Duration对象
     */
    public Duration getExpiration() {
        return Duration.ofSeconds(expirationSeconds);
    }
    /**
     * 将秒转换为Duration对象
     */
    public Duration getRefreshExpiration() {
        return Duration.ofSeconds(refreshExpirationSeconds);
    }

    public String getSecretKey() {
        return secretKey;
    }
}
