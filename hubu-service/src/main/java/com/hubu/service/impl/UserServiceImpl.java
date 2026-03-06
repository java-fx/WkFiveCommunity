package com.hubu.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.base.Strings;
import com.hubu.entity.User;
import com.hubu.entity.UserMenu;
import com.hubu.entity.UserPermission;
import com.hubu.entity.UserRole;
import com.hubu.mapper.UserMapper;
import com.hubu.mapper.UserMenuMapper;
import com.hubu.mapper.UserPermissionMapper;
import com.hubu.mapper.UserRoleMapper;
import com.hubu.service.*;
import com.hubu.util.BCryptPasswordEncoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private UserMapper userMapper;


    // 需要添加对应的Service注入
    private UserRoleService userRoleService;

    private UserMenuService userMenuService;

    private UserPermissionService userPermissionService;

    private UserRoleMapper userRoleMapper;
    private UserMenuMapper userMenuMapper;
    private UserPermissionMapper userPermissionMapper;

    // 用于标记事务是否成功提交的线程局部变量
    private final ThreadLocal<Boolean> transactionSuccess = new ThreadLocal<>();



    /**
     * Wrapper 承担了动态构建 WHERE 条件和更新字段的角色，让开发者可以用 Java 代码灵活控制更新逻辑，无需关注底层 SQL 拼接。
     *
     * @param user      用户
     * @param encodePwd 是否更新密码
     */
    @Override
    public void update(User user, boolean encodePwd) {
        if (encodePwd) {
            user.setPassword(new BCryptPasswordEncoder().encode(user.getPassword()));
        }
        baseMapper.update(user, new UpdateWrapper<>());
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addOrUpdate(User user) {
        try {
            boolean result;
            String password = user.getPassword();

            // 新增用户
            if (user.getId() == null) {
                user.setPassword(new BCryptPasswordEncoder().encode(user.getPassword()));
                result = save(user);
            } else {
                // 更新用户
                if (!Strings.isNullOrEmpty(password)) {
                    user.setPassword(new BCryptPasswordEncoder().encode(user.getPassword()));
                } else {
                    User oldUser = getById(user.getId());
                    user.setPassword(oldUser.getPassword());
                    user.setSalt(oldUser.getSalt());
                }
                result = updateById(user);
            }

            saveUserRelations(user.getId(),user.getRoleIds(),user.getPermissionIds(),user.getMenuIds());

            transactionSuccess.set(true);
            return result;
        } catch (Exception e) {
            log.error("用户添加/更新失败，用户ID: {}", user.getId(), e);
            throw e;
        } finally {
            try {
                if (Boolean.TRUE.equals(transactionSuccess.get())) {
                 //   reload(); FIXME TODO
                }
            } finally {
                transactionSuccess.remove();
            }
        }
    }


    @Override
    public List<User> findAll() {
        return baseMapper.findAll();
    }

    @Override
    public PageInfo<User> getUserInfos(int pageNum, int pageSize) {
        // 分页处理，查询优化
        PageHelper.startPage(pageNum, pageSize);
        List<User> personalInfos = userMapper.selectAll();
        return new PageInfo<>(personalInfos);
    }

    @Override
    public User findByLoginName(String loginName) {
        return userMapper.selectUserWithRelationsByName(loginName);
    }

    @Override
    public void incrementLoginFailureCount(String loginName) {
        userMapper.incrementLoginFailureCount(loginName);
    }

    @Override
    public void resetLoginFailureCount(String loginName) {
        userMapper.resetLoginFailureCount(loginName);
    }

    @Override
    public void lockAccount(String loginName, LocalDateTime lockTime) {
        userMapper.lockAccount(loginName, lockTime);
    }

    @Override
    public void unLockAccount(String loginName) {
        userMapper.unLockAccount(loginName);
    }

    @Override
    public void updateLastLoginTime(int userId, LocalDateTime lastLoginTime) {
        userMapper.updateLastLoginTime(userId, lastLoginTime);
    }

    @Override
    public void updatePwd(int userId, String pwd) {
        userMapper.updatePassword(userId,pwd);
    }


    @Override
    public User getUserWithRelations(Integer userId) {
        if (userId == null) {
            return null;
        }
        return baseMapper.selectUserWithRelations(userId);
    }

    @Override
    public List<User> getUsersWithRelations(List<Integer> userIds) {
        return baseMapper.selectUsersWithRelations(userIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveUserRelations(Integer userId, Set<Integer> roleIds, Set<Integer> permissionIds, Set<Integer> menuIds) {
        try {

            // 1. 处理角色关联
            userRoleMapper.deleteByUserId(userId);
            if (roleIds != null && !roleIds.isEmpty()) {
                List<UserRole> userRoles = roleIds.stream()
                        .map(roleId -> new UserRole(userId, roleId))
                        .collect(Collectors.toList());
                int roleInsertCount = userRoleMapper.batchInsert(userRoles);
                if (roleInsertCount != userRoles.size()) {
                    log.error("用户角色关联插入失败，预期插入{}条，实际插入{}条", userRoles.size(), roleInsertCount);
                    throw new RuntimeException("角色关联保存失败"); // 触发事务回滚
                }else {
                   // fixme todo
                }
            }

            // 2. 处理权限关联
            userPermissionMapper.deleteByUserId(userId);
            if (permissionIds != null && !permissionIds.isEmpty()) {
                List<UserPermission> userPermissions = permissionIds.stream()
                        .map(permissionId -> new UserPermission(userId, permissionId))
                        .collect(Collectors.toList());
                int permissionInsertCount = userPermissionMapper.batchInsert(userPermissions);
                if (permissionInsertCount != userPermissions.size()) {
                    log.error("用户权限关联插入失败，预期插入{}条，实际插入{}条", userPermissions.size(), permissionInsertCount);
                    throw new RuntimeException("权限关联保存失败"); // 触发事务回滚
                }
            }

            // 3. 处理菜单关联
            userMenuMapper.deleteByUserId(userId);
            if (menuIds != null && !menuIds.isEmpty()) {
                List<UserMenu> userMenus = menuIds.stream()
                        .map(menuId -> new UserMenu(userId, menuId))
                        .collect(Collectors.toList());
                int menuInsertCount = userMenuMapper.batchInsert(userMenus);
                if (menuInsertCount != userMenus.size()) {
                    log.error("用户菜单关联插入失败，预期插入{}条，实际插入{}条", userMenus.size(), menuInsertCount);
                    throw new RuntimeException("菜单关联保存失败"); // 触发事务回滚
                }
            }

            log.info("用户[{}]关联关系保存成功", userId);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            log.error("用户[{}]关联关系保存失败", userId, e);
            throw e; // 抛出异常，让事务管理器执行回滚
        }
    }

    @Autowired
    public void setUserMapper(UserMapper userMapper) {
        this.userMapper = userMapper;
    }




    @Autowired
    public void setUserMenuService(UserMenuService userMenuService) {
        this.userMenuService = userMenuService;
    }

    @Autowired
    public void setUserPermissionService(UserPermissionService userPermissionService) {
        this.userPermissionService = userPermissionService;
    }

    @Autowired
    public void setUserRoleService(UserRoleService userRoleService) {
        this.userRoleService = userRoleService;
    }
    @Autowired
    public void setUserMenuMapper(UserMenuMapper userMenuMapper) {
        this.userMenuMapper = userMenuMapper;
    }
    @Autowired
    public void setUserRoleMapper(UserRoleMapper userRoleMapper) {
        this.userRoleMapper = userRoleMapper;
    }

    @Autowired
    public void setUserPermissionMapper(UserPermissionMapper userPermissionMapper) {
        this.userPermissionMapper = userPermissionMapper;
    }
}