package com.hubu.service;

import com.hubu.entity.Role;

import java.util.List;

public interface RoleManage {

    Role get(Integer id);

    List<Role> findAll();

    boolean addOrUpdate(Role role);

    boolean delete(Integer id);

    void reload();

}
