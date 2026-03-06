package com.hubu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.hubu.config.OnStartApplication;
import com.hubu.entity.Role;
import com.hubu.entity.User;
import com.hubu.service.RoleManage;
import com.hubu.service.RoleService;
import com.hubu.util.BCryptPasswordEncoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

/**
 * @author : fengx
 * @version 1.0
 * @since : 2019/4/11 16:01
 */
@Service
@Slf4j
public class RoleManageImpl extends OnStartApplication implements RoleManage {

    private final List<Role> all;
    private final Map<Integer, Role> mapById;

    private final RoleService roleService;

    private final ReentrantLock reloadLock = new ReentrantLock();

    // 用于标记事务是否成功提交的线程局部变量
    private final ThreadLocal<Boolean> transactionSuccess = new ThreadLocal<>();


    private void clear() {
        all.clear();
        mapById.clear();
    }

    @Override
    public Role get(Integer id) {
        return mapById.get(id);
    }


    @Override
    public List<Role> findAll() {
        return all;
    }

    @Override
    public boolean addOrUpdate(Role role) {
        try {
            boolean result;
            // 所有操作成功完成，标记事务为成功
            transactionSuccess.set(true);
            result = roleService.addOrUpdate(role);
            return result;
        } catch (Exception e) {
            // 记录异常日志，异常会触发事务回滚
            log.error("角色添加/更新失败，角色ID: {}", role.getId(), e);
            throw e; // 抛出异常让事务管理器处理回滚
        } finally {
            try {
                // 仅在事务成功提交时刷新缓存
                if (Boolean.TRUE.equals(transactionSuccess.get())) {
                    reload();
                }
            } finally {
                // 确保清理ThreadLocal，避免内存泄漏
                transactionSuccess.remove();
            }
        }
    }

    @Override
    public boolean delete(Integer id) {
        try {
            boolean result;
            // 所有操作成功完成，标记事务为成功
            transactionSuccess.set(true);
            result = roleService.removeById(id);
            return result;
        } catch (Exception e) {
            // 记录异常日志，异常会触发事务回滚
            log.error("角色删除失败，角色ID: {}", id, e);
            throw e; // 抛出异常让事务管理器处理回滚
        } finally {
            try {
                // 仅在事务成功提交时刷新缓存
                if (Boolean.TRUE.equals(transactionSuccess.get())) {
                    reload();
                }
            } finally {
                // 确保清理ThreadLocal，避免内存泄漏
                transactionSuccess.remove();
            }
        }
    }


    @Override
    public void reload() {
        // lock
        reloadLock.lock(); // 替换tryLock()
        try {
            clear();
            List<Role> roles = roleService.list(new QueryWrapper<>());
            all.addAll(roles);
            roles.forEach(role -> mapById.put(role.getId(), role));
        } finally {
            reloadLock.unlock();
        }
    }


    @Override
    public void onStartLoad() {
        try {
            reload();
        } catch (Exception e) {
            log.warn("load role cache manage occur exception:", e);
        }
    }

    // 替换原有的setter注入
    @Autowired
    public RoleManageImpl(RoleService roleService) {
        this.roleService = roleService;
        this.all = Lists.newArrayList();
        this.mapById = Maps.newHashMap();
    }
}
