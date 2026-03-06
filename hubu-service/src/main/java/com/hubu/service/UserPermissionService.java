package com.hubu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hubu.entity.UserPermission;
import java.util.List;

public interface UserPermissionService extends IService<UserPermission> {
    List<Integer> getPermissionIdsByUserId(Integer userId);
    boolean saveUserPermissions(Integer userId, List<Integer> permissionIds);
}
