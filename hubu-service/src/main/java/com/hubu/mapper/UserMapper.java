package com.hubu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hubu.entity.Role;
import com.hubu.entity.User;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Update({"update sys_user set password = #{password} where id = #{id}"})
   // void updatePassword(User user);
    void updatePassword(@Param("id") int id, @Param("password") String password);

    @ResultMap("BaseResultMap")
    @Select("SELECT * FROM sys_user")
    List<User> findAll();

    User findByLoginName(String loginName);

    void add(User user);

    User selectUserByMap(Map<String, Object> map);

    void saveUserRoles(@Param("userId") String id, @Param("roleIds") Set<Role> roles);

    void dropUserRolesByUserId(@Param("userId") String id);

    /**
     * 查询所有用户信息（支持分页）
     *
     * @return 用户信息列表
     */
    List<User> selectAll();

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
    void lockAccount(@Param("loginName") String loginName, @Param("lockTime") LocalDateTime lockTime);

    /**
     * 解锁账号
     * @param loginName loginName
     */
    void unLockAccount(@Param("loginName") String loginName);


    /**
     * 更新最近登录时间
     * @param id id
     * @param lastLoginTime lastLoginTime
     */
    void updateLastLoginTime(@Param("id") int id, @Param("lastLoginTime") LocalDateTime lastLoginTime);


    int  updateById( @Param("user") User user);

    /**
     * 根据用户ID查询用户及关联的角色、权限、菜单
     */
    User selectUserWithRelations(@Param("userId") Integer userId);
    User selectUserWithRelationsByName(@Param("loginName") String loginName);

    List<User> selectUsersWithRelations(@Param("userIds") List<Integer> userIds);

}