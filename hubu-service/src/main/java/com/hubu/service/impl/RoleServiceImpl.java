package com.hubu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hubu.entity.Role;
import com.hubu.mapper.RoleMapper;
import com.hubu.service.RoleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


/**
 * @author fengx
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    @Override
    public boolean addOrUpdate(Role role) {
       return this.saveOrUpdate(role);
    }

    @Override
    public List<Role> findAll() {
        return baseMapper.selectList(new QueryWrapper<>());
    }


}
