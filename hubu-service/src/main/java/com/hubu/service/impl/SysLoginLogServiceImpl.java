package com.hubu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hubu.entity.SysLoginLog;
import com.hubu.mapper.SysLoginLogMapper;
import com.hubu.service.SysLoginLogService;
import com.hubu.vo.PageResult;
import org.springframework.stereotype.Service;

@Service
public class SysLoginLogServiceImpl extends ServiceImpl<SysLoginLogMapper, SysLoginLog> implements SysLoginLogService {
    @Override
    public PageResult<SysLoginLog> getLoginLogs(String username, Integer status, Integer pageNum, Integer pageSize) {
        Page<SysLoginLog> page = new Page<>(pageNum, pageSize);
        QueryWrapper<SysLoginLog> queryWrapper = new QueryWrapper<>();

        if (username != null && !username.isEmpty()) {
            queryWrapper.like("username", username);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }

        queryWrapper.orderByDesc("login_time");
        page(page, queryWrapper);

        return new PageResult<>(page.getTotal(), page.getRecords());
    }

    @Override
    public SysLoginLog getLatestLoginLog(String username) {
        return baseMapper.selectLatestByUsername(username);
    }
}