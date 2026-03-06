package com.hubu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hubu.entity.SysOperationLog;
import com.hubu.vo.PageResult;

public interface SysOperationLogService extends IService<SysOperationLog> {
    PageResult<SysOperationLog> getOperationLogs(String username, String businessType, Integer pageNum, Integer pageSize);
}