package com.hubu.controller;

import com.github.pagehelper.PageInfo;
import com.google.common.base.Strings;
import com.hubu.bean.RoleBean;
import com.hubu.bean.UserBean;
import com.hubu.entity.Role;
import com.hubu.entity.User;
import com.hubu.model.DSResponse;
import com.hubu.model.Status;
import com.hubu.service.RoleManage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/role-manage")
@RequiredArgsConstructor
@Tag(name = "后台角色管理", description = "后台角色管理")
public class RoleController {

    private RoleManage roleManage;

    /**
     * 获取系统所有的角色集合
     * @return role_list
     */
    @PostMapping("/list")
    public DSResponse list() {
        DSResponse dsResponse = new DSResponse(Status.SUCCESS);
        dsResponse.setData(roleManage.findAll());
        return dsResponse;
    }

    @PostMapping("/save_or_update")
    @Operation(summary = "新增角色", description = "创建新角色，角色名不可重复")
    public DSResponse save(@Valid @RequestBody RoleBean roleBean){
        DSResponse dsResponse = new DSResponse(Status.SUCCESS);
        Role role = new Role();
        BeanUtils.copyProperties(roleBean, role);
        roleManage.addOrUpdate(role);
        return dsResponse;

    }

    @GetMapping("/delete")
    public DSResponse delete(Integer id) {
        DSResponse dsResponse = new DSResponse(Status.SUCCESS);
        roleManage.delete(id);
        dsResponse.setMessage("删除角色成功");
        return dsResponse;
    }



    @Autowired
    public void setRoleManage(RoleManage roleManage) {
        this.roleManage = roleManage;
    }
}