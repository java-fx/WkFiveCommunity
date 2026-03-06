package com.hubu.controller;

import com.github.pagehelper.PageInfo;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import com.hubu.bean.UserBean;
import com.hubu.bean.UserUpdatePwdBean;
import com.hubu.dto.JwtAuthenticationResponse;
import com.hubu.dto.LoginRequest;
import com.hubu.dto.UserDTO;
import com.hubu.entity.User;
import com.hubu.model.DSResponse;
import com.hubu.model.Status;
import com.hubu.service.AuthenticationService;
import com.hubu.service.RoleManage;
import com.hubu.service.UserService;
import com.hubu.util.AppContext;
import com.hubu.util.BCryptPasswordEncoder;
import com.hubu.util.SessionUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/user-manage")
@RequiredArgsConstructor
@Tag(name = "后台用户管理", description = "后台用户管理")
public class UserController {

    private UserService userService;

    /**
     * 分页查询所有用户信息
     * 此处封装了一个UserDTO 主要为了屏蔽用户的密码信息以及不必要展示的字段信息。
     */
    @PostMapping("/page")
    public DSResponse page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        DSResponse dsResponse = new DSResponse(Status.SUCCESS);
        try {
            PageInfo<User> pageInfo = userService.getUserInfos(pageNum, pageSize);

            Map<String,Object> result = Maps.newConcurrentMap();
            dsResponse.setData(result);

            result.put("pageNum",pageInfo.getPageNum());
            result.put("pageSize",pageInfo.getPageSize());
            result.put("size",pageInfo.getSize());
            result.put("pages",pageInfo.getPages());
            result.put("total",pageInfo.getTotal());

            List<UserDTO> users = Lists.newArrayList();
            result.put("lists",users);
            for(User user:pageInfo.getList()){
                UserDTO userDTO = new UserDTO();
                BeanUtils.copyProperties( userService.getById(user.getId()),userDTO);
                users.add(userDTO);
            }

            dsResponse.setMessage("success");
        } catch (Exception e) {
            dsResponse.setMessage(e.getMessage());
        }
        return dsResponse;
    }

    /**
     * 检查登录名 是否已经存在
     * @param loginName loginName
     * @return /
     */
    @PostMapping("/validate_name")
    public DSResponse validateName(String loginName) {
        DSResponse dsResponse = new DSResponse(Status.FAILURE);
        if (Strings.isNullOrEmpty(loginName)) {
            dsResponse.setMessage("用户登录名不为空！");
            return dsResponse;
        }
        if (null != userService.findByLoginName(loginName)) {
            dsResponse.setMessage("用户登录名已存在，请选择其他名字");
            return dsResponse;
        }
        dsResponse.setStatus(Status.SUCCESS);
        dsResponse.setMessage("该名字可以使用");
        return dsResponse;
    }



    /**
     * 新增或者新增用户
     * 考虑到用户密码知悉范围，当前端获取用户list时，已经密码隐藏，故在更新用户时，若不更新密码，无需传参。
     * 此处封装了UserBean
     */
    @PostMapping("/save_or_update")
    @Operation(summary = "新增用户", description = "创建新用户，登录名不可重复")
    public DSResponse addUser(@Valid @RequestBody UserBean userBean) {

        String  currentUser = SessionUtil.getCurrentUsername();

        try {
            // 验证登录名是否存在(如果是新增的)

            User user = new User();

            BeanUtils.copyProperties(userBean, user);


            if (user.getId()==null) {
                if (userService.findByLoginName(userBean.getLoginName()) != null) {
                    return new DSResponse(Status.FAILURE, "登录名已存在");
                }
                user.setCreateUserName(currentUser);
            }
            user.setUpdateUserName(currentUser);

            // 调用服务层保存用户（密码会在service中加密处理）
            boolean success = userService.addOrUpdate(user);
            DSResponse dsResponse  =  success ?
                    new DSResponse(Status.SUCCESS, "用户创建或成功") :
                    new DSResponse(Status.FAILURE, "用户创建失败");
            dsResponse.setData(userService.findByLoginName(userBean.getLoginName()));
            return dsResponse;
        } catch (Exception e) {
            e.printStackTrace();
            return new DSResponse(Status.FAILURE, "操作异常：" + e.getMessage());
        }
    }

    @PostMapping("/update_pwd")
    @Operation(summary = "更新用户密码", description = "更新用户密码")
    public DSResponse updatePwd(@Valid @RequestBody UserUpdatePwdBean userBean) {

        String username = SessionUtil.getCurrentUsername();

        DSResponse dsResponse  = new DSResponse(Status.SUCCESS);
        if(Strings.isNullOrEmpty(username)){
            dsResponse.setStatus(Status.FAILURE);
            dsResponse.setMessage("用户不存在，请重试");
            return dsResponse;
        }
        if(!userBean.getConfirmPassword().equals(userBean.getNewPassword())){
            dsResponse.setStatus(Status.FAILURE);
            dsResponse.setMessage("新密码和确认新密码，输入错误，请重试。");
            return dsResponse;
        }
        User updateUser = userService.findByLoginName(username);
        if(null==updateUser){
            dsResponse.setStatus(Status.FAILURE);
            dsResponse.setMessage("用户不存在，请重试");
            return dsResponse;
        }
        boolean confirmPwd = new BCryptPasswordEncoder().matches(userBean.getOldPassword(), updateUser.getPassword());
        if(!confirmPwd){
            dsResponse.setStatus(Status.FAILURE);
            dsResponse.setMessage("原密码错误，请重试");
            return dsResponse;
        }


        try {
            // 验证登录名是否存在(如果是新增的)
            String unEncryptedPwd = userBean.getNewPassword();

            String pwd = new BCryptPasswordEncoder().encode(unEncryptedPwd);
            userService.updatePwd(updateUser.getId(),pwd);
            dsResponse.setData(userService.findByLoginName(username));
            return dsResponse;
        } catch (Exception e) {
            return new DSResponse(Status.FAILURE, "操作异常：" + e.getMessage());
        }
    }


    @PostMapping("/reset_pwd")
    @Operation(summary = "重置用户密码", description = "重置用户密码")
    public DSResponse resetPwd(@Valid @RequestBody UserBean userBean) {

        DSResponse dsResponse  = new DSResponse(Status.SUCCESS);
        try {
            // 验证登录名是否存在(如果是新增的)
            String unEncryptedPwd = userBean.getPassword();

            if (userBean.getId() == null||Strings.isNullOrEmpty(unEncryptedPwd)) {
                dsResponse.setStatus(Status.FAILURE);
                dsResponse.setMessage("用户为空，请重试");
                return dsResponse;
            }
            User updateUser = userService.getById(userBean.getId());
            if (updateUser == null) {
                dsResponse.setStatus(Status.FAILURE);
                dsResponse.setMessage("用户不存在，请重试");
                return dsResponse;
            }

            String pwd = new BCryptPasswordEncoder().encode(unEncryptedPwd);
            userService.updatePwd(userBean.getId(),pwd);
            dsResponse.setData(userService.findByLoginName(userBean.getLoginName()));
            return dsResponse;
        } catch (Exception e) {
            return new DSResponse(Status.FAILURE, "操作异常：" + e.getMessage());
        }
    }


    /**
     * 删除用户
     */
    @GetMapping("/delete")
    @Operation(summary = "删除用户", description = "根据ID删除用户")
    public DSResponse deleteUser(
            @Parameter(description = "用户ID") Integer id) {
        try {
            if (id == null) {
                return new DSResponse(Status.FAILURE, "用户ID不能为空");
            }
            boolean success = userService.removeById(id);
            return success ?
                    new DSResponse(Status.SUCCESS, "用户删除成功") :
                    new DSResponse(Status.FAILURE, "用户删除失败");
        } catch (Exception e) {
            return new DSResponse(Status.FAILURE, "操作异常：" + e.getMessage());
        }
    }

    /**
     * 根据ID查询用户
     */
    @GetMapping("/get")
    @Operation(summary = "查询单个用户", description = "根据ID获取用户详细信息")
    public DSResponse getUserById(
            @Parameter(description = "用户ID")Integer id) {
        try {
            User user = userService.getById(id);
            if (user == null) {
                return new DSResponse(Status.FAILURE, "未找到该用户");
            }
            // 脱敏处理：清除密码字段
            user.setPassword(null);
            user.setSalt(null);
            DSResponse dsResponse = new DSResponse(Status.SUCCESS);
            dsResponse.setData(user);
            return dsResponse;
        } catch (Exception e) {
            return new DSResponse(Status.FAILURE, "操作异常：" + e.getMessage());
        }
    }

    /**
     * 根据ID查询用户及关联的角色、权限、菜单
     */
    @GetMapping("/get-with-relations")
    @Operation(summary = "查询用户及关联信息", description = "根据ID获取用户及其关联的角色、权限和菜单信息")
    public DSResponse getUserWithRelations(
            @Parameter(description = "用户ID") @RequestParam Integer id) {
        try {
            User user = userService.getUserWithRelations(id);
            if (user == null) {
                return new DSResponse(Status.FAILURE, "未找到该用户");
            }
            // 脱敏处理：清除密码字段
            user.setPassword(null);
            user.setSalt(null);

            DSResponse dsResponse = new DSResponse(Status.SUCCESS);
            dsResponse.setData(user);
            return dsResponse;
        } catch (Exception e) {
            return new DSResponse(Status.FAILURE, "操作异常：" + e.getMessage());
        }
    }


    @Autowired
    public void setUserService(UserService userService) {
        this.userService = userService;
    }

}