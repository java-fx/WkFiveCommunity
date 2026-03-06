package com.hubu.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hubu.entity.UserMenu;
import com.hubu.mapper.UserMenuMapper;
import com.hubu.service.UserMenuService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserMenuServiceImpl extends ServiceImpl<UserMenuMapper, UserMenu> implements UserMenuService {

    @Override
    public List<Integer> getMenuIdsByUserId(Integer userId) {
        return baseMapper.selectMenuIdsByUserId(userId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean saveUserMenus(Integer userId, List<Integer> menuIds) {
        // 先删除原有关联
        baseMapper.deleteByUserId(userId);

        // 批量插入新关联
        if (menuIds != null && !menuIds.isEmpty()) {
            List<UserMenu> userMenus = menuIds.stream()
                    .map(menuId -> new UserMenu(userId, menuId))
                    .collect(Collectors.toList());
            return baseMapper.batchInsert(userMenus) > 0;
        }
        return true;
    }
}