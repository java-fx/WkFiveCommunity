package com.hubu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 系统操作日志实体类
 * 用于记录用户在系统中的关键操作行为，支持系统审计和操作追踪
 * 对应数据库表：sys_operation_log
 */
@Data
@TableName("sys_operation_log") // 指定映射的数据库表名
public class SysOperationLog {

    /**
     * 日志记录唯一标识
     * 采用自增策略生成
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 操作用户ID
     * 关联系统用户表的主键ID，用于关联操作用户
     */
    private Integer userId;

    /**
     * 操作用户名
     * 记录操作时的用户名，便于快速查看无需关联查询
     */
    private String username;

    /**
     * 操作名称
     * 例如："用户管理"、"角色分配"等，对应@OperLog注解的title属性
     */
    private String operation;

    /**
     * 业务类型
     * 例如："新增"、"修改"、"删除"等，对应@OperLog注解的businessType属性
     */
    private String businessType;

    /**
     * 调用的方法全名
     * 格式：包名.类名.方法名，例如：com.hubu.service.UserServiceImpl.addUser
     */
    private String method;

    /**
     * 请求参数
     * 方法调用时的参数JSON字符串，便于问题排查和操作复现
     */
    private String params;

    /**
     * 操作IP地址
     * 记录操作时使用的客户端IP地址，用于追踪操作来源
     */
    private String ip;

    /**
     * IP地址所在位置
     * 可选字段，可通过IP解析获取地理位置信息（城市/地区）
     */
    private String location;

    /**
     * 操作状态
     * 0：失败，1：成功，用于快速筛选成功/失败的操作记录
     */
    private Integer status;

    /**
     * 错误信息
     * 当操作失败时（status=0），记录具体的错误原因或异常堆栈信息
     */
    private String errorMsg;

    /**
     * 记录返回结果值
     */
    private String result;


    /**
     * 方法的执行时间，单位:毫秒
     */
    private long executeTime;

    /**
     * 操作时间
     * 记录操作发生的具体时间，默认使用操作执行时的系统时间
     */
    private LocalDateTime operTime;
}
