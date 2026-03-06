package com.hubu.config;

import com.hubu.filter.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    // JWT认证过滤器
    private final JwtAuthenticationFilter jwtAuthFilter;
    // 用户详情服务
    private final UserDetailsService userDetailsService;


    /**
     * 配置密码编码器为BCrypt
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 配置认证管理器
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    /**
     * 配置安全过滤链
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 启用跨域配置 fixme
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // 禁用CSRF保护（适用于API，使用JWT时不需要CSRF）
                .csrf(AbstractHttpConfigurer::disable) // 禁用CSRF，适合API


                // 配置会话管理策略为无状态（JWT是无状态的）
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS) // 无状态会话
                )

                // 配置请求授权规则
                .authorizeHttpRequests(auth -> auth

                        // 允许所有静态资源匿名访问
                        .requestMatchers("/**.html", "/static/**", "/css/**", "/js/**", "/images/**"
                        ,"/swagger-ui/**",
                                "/swagger-ui.html","/swagger-resources/**")
                        .permitAll()
                        // 允许登录和刷新令牌接口匿名访问
                        .requestMatchers("/api/auth/login", "/api/auth/refresh").permitAll()
                        // fixme 正式生成环境需注释掉
                        .requestMatchers("/api/screen/**").permitAll()
                        .requestMatchers("/admin/posts/**").permitAll()
//                        // 公开接口允许匿名访问
//                        .requestMatchers("/api/demo/user").hasAnyRole("USER", "ADMIN")
//                        // 管理员接口需要ADMIN角色
//                        .requestMatchers("/api/demo/admin").hasRole("ADMIN")
                                // fixme 正式生成环境需注释掉
                        // 其他所有请求需要认证
                        .anyRequest().authenticated() // 其他所有请求需要认证
                )

                // 设置认证提供者
                .authenticationProvider(authenticationProvider())
                // 在UsernamePasswordAuthenticationFilter之前添加JWT过滤器
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        // 添加JWT过滤器
        http.authenticationProvider(authenticationProvider());
        http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * 配置跨域（可选，根据前端需求）
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of(
                "http://localhost:5173",
                "http://localhost:8080",
                "http://localhost:8090",
                "http://localhost:8081",
                "http://124.221.95.156:8090",
                "http://124.221.95.156:9000",
                "http://192.168.1.*",  // 匹配192.168.1网段所有IP（任意端口）
                "http://192.168.1.*:8080", // 仅匹配192.168.1网段+8080端口
                "http://192.168.1.*:8081",
                "http://192.168.1.*:80",
                "http://192.168.1.3:80",
                "http://localhost",
                "http://localhost:80"
        ));
        // 允许的 HTTP 方法（必须包含 OPTIONS 用于处理预检请求）
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        // 允许的请求头（包含认证相关头）
      //  config.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With"));
        config.setAllowedHeaders(Arrays.asList("*"));
        // 允许暴露的响应头
        config.setExposedHeaders(List.of("Authorization"));
        // 允许携带 Cookie
        config.setAllowCredentials(true);
        // 预检请求缓存时间（减少重复预检请求）
        config.setMaxAge(3600L);

        // 对所有路径应用跨域配置
        source.registerCorsConfiguration("/**", config);
        return source;
    }




}
