package com.hubu.aspect;

import com.alibaba.fastjson2.JSON;
import com.hubu.annotation.OperLog;
import com.hubu.entity.SysOperationLog;
import com.hubu.service.SysOperationLogService;
import com.hubu.util.http.HttpUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 操作日志切面类
 * 基于AOP实现系统操作日志的自动记录，通过拦截带有@OperLog注解的方法
 * 实现无侵入式的日志记录功能，支持记录正常操作和异常情况
 */
@Aspect  // 标识此类为AOP切面类
@Component  // 注册为Spring组件，使其被容器管理
public class LogAspect {


    private SysOperationLogService operationLogService;

    /**
     * 定义切入点：拦截所有标注了@OperLog注解的方法
     * 当被注解的方法执行时，将触发后续的通知逻辑
     */
    @Pointcut("@annotation(com.hubu.annotation.OperLog)")
    public void logPointCut() {}

    /**
     * 环绕通知：在目标方法执行前后都执行相关逻辑
     * 用于记录方法执行时间、正常返回结果，并触发日志保存
     *
     * @param joinPoint 连接点对象，包含目标方法的详细信息
     * @return 目标方法的返回结果，保证业务逻辑正常执行
     * @throws Throwable 抛出目标方法可能产生的异常
     */
    @Around("logPointCut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // 记录方法开始执行时间
        long beginTime = System.currentTimeMillis();

        // 执行目标方法，获取返回结果（ProceedingJoinPoint特有方法）
        Object result = joinPoint.proceed();

        // 计算方法执行耗时（毫秒）
        long executeTime = System.currentTimeMillis() - beginTime;

        // 保存操作日志（无异常情况）
        saveOperLog(joinPoint, executeTime, result, null);

        // 返回方法执行结果，不影响原有业务逻辑
        return result;
    }

    /**
     * 异常通知：当目标方法抛出异常时执行
     * 用于记录操作失败的详细错误信息
     *
     * @param joinPoint 连接点对象，包含目标方法信息
     * @param e 目标方法抛出的异常对象
     */
    @AfterThrowing(pointcut = "logPointCut()", throwing = "e")
    public void afterThrowing(JoinPoint joinPoint, Exception e) {
        // 保存操作日志（异常情况，耗时设为0）
        saveOperLog(joinPoint, 0, null, e);
    }

    /**
     * 保存操作日志到数据库
     * 封装日志信息并通过服务层持久化，兼容正常和异常两种场景
     *
     * @param joinPoint 连接点对象，获取方法签名等信息
     * @param executeTime 方法执行耗时（毫秒）
     * @param result 方法返回结果（正常执行时）
     * @param e 异常对象（发生异常时）
     */
    private void saveOperLog(JoinPoint joinPoint, long executeTime, Object result, Exception e) {
        // 获取方法签名信息（包含方法名、参数类型等）
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        // 初始化日志实体对象
        SysOperationLog operLog = new SysOperationLog();

        // 从@OperLog注解中获取操作名称和业务类型
        OperLog operLogAnnotation = method.getAnnotation(OperLog.class);
        if (operLogAnnotation != null) {
            operLog.setOperation(operLogAnnotation.title());         // 操作模块名称
            operLog.setBusinessType(operLogAnnotation.businessType()); // 业务操作类型
        }

        // 设置方法全路径（包名.类名.方法名）
        operLog.setMethod(signature.getDeclaringTypeName() + "." + signature.getName());

        // 记录请求参数（JSON格式）
        operLog.setParams(getRequestParams(joinPoint));

        // 设置操作时间为当前系统时间
        operLog.setOperTime(LocalDateTime.now());


        // 记录执行时间
        operLog.setExecuteTime(executeTime);

        // 设置操作状态：1-成功，0-失败
        operLog.setStatus(e == null ? 1 : 0);

        operLog.setResult(String.valueOf(result));

        // 若发生异常，记录错误信息
        if (e != null) {
            operLog.setErrorMsg(e.getMessage());
        }

        // 获取当前请求对象，用于获取IP地址
        HttpServletRequest request = ((ServletRequestAttributes) Objects.requireNonNull(RequestContextHolder.getRequestAttributes())).getRequest();
        // 通过工具类获取客户端IP地址
        operLog.setIp(HttpUtil.getIpAddr(request));

        // 获取当前登录用户信息（从Spring Security上下文）
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails userDetails) {
            operLog.setUsername(userDetails.getUsername()); // 记录操作用户名
        }

        // 调用服务层保存日志记录
        operationLogService.save(operLog);
    }

    /**
     * 解析方法参数并转换为JSON字符串
     * 用于记录方法调用时的入参信息，便于问题排查
     *
     * @param joinPoint 连接点对象，包含方法参数
     * @return 参数字符串（JSON格式），解析失败时返回提示信息
     */
    private String getRequestParams(JoinPoint joinPoint) {
        // 获取方法参数数组
        Object[] args = joinPoint.getArgs();
        try {
            // 将参数转换为JSON字符串（忽略无法序列化的类型）
            return JSON.toJSONString(args);
        } catch (Exception e) {
            // 解析失败时返回友好提示
            return "参数解析失败";
        }
    }

    /**
     * 注入操作日志服务，用于将日志信息保存到数据库
     */
    @Autowired
    public void setOperationLogService(SysOperationLogService operationLogService) {
        this.operationLogService = operationLogService;
    }
}
