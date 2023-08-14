package com.vanvov.system.service;

import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.system.domain.SysMenu;
import com.vanvov.system.vo.RouterVo;
import com.vanvov.system.vo.SysMenuVo;
import com.vanvov.system.vo.TreeSelect;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * 菜单 业务层
 *
 * @author vanv
 */
public interface ISysMenuService extends ICommonService<SysMenu, SysMenuVo> {
    /**
     * 指定角色搜索财产
     *
     * @param roleId 角色ID
     */
    List<SysMenuVo> mList(Long roleId);

    /**
     * 校验菜单
     *
     * @param vo 菜单
     */
    void checkUnique(SysMenuVo vo);

    /**
     * 查询用户菜单
     *
     * @param userId 用户ID
     */
    <T> T selectMenuPermsByUserId(Long userId, Function<Stream<SysMenu>, T> func);

    /**
     * 路由
     *
     * @param menus 菜单列表
     */
    List<RouterVo> buildMenuRouter(List<SysMenuVo> menus);

    /**
     * 下拉菜单
     *
     * @param menus 菜单列表
     */
    List<TreeSelect> buildMenuTreeSelect(List<SysMenuVo> menus);

}
