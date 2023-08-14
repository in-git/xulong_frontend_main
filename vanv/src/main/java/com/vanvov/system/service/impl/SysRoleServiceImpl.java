package com.vanvov.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.SecurityUtils;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.system.domain.SysRole;
import com.vanvov.system.domain.SysRoleMenu;
import com.vanvov.system.domain.SysUserRole;
import com.vanvov.system.mapper.SysRoleMapper;
import com.vanvov.system.mapper.SysRoleMenuMapper;
import com.vanvov.system.mapper.SysUserRoleMapper;
import com.vanvov.system.service.ISysRoleService;
import com.vanvov.system.vo.SysRoleVo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * 角色 业务层处理
 *
 * @author vanv
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements ISysRoleService {
    private final SysRoleMenuMapper roleMenuMapper;
    private final SysUserRoleMapper userRoleMapper;

    @GenParamValue
    @Override
    public IPage<SysRoleVo> mListPage(@NotNull SysRoleVo vo) {
        IPage<SysRoleVo> page = new Page<>();
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<SysRoleVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    @GenParamValue
    @Override
    public List<SysRoleVo> mList(@NotNull SysRoleVo vo) {
        List<SysRoleVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    @Override
    public <T> T selectRolesByUserId(Long userId, Function<Stream<SysRole>, T> func) {
        if (userId == null) return func.apply(Stream.empty());

        List<SysUserRole> roles = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));
        if (roles.size() == 0) return func.apply(Stream.empty());

        Long[] roleIds = roles.stream().map(SysUserRole::getRoleId).distinct().toArray(Long[]::new);
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(roleIds.length == 1, SysRole::getRoleId, roleIds[0]).in(roleIds.length > 1, SysRole::getRoleId, Arrays.asList(roleIds));
        return func.apply(baseMapper.selectList(wrapper).stream().filter(Objects::nonNull));
    }

    /**
     * 校验角色名称与权限字符
     *
     * @param role 角色
     * @param edit 编辑操作
     */
    private void checkUnique(SysRoleVo role, boolean edit) {
        if (edit && role.isAdmin()) {
            throw new CustomI18nException("sys.admin.allow");
        }
        long deptId = role.getDeptId() == null ? 0 : role.getDeptId();
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<SysRole>().select(SysRole::getRoleName).ne(edit, SysRole::getRoleId, role.getRoleId()).eq(SysRole::getDeptId, deptId).eq(SysRole::getRoleName, role.getRoleName());
        if (baseMapper.selectCount(wrapper) > 0) {
            throw new CustomI18nException("role.name.repeat", role.getRoleName());
        }
        wrapper = new LambdaQueryWrapper<SysRole>().select(SysRole::getRoleKey).ne(edit, SysRole::getRoleId, role.getRoleId()).eq(SysRole::getDeptId, deptId).eq(SysRole::getRoleKey, role.getRoleKey());
        if (baseMapper.selectCount(wrapper) > 0) {
            throw new CustomI18nException("role.perms.repeat", role.getRoleKey());
        }
    }

    /**
     * 重置菜单
     *
     * @param role  角色
     * @param clear 是否先清空
     */
    private int resetRoleMenu(SysRoleVo role, boolean clear) {
        final long roleId = role.getRoleId();
        if (clear) {
            LambdaQueryWrapper<SysRoleMenu> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysRoleMenu::getRoleId, roleId);
            roleMenuMapper.delete(wrapper);
        }
        Stream<Long> stream = Arrays.stream(Optional.ofNullable(role.getMenuIds()).orElse(new Long[0]));
        SysRoleMenu[] menus = stream.filter(Objects::nonNull).map(t -> {
            SysRoleMenu menu = new SysRoleMenu();
            menu.setMenuId(t);
            menu.setRoleId(roleId);
            return menu;
        }).toArray(SysRoleMenu[]::new);
        int rows = 0;
        for (SysRoleMenu menu : menus) {
            rows += roleMenuMapper.insert(menu);
        }
        return rows;
    }

    /**
     * 新增保存角色信息
     *
     * @param role 角色信息
     */
    @Transactional
    @GenParamValue
    @Override
    public void insertRole(@NotNull SysRoleVo role) {
        checkUnique(role, false);
        role.setCreateBy(SecurityUtils.getUsername());
        if (!addVo(role, SysRole.class)) throw new CustomI18nException();

        System.out.println(resetRoleMenu(role, false));
    }

    /**
     * 修改保存角色信息
     *
     * @param role 角色信息
     */
    @Transactional
    @GenParamValue
    @Override
    public void updateRole(@NotNull SysRoleVo role) {
        checkUnique(role, true);
        role.setUpdateBy(SecurityUtils.getUsername());
        role.setUpdateTime(new Date());
        if (!editVo(role, SysRole.class)) {
            throw new CustomI18nException();
        }
        System.out.println(resetRoleMenu(role, true));
    }


    /**
     * 批量删除角色信息
     *
     * @param roleIds 需要删除的角色ID
     * @return 结果
     */
    @Transactional
    @Override
    public int deleteRoleByIds(Long[] roleIds) {
        if (roleIds.length == 0) return 0;

        if (Arrays.stream(roleIds).anyMatch(SysRoleVo::isAdmin)) {
            throw new CustomI18nException("sys.admin.allow");
        }
        for (Long roleId : roleIds) {
            LambdaQueryWrapper<SysUserRole> wrapper = new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getRoleId, roleId);
            if (userRoleMapper.selectCount(wrapper) > 0) {
                throw new CustomI18nException("role.in.use", Optional.ofNullable(getById(roleId)).map(SysRole::getRoleName).orElse("" + roleId));
            }
        }
        // 删除菜单关联
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().in(SysRoleMenu::getRoleId, Arrays.asList(roleIds)));
        // 删除角色
        return baseMapper.deleteBatchIds(Arrays.asList(roleIds));
    }
}