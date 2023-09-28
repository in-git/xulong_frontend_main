package com.vanvov.system.controller;

import com.vanvov.common.core.domain.LoginBody;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.framework.config.properties.TokenProperties;
import com.vanvov.framework.web.service.SysLoginService;
import com.vanvov.framework.web.service.SysPermissionService;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.system.domain.SysUser;
import com.vanvov.system.service.ISysMenuService;
import com.vanvov.system.service.ISysUserService;
import com.vanvov.system.vo.SysMenuVo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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
    private final ISysUserService sysUserService;
    private final ISysMenuService sysMenuService;
    private final SysPermissionService permissionService;
    private final TokenProperties tokenProperties;
    private final TokenService tokenService;

    /**
     * 登录方法
     *
     * @param loginBody 登录信息
     * @param info      查询用户信息
     * @return 结果
     */
    @SuccessHandle
    @PostMapping("/login")
    public Object login(@RequestBody LoginBody loginBody, @RequestParam(name = "info", required = false) String info) {
        Map<String, Object> ajax = new HashMap<>();
        ajax.put("type", tokenProperties.getPrefix());
        ajax.put("expire", tokenProperties.getExpireTime());
        String token;
        if ("0".equals(info)) {
            // 动态权限
            Set<String> strings = Set.of("goods:goods:query", "goods:goods:add", "goods:goods:edit", "goods:field:query", "goods:field:add", "goods:field:edit");
            token = loginService.login(loginBody.getUsername(), loginBody.getPassword(), loginBody.getCode(), loginBody.getUuid(), strings);
            Long deptId = sysUserService.lambdaQuery().select(SysUser::getDeptId).eq(SysUser::getUserName, loginBody.getUsername()).oneOpt().map(SysUser::getDeptId).orElse(-1L);
            ajax.put("deptId", deptId);
        } else {
            token = loginService.login(loginBody.getUsername(), loginBody.getPassword(), loginBody.getCode(), loginBody.getUuid());
        }
        ajax.put("token", token);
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
        SysUser sysUser = tokenService.getLoginUser(ServletUtils.getRequest()).getUser();
        sysUser.setPassword(null);
        // 角色集合
        Set<String> roles = permissionService.getRolePermission(sysUser);
        // 权限集合
        Set<String> permissions = permissionService.getMenuPermission(sysUser);
        Map<String, Object> ajax = new HashMap<>();
        ajax.put("user", sysUser);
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
        SysMenuVo vo = new SysMenuVo();
        vo.setStatus("0");
        vo.setMenuTypes(new String[]{"M", "C"});
        List<SysMenuVo> menuList = sysMenuService.mList(vo);
        return sysMenuService.buildMenuRouter(menuList);
    }
}