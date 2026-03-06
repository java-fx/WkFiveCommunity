package com.hubu.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hubu.entity.UserPermission;
import com.hubu.mapper.UserPermissionMapper;
import com.hubu.service.UserPermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserPermissionServiceImpl extends ServiceImpl<UserPermissionMapper, UserPermission> implements UserPermissionService {

    @Override
    public List<Integer> getPermissionIdsByUserId(Integer userId) {
        return baseMapper.selectPermissionIdsByUserId(userId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean saveUserPermissions(Integer userId, List<Integer> permissionIds) {
        // 先删除原有关联
        baseMapper.deleteByUserId(userId);

        // 批量插入新关联
        if (permissionIds != null && !permissionIds.isEmpty()) {
            List<UserPermission> userPermissions = permissionIds.stream()
                    .map(menuId -> new UserPermission(userId, menuId))
                    .collect(Collectors.toList());
            return baseMapper.batchInsert(userPermissions) > 0;
        }
        return true;
    }
}