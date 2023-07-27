package com.vanvov.system.controller;

import cn.hutool.core.lang.Validator;
import com.vanvov.common.constant.UserConstants;
import com.vanvov.common.core.domain.entity.SysRole;
import com.vanvov.common.core.domain.model.LoginUser;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.SecurityUtils;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.framework.web.service.SysPermissionService;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.system.service.ISysRoleService;
import com.vanvov.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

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

    private final ISysUserService userService;

    @SuccessHandle(2)
    @PreAuthorize("@ss.hasPermi('system:role:list')")
    @GetMapping("/list")
    public Object list(SysRole role) {
        return roleService.selectPageRoleList(role);
    }

    /**
     * 根据角色编号获取详细信息
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:role:query')")
    @GetMapping(value = "/{roleId}")
    public Object getInfo(@PathVariable Long roleId) {
        return roleService.selectRoleById(roleId);
    }

    /**
     * 新增角色
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:role:add')")
    @PostMapping
    public Object add(@Validated @RequestBody SysRole role) {
        if (UserConstants.NOT_UNIQUE.equals(roleService.checkRoleNameUnique(role))) {
            throw new CustomI18nException("role.name.repeat", role.getRoleName());
        }
        if (UserConstants.NOT_UNIQUE.equals(roleService.checkRoleKeyUnique(role))) {
            throw new CustomI18nException("role.perms.repeat", role.getRoleKey());
        }
        role.setCreateBy(SecurityUtils.getUsername());
        return roleService.insertRole(role);

    }

    /**
     * 修改保存角色
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @PutMapping
    public Object edit(@Validated @RequestBody SysRole role) {
        roleService.checkRoleAllowed(role);
        if (UserConstants.NOT_UNIQUE.equals(roleService.checkRoleNameUnique(role))) {
            throw new CustomI18nException("role.name.repeat", role.getRoleName());
        }
        if (UserConstants.NOT_UNIQUE.equals(roleService.checkRoleKeyUnique(role))) {
            throw new CustomI18nException("role.perms.repeat", role.getRoleKey());
        }
        role.setUpdateBy(SecurityUtils.getUsername());

        if (roleService.updateRole(role) > 0) {
            // 更新缓存用户权限
            LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
            if (Validator.isNotNull(loginUser.getUser()) && !loginUser.getUser().isAdmin()) {
                loginUser.setPermissions(permissionService.getMenuPermission(loginUser.getUser()));
                loginUser.setUser(userService.selectUserByUserName(loginUser.getUser().getUserName()));
                tokenService.setLoginUser(loginUser);
            }
            return "SUCCESS";
        }
        throw new CustomI18nException();
    }

    /**
     * 修改保存数据权限
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @PutMapping("/dataScope")
    public Object dataScope(@RequestBody SysRole role) {
        roleService.checkRoleAllowed(role);
        return roleService.authDataScope(role);
    }

    /**
     * 状态修改
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:role:edit')")
    @PutMapping("/changeStatus")
    public Object changeStatus(@RequestBody SysRole role) {
        roleService.checkRoleAllowed(role);
        role.setUpdateBy(SecurityUtils.getUsername());
        return roleService.updateRoleStatus(role);
    }

    /**
     * 删除角色
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:role:remove')")
    @DeleteMapping("/{roleIds}")
    public Object remove(@PathVariable Long[] roleIds) {
        return roleService.deleteRoleByIds(roleIds);
    }

    /**
     * 获取角色选择框列表
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:role:query')")
    @GetMapping("/optionselect")
    public Object optionselect() {
        return roleService.selectRoleAll();
    }
}
