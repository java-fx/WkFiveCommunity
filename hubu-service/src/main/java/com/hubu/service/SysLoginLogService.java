package com.hubu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hubu.entity.SysLoginLog;
import com.hubu.vo.PageResult;

public interface SysLoginLogService extends IService<SysLoginLog> {
    PageResult<SysLoginLog> getLoginLogs(String username, Integer status, Integer pageNum, Integer pageSize);
    SysLoginLog getLatestLoginLog(String username);
}