package com.vanvov.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.system.domain.SysMenu;
import com.vanvov.system.domain.SysRoleMenu;
import com.vanvov.system.domain.SysUser;
import com.vanvov.system.domain.SysUserRole;
import com.vanvov.system.mapper.SysMenuMapper;
import com.vanvov.system.mapper.SysRoleMenuMapper;
import com.vanvov.system.mapper.SysUserRoleMapper;
import com.vanvov.system.service.ISysMenuService;
import com.vanvov.system.vo.RouterVo;
import com.vanvov.system.vo.SysMenuVo;
import com.vanvov.system.vo.TreeSelect;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 菜单 业务层处理
 *
 * @author vanv
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements ISysMenuService {
    private final SysRoleMenuMapper roleMenuMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final TokenService tokenService;

    /**
     * 根据用户角色过滤菜单
     */
    private Long[] filterMenuByRoleId(Long roleId) {
        LambdaQueryWrapper<SysRoleMenu> wrapper = new LambdaQueryWrapper<>();
        if (roleId == null) {
            LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
            SysUser user = loginUser.getUser();
            if (user.isAdmin()) return new Long[0];

            LambdaQueryWrapper<SysUserRole> tWrapper = new LambdaQueryWrapper<>();
            tWrapper.eq(SysUserRole::getUserId, user.getUserId());
            List<Long> roles = userRoleMapper.selectList(tWrapper).stream().map(SysUserRole::getRoleId).distinct().collect(Collectors.toList());
            if (roles.size() == 0) return new Long[]{-1L};
            wrapper.eq(roles.size() == 1, SysRoleMenu::getRoleId, roles.get(0)).in(roles.size() > 1, SysRoleMenu::getRoleId, roles);
        } else {
            wrapper.eq(SysRoleMenu::getRoleId, roleId);
        }
        List<SysRoleMenu> roleMenus = roleMenuMapper.selectList(wrapper);

        if (roleMenus == null || roleMenus.size() == 0) return new Long[]{-1L};
        return roleMenus.stream().map(SysRoleMenu::getMenuId).distinct().toArray(Long[]::new);
    }

    @Override
    public IPage<SysMenuVo> mListPage(@NotNull SysMenuVo vo) {
        vo.setMenuIds(filterMenuByRoleId(null));
        IPage<SysMenuVo> page = new Page<>();
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<SysMenuVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    @Override
    public List<SysMenuVo> mList(@NotNull SysMenuVo vo) {
        vo.setMenuIds(filterMenuByRoleId(null));
        List<SysMenuVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    @Override
    public List<SysMenuVo> mList(Long roleId) {
        SysMenuVo vo = new SysMenuVo();
        vo.setMenuIds(filterMenuByRoleId(roleId));
        List<SysMenuVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    @Override
    public void checkUnique(SysMenuVo vo) {
        // 父节点不能是自身
        if (vo.getMenuId() != null && vo.getMenuId().equals(vo.getParentId())) {
            throw new CustomI18nException("menu.super.oneself");
        }
        // 外链
        if ("0".equals(vo.getIsFrame()) && StrUtils.isURL(vo.getPath())) {
            throw new CustomI18nException("menu.path.error");
        }
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<SysMenu>().select(SysMenu::getMenuId).ne(vo.getMenuId() != null, SysMenu::getMenuId, vo.getMenuId()).eq(SysMenu::getMenuName, vo.getMenuName()).eq(SysMenu::getParentId, vo.getParentId());

        if (baseMapper.selectCount(wrapper) > 0) {
            throw new CustomI18nException("menu.name.exist", vo.getMenuName());
        }
    }

    /**
     * 根据用户ID查询权限
     *
     * @param userId 用户ID
     * @return 权限列表
     */
    @Override
    public <T> T selectMenuPermsByUserId(Long userId, Function<Stream<SysMenu>, T> func) {
        if (userId == null) return func.apply(Stream.empty());

        List<SysUserRole> roles = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));
        if (roles.size() == 0) return func.apply(Stream.empty());

        Long[] roleIds = roles.stream().map(SysUserRole::getRoleId).distinct().toArray(Long[]::new);
        LambdaQueryWrapper<SysRoleMenu> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(roleIds.length == 1, SysRoleMenu::getRoleId, roleIds[0]).in(roleIds.length > 1, SysRoleMenu::getRoleId, Arrays.asList(roleIds));
        List<SysRoleMenu> roleMenus = roleMenuMapper.selectList(queryWrapper);
        if (roleMenus == null || roleMenus.size() == 0) return func.apply(Stream.empty());

        Long[] menuIds = roleMenus.stream().map(SysRoleMenu::getMenuId).distinct().toArray(Long[]::new);
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(menuIds.length == 1, SysMenu::getMenuId, menuIds[0]).in(menuIds.length > 1, SysMenu::getMenuId, Arrays.asList(menuIds));

        return func.apply(baseMapper.selectList(wrapper).stream().filter(Objects::nonNull));
    }

    /**
     * 过滤子节点
     */
    private List<SysMenuVo> getChildList(List<SysMenuVo> list, SysMenuVo node) {
        if (list == null || list.size() == 0) return new ArrayList<>();
        return list.stream().filter(t -> node.getMenuId().equals(t.getParentId())).collect(Collectors.toList());
    }

    /**
     * 递归菜单
     */
    private <T> T menuFunc(final List<SysMenuVo> list, SysMenuVo t, Function<SysMenuVo, T> func1, BiFunction<T, List<T>, T> func2) {
        // 得到子节点列表
        List<SysMenuVo> childList = getChildList(list, t);
        if (childList.size() == 0) {
            t.setChildren(childList);
            return func1.apply(t);
        }
        // 类型转换
        List<T> tList = childList.stream().map(node -> menuFunc(list, node, func1, func2)).collect(Collectors.toList());
        return func2.apply(func1.apply(t), tList);
    }

    @Override
    public List<RouterVo> buildMenuRouter(List<SysMenuVo> menus) {
        return menus.stream().filter(t -> t.getParentId() == null || t.getParentId() == 0)
                .map(t -> menuFunc(menus, t, RouterVo::new, (v1, v2) -> {
                    RouterVo router = new RouterVo();
                    router.setChildren(v2);
                    return router;
                })).collect(Collectors.toList());
    }

    /**
     * 构建前端所需要下拉树结构
     *
     * @param menus 菜单列表
     * @return 下拉树结构列表
     */
    @Override
    public List<TreeSelect> buildMenuTreeSelect(List<SysMenuVo> menus) {
        // 从根节点开始递归
        return menus.stream().filter(t -> t.getParentId() == null || t.getParentId() == 0)
                .map(t -> menuFunc(menus, t, TreeSelect::new, TreeSelect::setChildren))
                .collect(Collectors.toList());
    }
}