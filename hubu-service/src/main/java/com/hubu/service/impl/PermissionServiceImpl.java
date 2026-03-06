package com.hubu.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hubu.entity.Permission;
import com.hubu.entity.Role;
import com.hubu.mapper.PermissionMapper;
import com.hubu.mapper.RoleMapper;
import com.hubu.service.PermissionService;
import com.hubu.service.RoleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


/**
 * @author fengx
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements PermissionService {



}
