package com.hubu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.hubu.config.OnStartApplication;
import com.hubu.entity.Menu;
import com.hubu.service.MenuManage;
import com.hubu.service.MenuService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author : fengx
 * @version 1.0
 * @since : 2019/4/10 10:12
 */
@Service
@Slf4j
public class MenuManageImpl extends OnStartApplication implements MenuManage {

    private MenuService menuService;

    private final List<Menu> all;
    // 基于id索引
    private final Map<Integer, Menu> mapById;

    private final ReentrantLock reloadLock = new ReentrantLock();

    public MenuManageImpl() {
        all = Lists.newArrayList();
        mapById = Maps.newHashMap();
    }

    private void clear() {
        all.clear();
    }


    @Override
    public Menu get(Integer id) {
        return mapById.get(id);
    }

    @Override
    public Menu get(String name, Integer pid) {
        for (Menu menu : all) {
            if (name.equals(menu.getMenuName()) && pid.equals(menu.getParentId()))
                return menu;
        }
        return null;
    }

    @Override
    public List<Menu> findTop1LevelMenus() {
        return all.stream().filter(e -> Integer.valueOf(1).equals(e.getLevel())) //
                .collect(Collectors.toList());
    }

    @Override
    public List<Menu> findAll() {
        return all;
    }

    @Override
    public boolean update(Menu menu) {
        boolean update = menuService.updateById(menu);
        reload();
        return update;
    }

    @Override
    public boolean updateBatch(List<Menu> menus) {
        boolean update = menuService.saveOrUpdateBatch(menus);
        reload();
        return update;
    }

    @Override
    public boolean save(Menu menu) {
        boolean save = menuService.save(menu);
        reload();
        return save;
    }

    @Override
    public boolean saveBatch(List<Menu> menus) {
        boolean save = menuService.saveBatch(menus);
        reload();
        return save;
    }

    @Override
    public boolean delete(String id) {
        boolean delete = menuService.removeById(id);
        reload();
        return delete;
    }

    @Override
    public void reload() {
        // 使用lock
        reloadLock.lock(); // 替换tryLock()
        try {
            clear();
            List<Menu> menuList = menuService.list(new QueryWrapper<>());
            // 构建所有菜单的映射（含无效菜单）
            // 将一个Menu对象的列表（menuList）转换为一个以Menu的id为键、Menu对象本身为值的Map<Integer, Menu>集合。
            Map<Integer, Menu> allMenuMap = menuList.stream()
                    .collect(Collectors.toMap(Menu::getId, Function.identity()));

            // 过滤有效菜单
            List<Menu> validMenus = menuList.stream()
                    .filter(Menu::isActive)
                    .filter(e -> !e.isDelFlag())
                    .toList();
            all.addAll(validMenus);

            // 基于有效菜单构建mapById
            validMenus.forEach(menu -> mapById.put(menu.getId(), menu));

            // 构建父子关系（检查父菜单是否有效）
            validMenus.forEach(menu -> {
                Integer pid = menu.getParentId();
                if (pid != null && allMenuMap.containsKey(pid)) {
                    Menu father = allMenuMap.get(pid);
                    if (validMenus.contains(father)) { // 确保父菜单有效
                        father.addChild(menu);
                    }
                }
            });
        } finally {
            reloadLock.unlock();
        }


    }

    @Override
    public void onStartLoad() {
        try {
            reload();
        } catch (Exception e) {
            log.warn("load menu cache manage occur exception:", e);
        }
    }


    @Autowired
    public void setMenuService(MenuService menuService) {
        this.menuService = menuService;
    }
}
