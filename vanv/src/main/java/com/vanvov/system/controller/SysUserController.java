package com.vanvov.system.controller;

import cn.hutool.core.lang.Validator;
import com.vanvov.common.constant.UserConstants;
import com.vanvov.common.core.domain.entity.SysRole;
import com.vanvov.common.core.domain.entity.SysUser;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.SecurityUtils;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.system.service.ISysRoleService;
import com.vanvov.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户信息
 *
 * @author vanv
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/system/user")
public class SysUserController {
    private final ISysUserService userService;
    private final ISysRoleService roleService;

    /**
     * 获取用户列表
     */
    @SuccessHandle(2)
    @PreAuthorize("@ss.hasPermi('system:user:list')")
    @GetMapping("/list")
    public Object list(SysUser user) {
        return userService.selectPageUserList(user);
    }

    /**
     * 根据用户编号获取详细信息
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:user:query')")
    @GetMapping(value = {"/", "/{userId}"})
    public Object getInfo(@PathVariable(value = "userId", required = false) Long userId) {
        Map<String, Object> ajax = new HashMap<>();
        List<SysRole> roles = roleService.selectRoleAll();
        ajax.put("roles", SysUser.isAdmin(userId) ? roles : roles.stream().filter(r -> !r.isAdmin()).collect(Collectors.toList()));
        if (Validator.isNotNull(userId)) {
            ajax.put("user", userService.selectUserById(userId));
            ajax.put("roleIds", roleService.selectRoleListByUserId(userId));
        }
        return ajax;
    }

    /**
     * 新增用户
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:user:add')")
    @PostMapping
    public Object add(@Validated @RequestBody SysUser user) {
        if (UserConstants.NOT_UNIQUE.equals(userService.checkUserNameUnique(user.getUserName()))) {
            throw new CustomI18nException("user.account.repeat", user.getUserName());
        }
        if (Validator.isNotEmpty(user.getTelephone()) && UserConstants.NOT_UNIQUE.equals(userService.checkPhoneUnique(user))) {
            throw new CustomI18nException("user.phone.repeat", user.getTelephone());
        }
        if (Validator.isNotEmpty(user.getEmail()) && UserConstants.NOT_UNIQUE.equals(userService.checkEmailUnique(user))) {
            throw new CustomI18nException("user.email.repeat", user.getEmail());
        }
        user.setCreateBy(SecurityUtils.getUsername());
        user.setPassword(SecurityUtils.encryptPassword(user.getPassword()));
        user.setRoleIds(new Long[]{2L});
        return userService.insertUser(user);
    }

    /**
     * 修改用户
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    @PutMapping
    public Object edit(@Validated @RequestBody SysUser user) {
        userService.checkUserAllowed(user);
        if (Validator.isNotEmpty(user.getTelephone()) && UserConstants.NOT_UNIQUE.equals(userService.checkPhoneUnique(user))) {
            throw new CustomI18nException("user.phone.repeat", user.getTelephone());
        }
        if (Validator.isNotEmpty(user.getEmail()) && UserConstants.NOT_UNIQUE.equals(userService.checkEmailUnique(user))) {
            throw new CustomI18nException("user.email.repeat", user.getEmail());
        }
        user.setUpdateBy(SecurityUtils.getUsername());
        return userService.updateUser(user);
    }

    /**
     * 删除用户
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:user:remove')")
    @DeleteMapping("/{userIds}")
    public Object remove(@PathVariable Long[] userIds) {
        return userService.deleteUserByIds(userIds);
    }

    /**
     * 重置密码
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:user:resetPwd')")
    @PutMapping("/resetPwd")
    public Object resetPwd(@RequestBody SysUser user) {
        userService.checkUserAllowed(user);
        user.setPassword(SecurityUtils.encryptPassword(user.getPassword()));
        user.setUpdateBy(SecurityUtils.getUsername());
        return userService.resetPwd(user);
    }

    /**
     * 状态修改
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    @PutMapping("/changeStatus")
    public Object changeStatus(@RequestBody SysUser user) {
        userService.checkUserAllowed(user);
        user.setUpdateBy(SecurityUtils.getUsername());
        return userService.updateUserStatus(user);
    }
}
