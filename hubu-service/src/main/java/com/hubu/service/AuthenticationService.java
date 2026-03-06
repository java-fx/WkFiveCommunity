package com.hubu.service;

import com.hubu.annotation.OperLog;
import com.hubu.dto.JwtAuthenticationResponse;
import com.hubu.dto.LoginRequest;
import com.hubu.entity.SysLoginLog;
import com.hubu.entity.User;
import com.hubu.exception.LoginFailException;
import com.hubu.exception.UserLockedException;
import com.hubu.util.AppContext;
import com.hubu.util.TimeUtil;
import com.hubu.util.http.HttpUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 认证服务
 * 处理用户登录和令牌刷新逻辑
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {

    // 认证管理器，用于验证用户名和密码
    private final AuthenticationManager authenticationManager;
    // 用户详情服务，用于加载用户信息
    private final UserDetailsService userDetailsService;
    // JWT服务，用于生成令牌
    private final JwtService jwtService;
    private final UserService userService;
    private SysLoginLogService loginLogService;


    @Autowired
    public AuthenticationService(AuthenticationManager authenticationManager,
                                 UserDetailsService userDetailsService,
                                 JwtService jwtService,
                                 SysLoginLogService loginLogService,
                                 UserService userService) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
        this.loginLogService = loginLogService;
        this.userService = userService;
    }

    /**
     * 用户登录
     */
    public JwtAuthenticationResponse login(LoginRequest request) {
        SysLoginLog loginLog = new SysLoginLog();

        String username = request.getUsername();
        loginLog.setUsername(username);
        loginLog.setLoginTime(LocalDateTime.now());

        DictManager manager = AppContext.getBean(DictManager.class);

        // 获取用户锁定时间配置
        final long USER_LOCK_TIME =
                Long.parseLong(manager.lookUpByCode("USER", "USER_LOCK_TIME").getValue());

        // 获取用户最大失败重试次数
        final int MAX_FAILURE_COUNT =
                Integer.parseInt(manager.lookUpByCode("USER", "MAX_FAILURE_COUNT").getValue());

        try {
            // 1. 检查用户是否存在
            User user = userService.findByLoginName(username);
            if (user == null) {
                throw new UsernameNotFoundException("用户不存在");
            }

            // 2-1. 检查账号是否被锁定  且锁定时间不能为空
            if (user.getLocked()&&user.getLockTime()!=null) {
                // FIX ME 更好友好地处理异常。
                LocalDateTime lockTimeDate = user.getLockTime();
                long lockTime = TimeUtil.getTotalMinutes(lockTimeDate, LocalDateTime.now());

                // 剩余锁定时间
                long RemainingLockTime = USER_LOCK_TIME - lockTime;
                if (RemainingLockTime <= 0) {
                    user.setLocked(false);
                    userService.unLockAccount(username);
                } else {
                    throw new UserLockedException("账号已被锁定，请" + RemainingLockTime + "分钟后重试，或联系管理员");
                }

            }

            // 3. 验证用户名和密码
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );

            // 4. 登录成功，重置失败次数
            userService.resetLoginFailureCount(request.getUsername());

            // 5. 加载用户详情并生成令牌
            UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
            String jwtToken = jwtService.generateToken(userDetails);
            String refreshToken = jwtService.generateRefreshToken(userDetails);

            loginLog.setStatus(1);
            loginLog.setMsg("登录成功");

            userService.updateLastLoginTime(user.getId(), LocalDateTime.now());


            HttpServletRequest httpRequest = ((ServletRequestAttributes) Objects.requireNonNull(RequestContextHolder
                    .getRequestAttributes())).getRequest();
            loginLog.setIp(HttpUtil.getIpAddr(httpRequest));

            return JwtAuthenticationResponse.builder()
                    .token(jwtToken)
                    .refreshToken(refreshToken)
                    .build();
        } catch (UsernameNotFoundException | UserLockedException e) {
            loginLog.setStatus(0);
            loginLog.setMsg("用户:" + username + "登录失败");
            throw new LoginFailException(e.getMessage());
        } catch (AuthenticationException e) {

            loginLog.setStatus(0);
            loginLog.setMsg("用户:" + username + "登录失败");

            // 处理登录失败逻辑
            try {
                User user = userService.findByLoginName(request.getUsername());
                if (user != null) {
                    // 增加失败次数
                    userService.incrementLoginFailureCount(request.getUsername());
                    // 检查是否被锁定和 达到最大失败次数  同时排除已经被锁定的情形
                    if (!user.getLocked() && user.getLoginFailureCount() + 1 >= MAX_FAILURE_COUNT) {
                        userService.lockAccount(request.getUsername(), LocalDateTime.now());
                    }

                }
            } catch (Exception ex) {
                log.error("用户登录发生错误:", ex);
            }

            throw new LoginFailException("用户名密码错误，请重试。");
        } finally {
            loginLogService.save(loginLog);
        }
    }

    /**
     * 刷新令牌
     */
    @OperLog(title = "JWT管理", businessType = "刷新令牌")
    public JwtAuthenticationResponse refreshToken(String refreshToken) {
        // 1. 从刷新令牌中提取用户名
        String username = jwtService.extractUsername(refreshToken);

        // 2. 加载用户详情
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

        // 3. 验证刷新令牌
        if (jwtService.isTokenValid(refreshToken, userDetails)) {
            // 4. 生成新地访问令牌
            String newToken = jwtService.generateToken(userDetails);

            // 5. 返回新的令牌对
            return JwtAuthenticationResponse.builder()
                    .token(newToken)
                    .refreshToken(refreshToken)  // 可以继续使用原刷新令牌或生成新的
                    .build();
        }

        // 如果刷新令牌无效，抛出异常
        throw new RuntimeException("无效的刷新令牌");
    }


    // 添加登出方法
    public void logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails userDetails) {
            // 查询最新的登录日志并更新登出时间
            SysLoginLog loginLog = loginLogService.getLatestLoginLog(userDetails.getUsername());
            if (loginLog != null) {
                loginLog.setLogoutTime(LocalDateTime.now());
                loginLogService.updateById(loginLog);
            }
        }
    }


    @Autowired
    public void setLoginLogService(SysLoginLogService loginLogService) {
        this.loginLogService = loginLogService;
    }
}
