package com.hubu.service;

import com.hubu.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT服务类，负责生成、解析和验证JWT令牌
 */
@Service
public class JwtService {

    private final JwtProperties jwtProperties;
    private final SecretKey secretKey;

    // 构造函数注入配置属性
    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        // 从配置中获取并解析密钥（需要Base64编码）
        this.secretKey = Keys.hmacShaKeyFor(
                Base64.getDecoder().decode(jwtProperties.getSecretKey())
        );
    }

    /**
     * 从令牌中提取用户名
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * 生成令牌（无额外声明）
     */
    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    /**
     * 生成带额外信息的令牌（带额外声明）
     */
    public String generateToken(
            Map<String, Object> extraClaims,
            UserDetails userDetails
    ) {
        return buildToken(extraClaims, userDetails, jwtProperties.getExpiration());
    }

    /**
     * 生成刷新令牌
     */
    public String generateRefreshToken(
            UserDetails userDetails
    ) {
        return buildToken(new HashMap<>(), userDetails, jwtProperties.getRefreshExpiration());
    }

    /**
     *  构建JWT令牌的核心方法
     */
    private String buildToken(
            Map<String, Object> extraClaims,
            UserDetails userDetails,
            java.time.Duration expiration
    ) {
        // 获取当前时间
        long nowMillis = System.currentTimeMillis();
        Date now = new Date(nowMillis);
        // 计算过期时间
        Date expirationDate = new Date(nowMillis + expiration.toMillis());
        // 使用最新的JJWT API构建令牌
        return Jwts
                .builder()
                // 添加额外声明
                .claims(extraClaims)
                // 设置主题（用户名）
                .subject(userDetails.getUsername())
                // 设置签发时间
                .issuedAt(now)
                // 设置过期时间
                .expiration(expirationDate)
                // 设置签名算法和密钥
                .signWith(secretKey, Jwts.SIG.HS256)
                // 压缩并生成最终令牌
                .compact();
    }

    /**
     * 验证令牌是否有效
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        // 验证用户名是否匹配且令牌未过期
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    /**
     * 检查令牌是否过期
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * 提取过期时间
     */
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * 提取声明
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * 提取所有声明
     */
    private Claims extractAllClaims(String token) {
        // 解析令牌并验证签名
        return Jwts
                .parser()
                // 设置验证密钥
                .verifyWith(secretKey)
                // 构建解析器
                .build()
                // 解析令牌并获取签名后的声明
                .parseSignedClaims(token)
                // 获取负载中的声明
                .getPayload();
    }

    /**
     * 获取签名密钥
     * 从配置中获取Base64编码的密钥并解码
     */
    private Key getSignInKey() {
        // 解码Base64编码的密钥
        byte[] keyBytes = Decoders.BASE64.decode(jwtProperties.getSecretKey());
        // 生成HMAC-SHA密钥
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public boolean shouldRefreshToken(String token) {
        Date expiration = extractExpiration(token);
        long remainingMillis = expiration.getTime() - System.currentTimeMillis();

        // 总有效期
        long totalMillis = jwtProperties.getExpiration().toMillis();

        // 剩余时间小于 1/3 时刷新
        return remainingMillis < totalMillis / 3;
    }


}
