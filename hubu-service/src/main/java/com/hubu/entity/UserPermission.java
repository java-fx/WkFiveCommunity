package com.hubu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@TableName("user_permission")
@Data
public class UserPermission implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer userId;

    private Integer permissionId;

    public UserPermission() {}

    public UserPermission(Integer userId, Integer permissionId) {
        this.userId = userId;
        this.permissionId = permissionId;
    }
}