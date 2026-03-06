package com.hubu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hubu.entity.Role;

import java.util.List;

public interface RoleService extends IService<Role> {

    boolean addOrUpdate(Role role);

    List<Role> findAll();



}
