package com.hubu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hubu.entity.SysOperationLog;
import com.hubu.mapper.SysOperationLogMapper;
import com.hubu.service.SysOperationLogService;
import com.hubu.vo.PageResult;
import org.springframework.stereotype.Service;

@Service
public class SysOperationLogServiceImpl extends ServiceImpl<SysOperationLogMapper, SysOperationLog> implements SysOperationLogService {
    @Override
    public PageResult<SysOperationLog> getOperationLogs(String username, String businessType, Integer pageNum, Integer pageSize) {
        Page<SysOperationLog> page = new Page<>(pageNum, pageSize);
        QueryWrapper<SysOperationLog> queryWrapper = new QueryWrapper<>();

        if (username != null && !username.isEmpty()) {
            queryWrapper.like("username", username);
        }
        if (businessType != null && !businessType.isEmpty()) {
            queryWrapper.eq("business_type", businessType);
        }

        queryWrapper.orderByDesc("oper_time");
        page(page, queryWrapper);

        return new PageResult<>(page.getTotal(), page.getRecords());
    }

}