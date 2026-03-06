package com.hubu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hubu.entity.UserPermission;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserPermissionMapper extends BaseMapper<UserPermission> {
    /**
     * 根据用户ID查询权限ID列表
     */
    List<Integer> selectPermissionIdsByUserId(Integer userId);

    /**
     * 批量插入用户权限关联
     */
    int batchInsert(@Param("list") List<UserPermission> userPermissions);

    /**
     * 根据用户ID删除所有关联权限
     */
    int deleteByUserId(Integer userId);
}
