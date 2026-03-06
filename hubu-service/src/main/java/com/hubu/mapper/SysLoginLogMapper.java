package com.hubu.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hubu.entity.SysLoginLog;

public interface SysLoginLogMapper extends BaseMapper<SysLoginLog> {
    SysLoginLog selectLatestByUsername(String username);
}
