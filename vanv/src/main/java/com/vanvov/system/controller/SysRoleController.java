package com.vanvov.system.controller;

import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.framework.web.service.SysPermissionService;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.system.domain.SysRole;
import com.vanvov.system.domain.SysUser;
import com.vanvov.system.service.ISysRoleService;
import com.vanvov.system.vo.SysRoleVo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.Arrays;

/**
 * 角色信息
 *
 * @author vanv
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/system/role")
public class SysRoleController {
    private final ISysRoleService roleService;
    private final TokenService tokenService;
    private final SysPermissionService permissionService;

    @SuccessHandle
    @PreAuthorize("hasPermission(#baseReq,'system:role:list,system:role:list,system:role:list,system:role:query')")
    @GetMapping("/list")
    public Object list(@NotNull SysRoleVo role) {
        return roleService.mList(role);
    }

    /**
     * 获取角色详情
     */
    @SuccessHandle
    @PreAuthorize("hasAuthority('system:role:query')")
    @GetMapping(value = "/{roleId}")
    public Object getInfo(@PathVariable Long roleId) {
        return roleService.lambdaQuery().eq(SysRole::getRoleId, roleId).one();
    }

    /**
     * 新增角色
     */
    @SuccessHandle
    @PreAuthorize("hasAuthority('system:role:add')")
    @PostMapping
    public Object add(@Validated @RequestBody SysRoleVo role) {
        roleService.insertRole(role);
        return role;
    }

    /**
     * 修改保存角色
     */
    @SuccessHandle
    @PreAuthorize("hasAuthority('system:role:edit')")
    @PutMapping
    public Object edit(@Validated @RequestBody SysRoleVo role) {
        roleService.updateRole(role);
        // 更新缓存用户权限
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        if (loginUser == null || loginUser.getUser() == null || loginUser.getUser().isAdmin()) return role;
        SysUser user = loginUser.getUser();
        // 更新权限
        tokenService.setLoginUser(new LoginUser(user, permissionService.getRolePermission(user), permissionService.getMenuPermission(user)));
        return role;
    }

    /**
     * 删除角色
     */
    @SuccessHandle
    @PreAuthorize("hasAuthority('system:role:remove')")
    @DeleteMapping("/{roleIds}")
    public Object remove(@PathVariable Long[] roleIds) {
        // 不允许删除基础角色
        roleIds = Arrays.stream(roleIds)
                .filter(t -> t != 1L)
                .filter(t -> t != 2L)
                .filter(t -> t != 100L)
                .filter(t -> t != 101L)
                .distinct().toArray(Long[]::new);

        if (roleIds.length == 0) return 0;
        return roleService.deleteRoleByIds(roleIds);
    }
}