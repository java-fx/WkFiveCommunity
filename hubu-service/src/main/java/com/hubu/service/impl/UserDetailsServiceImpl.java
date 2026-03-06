package com.hubu.service.impl;


import com.google.common.collect.Lists;
import com.hubu.service.RoleManage;
import com.hubu.service.UserService;
import com.hubu.util.AppContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {


    @Autowired
    private UserService userService;


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 实际项目中应该从数据库查询用户信息

        com.hubu.entity.User user = userService.findByLoginName(username);

      if(null == user){
          throw new UsernameNotFoundException("用户不存在: " + username);
      }

        RoleManage roleManage = AppContext.getBean(RoleManage.class);
      // fixme todo

        Set<Integer> roleIdList = user.getRoleIds();
        List<String> roleList = Lists.newArrayList();


       if(null != roleIdList ){
           for(Integer roleId:roleIdList){
               roleList.add(roleManage.get(roleId).getName());
           }
       }


        return User.builder()
                .username(username)
                .password(user.getPassword())
                .roles(roleList.toArray(new String[0]))
                .build();

    }



}
