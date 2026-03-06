package com.hubu.dto;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.annotation.JSONField;
import com.hubu.entity.Menu;
import com.hubu.entity.Permission;
import com.hubu.entity.Role;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * @author : fengx
 * @since : 2019/4/12 14:39
 *   返回给前端的user的password是不被序列化的，然而save  user必须要求password字段被序列化
 * @version 1.0
 */


@Data
public class UserDTO {

    private Integer id;
    private String loginName;
    private String nickName;
  //  @JSONField(serialize = false)
  //  private String password;
    private String salt;
    private String tel;
    private String email;
    private Boolean locked = false;
    private Boolean adminUser;
    private String icon;
    private LocalDateTime lastLoginTime;
    private Set<Role> roleList;

    // fixme todo
//    private Set<Menu> menus;
//    private Set<Permission> permissions;




    @Override
    public String toString() {
        return JSON.toJSONString(this);
    }

}
