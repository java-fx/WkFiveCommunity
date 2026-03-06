package com.hubu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.pagehelper.PageInfo;
import com.hubu.entity.User;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public interface UserService extends IService<User> {

    /**
     * 更新用户
     *
     * @param user      用户
     * @param encodePwd 是否更新密码
     */
    void update(User user, boolean encodePwd);


    /**
     * 保存或者更新用户
     *
     * @param user 用户
     */
    boolean addOrUpdate(User user);

    /**
     * 找到所有用户
     *
     * @return List
     */
    List<User> findAll();


    PageInfo<User> getUserInfos(int pageNum, int pageSize);

    /**
     * 根据登录名找到用户
     * @param loginName 登录名
     * @return 用户
     */
    User findByLoginName(String loginName);

    /**
     * 增加登录失败次数
     */
    void incrementLoginFailureCount(String loginName);

    /**
     * 重置登录失败次数
     */
    void resetLoginFailureCount(String loginName);

    /**
     * 锁定账号
     */
    void lockAccount(String loginName, LocalDateTime lockTime);

    /**
     * 解锁账号 同时将登录失败次数重置为0
     * @param loginName loginName
     */
    void unLockAccount(String loginName);


    /**
     * 更新最近登录时间
     * @param userId userId
     * @param lastLoginTime lastLoginTime
     */
    void updateLastLoginTime( int userId,  LocalDateTime lastLoginTime);

    void updatePwd( int userId,  String pwd);


    /**
     * 根据用户ID查询用户及关联的角色、权限、菜单
     */
    User getUserWithRelations(Integer userId);

    /**
     * 批量查询用户及关联信息
     */
    List<User> getUsersWithRelations(List<Integer> userIds);


    /**
     * 保存用户角色、权限、菜单关联关系
     */
    boolean saveUserRelations(Integer userId, Set<Integer> roleIds, Set<Integer> permissionIds, Set<Integer> menuIds);

}