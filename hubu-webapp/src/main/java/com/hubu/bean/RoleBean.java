package com.hubu.bean;


import lombok.Data;
import lombok.ToString;



@Data
@ToString
public class RoleBean {

    // 主键
    private Integer id;
    // 角色名称
    private String name;
    // 编码
    private String code;
    // 描述
    private String description;
    // 状态 0-启用  1-禁用 默认启用
    private int status ;

}
