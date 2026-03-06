package com.hubu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hubu.entity.User;
import com.hubu.entity.UserRole;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserRoleMapper extends BaseMapper<UserRole> {
    /**
     * 根据用户ID查询角色ID列表
     */
    List<Integer> selectRoleIdsByUserId(Integer userId);

    /**
     * 批量插入用户角色关联
     */
    int batchInsert(@Param("list") List<UserRole> userRoles);

    /**
     * 根据用户ID删除所有关联角色
     */
    int deleteByUserId(Integer userId);

    /**
     * 根据角色ID查询用户列表
     */
    List<User> selectUsersByRoleId(Integer roleId);
}
