package com.hubu.entity;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hubu.base.AbstractDataEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.util.Set;

@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
@Data
public class Role extends AbstractDataEntity<Role> {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 角色名称
     */
    private String name;

    private String code;
    private String description;
    /**
     * 0-启用  1-禁用
     */
    private int status;

    private Set<String> menus;

    @TableField(exist = false)
    private Set<Menu> menuSet;

    @TableField(exist = false)
    private Set<User> userSet;

    transient int count;




    public String toString() {
        return JSON.toJSONString(this,
                JSONWriter.Feature.WriteNulls,          // 对应 WriteMapNullValue（输出Map的空值）
                JSONWriter.Feature.WriteNullStringAsEmpty  // 对应 WriteNullStringAsEmpty（空字符串输出为""）
        );
    }
}
