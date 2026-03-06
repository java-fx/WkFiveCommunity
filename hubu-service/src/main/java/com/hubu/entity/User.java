package com.hubu.entity;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import com.alibaba.fastjson2.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hubu.base.AbstractDataEntity;
import com.hubu.util.handle.SetTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.TreeSet;

import com.google.common.collect.Sets;

/**
 * @author fengx
 * 用户登陆的实体类，主要是登录名、密码以及为之分配的角色、权限、菜单等
 */
@EqualsAndHashCode(callSuper = false)
@TableName("sys_user")
@Data
public class User extends AbstractDataEntity<User> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 登录名
     */
    @TableField("login_name")
    private String loginName;

    /**
     * 昵称
     */
    @TableField(value = "nick_name")
    private String nickName;

    /**
     * 密码
     */
    private String password;

    /**
     * shiro加密盐
     */
    private String salt;

    /**
     * 手机号码
     */
    private String tel;

    /**
     * 邮箱地址
     */
    private String email;

    /**
     * 账户是否锁定
     */
    private Boolean locked = false;

    /**
     * 账户是否后台用户
     */
    @TableField(value = "is_admin")
    private Boolean adminUser;

    private String icon;



    /**
     * 登录失败次数
     */
    @TableField("login_failure_count")
    private Integer loginFailureCount = 0;

    /**
     * 账号锁定时间
     */
    @TableField("lock_time")
    private LocalDateTime lockTime;

    /**
     * 最后登录时间
     */
    @TableField("last_login_time")
    private LocalDateTime lastLoginTime;


    @JSONField(serialize = false)
    transient int count;

    // 关联对象集合，不存储在当前表中
    @TableField(exist = false)
    private Set<Role> roleList = Sets.newHashSet();

    @TableField(exist = false)
    private Set<Permission> permissionsList= Sets.newHashSet();

    @TableField(exist = false)
    private TreeSet<Menu> menuList = Sets.newTreeSet();



    @TableField(exist = false)
    private Set<Integer> roleIds;
    @TableField(exist = false)
    private  Set<Integer> permissionIds;
    @TableField(exist = false)
    private Set<Integer> menuIds;


    @Override
    public String toString() {
        return JSON.toJSONString(this,
                JSONWriter.Feature.WriteNulls,          // 对应 WriteMapNullValue（输出Map的空值）
                JSONWriter.Feature.WriteNullStringAsEmpty  // 对应 WriteNullStringAsEmpty（空字符串输出为""）
        );
    }
}