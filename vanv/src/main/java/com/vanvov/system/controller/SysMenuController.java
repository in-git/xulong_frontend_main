package com.vanvov.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.SecurityUtils;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.system.domain.SysMenu;
import com.vanvov.system.domain.SysRoleMenu;
import com.vanvov.system.mapper.SysRoleMenuMapper;
import com.vanvov.system.service.ISysMenuService;
import com.vanvov.system.vo.SysMenuVo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 菜单信息
 *
 * @author vanv
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/system/menu")
public class SysMenuController {
    private final ISysMenuService sysMenuService;
    private final SysRoleMenuMapper roleMenuMapper;

    /**
     * 获取菜单列表
     */
    @GenParamValue
    @SuccessHandle
    @PreAuthorize("hasPermission(#baseReq,'system:menu:list,system:menu:list,system:menu:list,system:menu:query')")
    @GetMapping("/list")
    public Object list(@NotNull SysMenuVo vo) {
        return sysMenuService.mList(vo);
    }

    /**
     * 根据菜单编号获取详细信息
     */
    @SuccessHandle
    @PreAuthorize("hasAuthority('system:menu:query')")
    @GetMapping(value = "/{menuId}")
    public Object getInfo(@PathVariable Long menuId) {
        return sysMenuService.getById(menuId);
    }

    /**
     * 加载对应角色菜单列表树
     */
    @SuccessHandle
    @GetMapping(value = "/roleMenuTreeselect/{roleId}")
    public Object roleMenuTreeSelect(@PathVariable("roleId") Long roleId) {
        List<SysMenuVo> menus = sysMenuService.mList(roleId);
        Map<String, Object> ajax = new HashMap<>();

        ajax.put("checkedKeys", menus.stream().map(SysMenuVo::getMenuId).collect(Collectors.toSet()));
        ajax.put("menus", sysMenuService.buildMenuTreeSelect(menus));
        return ajax;
    }

    /**
     * 新增菜单
     */
    @SuccessHandle
    @PreAuthorize("hasAuthority('system:menu:add')")
    @PostMapping
    public Object add(@Validated @RequestBody SysMenuVo vo) {
        sysMenuService.checkUnique(vo);
        vo.setCreateBy(SecurityUtils.getUsername());
        return sysMenuService.addVo(vo, SysMenu.class);
    }

    /**
     * 修改菜单
     */
    @SuccessHandle
    @PreAuthorize("hasAuthority('system:menu:edit')")
    @PutMapping
    public Object edit(@Validated @RequestBody SysMenuVo vo) {
        sysMenuService.checkUnique(vo);
        vo.setUpdateBy(SecurityUtils.getUsername());
        return sysMenuService.editVo(vo, SysMenu.class);
    }

    /**
     * 删除菜单
     */
    @SuccessHandle
    @PreAuthorize("hasAuthority('system:menu:remove')")
    @DeleteMapping("/{menuId}")
    public Object remove(@PathVariable("menuId") Long menuId) {
        if (sysMenuService.count(new LambdaQueryWrapper<SysMenu>().eq(SysMenu::getParentId, menuId)) > 0) {
            throw new CustomI18nException("menu.child.exist");
        }
        if (roleMenuMapper.selectCount(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getMenuId, menuId)) > 0) {
            throw new CustomI18nException("menu.in.use");
        }
        return sysMenuService.removeById(menuId);
    }
}