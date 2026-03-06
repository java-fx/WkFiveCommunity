// LogController.java
package com.hubu.controller;

import com.hubu.entity.SysLoginLog;
import com.hubu.entity.SysOperationLog;
import com.hubu.service.SysLoginLogService;
import com.hubu.service.SysOperationLogService;
import com.hubu.vo.PageResult;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/log")
@Tag(name = "日志类Controller", description = "LogLogLogLogLog")
public class LogController {

    @Autowired
    private SysOperationLogService operationLogService;

    @Autowired
    private SysLoginLogService loginLogService;

    @GetMapping("/operation")
    @PreAuthorize("hasRole('ADMIN')")
    public PageResult<SysOperationLog> getOperationLogs(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String businessType,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        return operationLogService.getOperationLogs(username, businessType, pageNum, pageSize);
    }

    @GetMapping("/login")
    @PreAuthorize("hasRole('ADMIN')")
    public PageResult<SysLoginLog> getLoginLogs(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        return loginLogService.getLoginLogs(username, status, pageNum, pageSize);
    }
}
