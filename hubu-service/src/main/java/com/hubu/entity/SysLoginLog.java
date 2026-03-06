package com.hubu.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_login_log")
public class SysLoginLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private Integer status; // 0-失败，1-成功
    private String ip;
    private String location;
    private String browser;
    private String os;
    private String msg;
    private LocalDateTime loginTime;
    private LocalDateTime logoutTime;
}
