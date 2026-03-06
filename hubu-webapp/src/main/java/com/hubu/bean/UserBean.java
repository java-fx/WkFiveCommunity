package com.hubu.bean;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.hubu.entity.User;
import com.hubu.util.handle.SetTypeHandler;
import lombok.Data;

import java.util.Set;

/**
 * @author : fengx
 * @since : 2019/4/12 14:39
 *   返回给前端的user的password是不被序列化的，然而save  user必须要求password字段被序列化
 * @version 1.0
 */
//@Data
//public class UserBean extends User {
//
//
//    @JSONField(serialize = true)
//    private String password;
//
//    @Override
//    public String toString() {
//        return JSON.toJSONString(this);
//    }
//
//}


@Data
public class UserBean  {

    private Integer id;
    private String loginName;
    private String nickName;
    @JSONField(serialize = false)
    private String password;
    private String salt;
    private String tel;
    private String email;
    private Boolean locked = false;
    private Boolean adminUser;
    private String icon;
    private Set<Integer> roles;
    private Set<Integer> menus;
    private Set<Integer> permissions;




    @Override
    public String toString() {
        return JSON.toJSONString(this);
    }

}
