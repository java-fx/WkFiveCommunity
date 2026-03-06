// UserRoleServiceImpl.java
package com.hubu.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hubu.entity.UserRole;
import com.hubu.mapper.UserRoleMapper;
import com.hubu.service.UserRoleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserRoleServiceImpl extends ServiceImpl<UserRoleMapper, UserRole> implements UserRoleService {

    @Override
    public List<Integer> getRoleIdsByUserId(Integer userId) {
        return baseMapper.selectRoleIdsByUserId(userId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean saveUserRoles(Integer userId, List<Integer> roleIds) {
        // 先删除原有关联
        baseMapper.deleteByUserId(userId);

        // 批量插入新关联
        if (roleIds != null && !roleIds.isEmpty()) {
            List<UserRole> userRoles = roleIds.stream()
                    .map(roleId -> new UserRole(userId, roleId))
                    .collect(Collectors.toList());
            return baseMapper.batchInsert(userRoles) > 0;
        }
        return true;
    }

    @Override
    public int deleteByUserId(Integer userId) {
        return baseMapper.deleteByUserId(userId);
    }

    @Override
    public int batchInsert(List<UserRole> userRoles) {
        return baseMapper.batchInsert(userRoles);
    }
}
