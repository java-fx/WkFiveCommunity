package com.hubu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hubu.entity.UserMenu;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserMenuMapper extends BaseMapper<UserMenu> {
    /**
     * 根据用户ID查询菜单ID列表
     */
    List<Integer> selectMenuIdsByUserId(Integer userId);

    /**
     * 批量插入用户菜单关联
     */
    int batchInsert(@Param("list") List<UserMenu> userMenus);

    /**
     * 根据用户ID删除所有关联菜单
     */
    int deleteByUserId(Integer userId);

}