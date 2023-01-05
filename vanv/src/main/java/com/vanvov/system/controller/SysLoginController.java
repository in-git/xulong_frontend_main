package com.vanvov.system.controller;

import com.vanvov.common.constant.Constants;
import com.vanvov.common.core.domain.entity.SysMenu;
import com.vanvov.common.core.domain.entity.SysUser;
import com.vanvov.common.core.domain.model.LoginBody;
import com.vanvov.common.core.domain.model.LoginUser;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.framework.web.service.SysLoginService;
import com.vanvov.framework.web.service.SysPermissionService;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.v2.common.annotation.SuccessHandle;
import com.vanvov.system.service.ISysMenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 登录验证
 *
 * @author vanv
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
public class SysLoginController {
    private final SysLoginService loginService;

    private final ISysMenuService menuService;

    private final SysPermissionService permissionService;

    private final TokenService tokenService;

    /**
     * 登录方法
     *
     * @param loginBody 登录信息
     * @return 结果
     */
    @SuccessHandle
    @PostMapping("/login")
    public Object login(@RequestBody LoginBody loginBody) {
        Map<String, Object> ajax = new HashMap<>();
        // 生成令牌
        String token = loginService.login(loginBody.getUsername(), loginBody.getPassword(), loginBody.getCode(), loginBody.getUuid());
        ajax.put(Constants.TOKEN, token);
        return ajax;
    }

    /**
     * 获取用户信息
     *
     * @return 用户信息
     */
    @SuccessHandle
    @GetMapping("getInfo")
    public Object getInfo() {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        SysUser user = loginUser.getUser();
        // 角色集合
        Set<String> roles = permissionService.getRolePermission(user);
        // 权限集合
        Set<String> permissions = permissionService.getMenuPermission(user);
        Map<String, Object> ajax = new HashMap<>();
        ajax.put("user", user);
        ajax.put("roles", roles);
        ajax.put("permissions", permissions);
        return ajax;
    }

    /**
     * 获取路由信息
     *
     * @return 路由信息
     */
    @SuccessHandle
    @GetMapping("getRouters")
    public Object getRouters() {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        // 用户信息
        SysUser user = loginUser.getUser();
        List<SysMenu> menus = menuService.selectMenuTreeByUserId(user.getUserId());
        return menuService.buildMenus(menus);
    }
}
