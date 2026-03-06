package com.hubu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hubu.entity.UserRole;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserRoleService extends IService<UserRole> {

    List<Integer> getRoleIdsByUserId(Integer userId);

    boolean saveUserRoles(Integer userId, List<Integer> roleIds);

    /**
     * 根据用户ID删除所有关联角色
     */
    int deleteByUserId(Integer userId);


    /**
     * 批量插入用户角色关联
     */
    int batchInsert( List<UserRole> userRoles);


}