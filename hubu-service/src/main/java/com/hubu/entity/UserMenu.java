package com.hubu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@TableName("user_menu")
@Data
public class UserMenu implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer userId;

    private Integer menuId;

    public UserMenu() {}

    public UserMenu(Integer userId, Integer menuId) {
        this.userId = userId;
        this.menuId = menuId;
    }
}