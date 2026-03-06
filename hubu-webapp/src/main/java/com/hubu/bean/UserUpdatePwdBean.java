package com.hubu.bean;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Data;

import java.util.Set;

@Data
public class UserUpdatePwdBean {


    private String newPassword;
    private String oldPassword;
    private String confirmPassword;





    @Override
    public String toString() {
        return JSON.toJSONString(this);
    }

}
