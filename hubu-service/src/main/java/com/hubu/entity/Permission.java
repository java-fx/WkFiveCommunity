package com.hubu.entity;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hubu.base.AbstractDataEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

@EqualsAndHashCode(callSuper = true)
@TableName("sys_permission")
@Data
public class Permission extends AbstractDataEntity<Permission> {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 角色名称
     */
    private String name;

    private String resource;




    public String toString() {
        return JSON.toJSONString(this,
                JSONWriter.Feature.WriteNulls,          // 对应 WriteMapNullValue（输出Map的空值）
                JSONWriter.Feature.WriteNullStringAsEmpty  // 对应 WriteNullStringAsEmpty（空字符串输出为""）
        );
    }
}
