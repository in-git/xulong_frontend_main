package com.vanvov.system.controller;

import cn.hutool.core.util.StrUtil;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.constant.UserConstants;
import com.vanvov.common.core.domain.entity.SysMenu;
import com.vanvov.common.core.domain.model.LoginUser;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.SecurityUtils;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.system.service.ISysMenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 菜单信息
 *
 * @author vanv
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/system/menu")
public class SysMenuController {
    private final ISysMenuService menuService;
    private final TokenService tokenService;

    /**
     * 获取菜单列表
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:menu:list')")
    @GetMapping("/list")
    public Object list(SysMenu menu) {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        Long userId = loginUser.getUser().getUserId();
        return menuService.selectMenuList(menu, userId);
    }

    /**
     * 根据菜单编号获取详细信息
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:menu:query')")
    @GetMapping(value = "/{menuId}")
    public Object getInfo(@PathVariable Long menuId) {
        return menuService.selectMenuById(menuId);
    }

    /**
     * 加载对应角色菜单列表树
     */
    @SuccessHandle
    @GetMapping(value = "/roleMenuTreeselect/{roleId}")
    public Object roleMenuTreeselect(@PathVariable("roleId") Long roleId) {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        List<SysMenu> menus = menuService.selectMenuList(loginUser.getUser().getUserId());
        Map<String, Object> ajax = new HashMap<>();
        ajax.put("checkedKeys", menuService.selectMenuListByRoleId(roleId));
        ajax.put("menus", menuService.buildMenuTreeSelect(menus));
        return ajax;
    }

    /**
     * 新增菜单
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:menu:add')")
    @PostMapping
    public Object add(@Validated @RequestBody SysMenu menu) {
        if (UserConstants.NOT_UNIQUE.equals(menuService.checkMenuNameUnique(menu))) {
            throw new CustomI18nException("menu.name.exist", menu.getMenuName());
        }
        if (UserConstants.YES_FRAME.equals(menu.getIsFrame()) && !StrUtil.startWithAny(menu.getPath(), Constants.HTTP, Constants.HTTPS)) {
            throw new CustomI18nException("menu.path.error");
        }
        menu.setCreateBy(SecurityUtils.getUsername());
        return menuService.insertMenu(menu);
    }

    /**
     * 修改菜单
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:menu:edit')")
    @PutMapping
    public Object edit(@Validated @RequestBody SysMenu menu) {
        if (UserConstants.NOT_UNIQUE.equals(menuService.checkMenuNameUnique(menu))) {
            throw new CustomI18nException("menu.name.exist", menu.getMenuName());
        }
        if (UserConstants.YES_FRAME.equals(menu.getIsFrame()) && !StrUtil.startWithAny(menu.getPath(), Constants.HTTP, Constants.HTTPS)) {
            throw new CustomI18nException("menu.path.error");
        }
        if (menu.getMenuId().equals(menu.getParentId())) {
            throw new CustomI18nException("menu.super.oneself");
        }
        menu.setUpdateBy(SecurityUtils.getUsername());
        return menuService.updateMenu(menu);
    }

    /**
     * 删除菜单
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:menu:remove')")
    @DeleteMapping("/{menuId}")
    public Object remove(@PathVariable("menuId") Long menuId) {
        if (menuService.hasChildByMenuId(menuId)) {
            throw new CustomI18nException("menu.child.exist");
        }
        if (menuService.checkMenuExistRole(menuId)) {
            throw new CustomI18nException("menu.in.use");
        }
        return menuService.deleteMenuById(menuId);
    }
}