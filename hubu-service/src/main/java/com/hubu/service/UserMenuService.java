package com.hubu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hubu.entity.UserMenu;
import java.util.List;

public interface UserMenuService extends IService<UserMenu> {
    List<Integer> getMenuIdsByUserId(Integer userId);
    boolean saveUserMenus(Integer userId, List<Integer> menuIds);
}