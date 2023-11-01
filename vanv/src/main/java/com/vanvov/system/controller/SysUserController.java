package com.vanvov.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.common.utils.SecurityUtils;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.system.domain.SysRole;
import com.vanvov.system.domain.SysUser;
import com.vanvov.system.service.ISysRoleService;
import com.vanvov.system.service.ISysUserService;
import com.vanvov.system.vo.SysRoleVo;
import com.vanvov.system.vo.SysUserVo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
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
    @Deprecated
    @GenParamValue(oneself = true)
    @PreAuthorize("hasAuthority('system:user:list')")
    @GetMapping("/list")
    public Object list(SysUserVo user) {
        IPage<SysUserVo> iPage = userService.mListPage(user);
        Map<String, Object> resp = new HashMap<>();
        resp.put("msg", "查询成功");
        resp.put("total", (int) iPage.getTotal());
        resp.put("rows", iPage.getRecords());
        resp.put("code", HttpStatus.OK.value());
        return resp;
    }

    /**
     * 根据用户编号获取详细信息
     */
    @SuccessHandle
    @PreAuthorize("hasAuthority('system:user:query')")
    @GetMapping(value = {"/", "/{userId}"})
    public Object getInfo(@PathVariable(value = "userId", required = false) Long userId) {
        Map<String, Object> ajax = new HashMap<>();
        SysUser sysUser = userService.getById(userId);
        sysUser.setPassword(null);
        ajax.put("user", sysUser);
        if (sysUser.getUserId() != null) {
            Set<SysRole> list = roleService.list().stream().filter(t -> 0 == t.getDeptId() || t.getDeptId().equals(sysUser.getDeptId())).collect(Collectors.toSet());
            if (sysUser.isAdmin()) {
                ajax.put("roles", list);
            } else {
                ajax.put("roles", list.stream().map(t -> CglibBeanCopierUtils.copyProperties(t, SysRoleVo.class)).peek(t -> t.setDisable(t.getRoleId() <= 101)).collect(Collectors.toSet()));
            }
            ajax.put("roleIds", roleService.selectRolesByUserId(userId, stream -> stream).map(SysRole::getRoleId).collect(Collectors.toSet()));
        }
        return ajax;
    }

    /**
     * 新增用户
     */
    @GenParamValue
    @SuccessHandle
    @PreAuthorize("hasAuthority('system:user:add')")
    @PostMapping
    public Object add(@Validated @RequestBody SysUserVo user) {
        userService.checkUserNameUnique(user);
        userService.checkPhoneEmailUnique(user);
        return userService.insertUser(user);
    }

    /**
     * 修改用户
     */
    @SuccessHandle
    @PreAuthorize("hasAuthority('system:user:edit')")
    @PutMapping
    public Object edit(@Validated @RequestBody SysUserVo user) {
        userService.checkUserAllowed(user);
        userService.checkPhoneEmailUnique(user);
        return userService.updateUser(user);
    }

    /**
     * 删除用户
     */
    @SuccessHandle
    @PreAuthorize("hasAuthority('system:user:remove')")
    @DeleteMapping("/{userIds}")
    public Object remove(@PathVariable Long[] userIds) {
        return userService.deleteUserByIds(userIds);
    }

    /**
     * 重置密码
     */
    @SuccessHandle
    @PreAuthorize("hasAuthority('system:user:resetPwd')")
    @PutMapping("/resetPwd")
    public Object resetPassword(@RequestBody SysUser user) {
        Long userId = user.getUserId();
        userService.checkUserAllowed(new SysUserVo(userId));

        String password = SecurityUtils.encryptPassword(user.getPassword());
        String username = SecurityUtils.getUsername();
        return userService.lambdaUpdate().set(SysUser::getPassword, password).set(SysUser::getUpdateBy, username).eq(SysUser::getUserId, userId).update();
    }

    /**
     * 状态修改
     */
    @SuccessHandle
    @PreAuthorize("hasAuthority('system:user:edit')")
    @PutMapping("/changeStatus")
    public Object changeStatus(@RequestBody SysUser user) {
        Long userId = user.getUserId();
        userService.checkUserAllowed(new SysUserVo(userId));

        String status = user.getStatus();
        String username = SecurityUtils.getUsername();
        return userService.lambdaUpdate().set(SysUser::getStatus, status).set(SysUser::getUpdateBy, username).eq(SysUser::getUserId, userId).update();
    }
}