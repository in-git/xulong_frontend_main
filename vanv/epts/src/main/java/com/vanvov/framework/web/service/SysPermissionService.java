package com.vanvov.framework.web.service;

import com.vanvov.system.domain.SysMenu;
import com.vanvov.system.domain.SysUser;
import com.vanvov.system.service.ISysMenuService;
import com.vanvov.system.service.ISysRoleService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 用户权限处理
 *
 * @author vanv
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class SysPermissionService {
    private final ISysRoleService sysRoleService;
    private final ISysMenuService sysMenuService;

    /**
     * 获取角色数据权限
     *
     * @param user 用户信息
     * @return 角色权限信息
     */
    public Set<String> getRolePermission(SysUser user) {
        // 超级管理员
        if (user.isAdmin()) {
            Set<String> roles = new HashSet<>(1);
            roles.add("admin");
            return roles;
        }
        // 其他角色
        return sysRoleService.selectRolesByUserId(user.getUserId(), stream -> stream.filter(t -> StringUtils.isNotBlank(t.getRoleKey()))
                .map(t -> Arrays.stream(t.getRoleKey().strip().split(",")))
                .reduce(Stream::concat).map(t -> t.collect(Collectors.toSet()))
                .orElse(new HashSet<>()));
    }

    /**
     * 获取菜单数据权限
     *
     * @param user 用户信息
     * @return 菜单权限信息
     */
    public Set<String> getMenuPermission(SysUser user) {
        // 超级管理员
        if (user.isAdmin()) {
            return sysMenuService.list().stream().map(SysMenu::getPerms).filter(Objects::nonNull).filter(StringUtils::isNotBlank).map(String::strip).collect(Collectors.toSet());
        }
        // 其他权限
        return sysMenuService.selectMenuPermsByUserId(user.getUserId(), stream -> stream.filter(t -> StringUtils.isNotBlank(t.getPerms()))
                .map(t -> t.getPerms().strip())
                .collect(Collectors.toSet()));
    }
}