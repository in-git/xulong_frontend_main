package com.vanvov.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.SecurityUtils;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.system.domain.SysRole;
import com.vanvov.system.domain.SysUser;
import com.vanvov.system.domain.SysUserRole;
import com.vanvov.system.mapper.SysUserMapper;
import com.vanvov.system.mapper.SysUserRoleMapper;
import com.vanvov.system.service.ISysRoleService;
import com.vanvov.system.service.ISysUserService;
import com.vanvov.system.vo.SysUserVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户 业务层处理
 *
 * @author vanv
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements ISysUserService {
    private final ISysRoleService roleService;
    private final SysUserRoleMapper userRoleMapper;

    @Override
    public IPage<SysUserVo> mListPage(SysUserVo vo) {
        IPage<SysUserVo> page = new Page<>();
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<SysUserVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    @Override
    public List<SysUserVo> mList(SysUserVo vo) {
        List<SysUserVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    /**
     * 查询唯一
     *
     * @param userid 用户ID
     * @param column 查询列
     * @param value  参数
     * @param i18n   提示文本
     */
    private void checkUnique(Long userid, SFunction<SysUser, ?> column, String value, String i18n) {
        if (value == null || value.isEmpty()) return;
        if (lambdaQuery().eq(column, value).ne(userid != null, SysUser::getUserId, userid).count() > 0) {
            throw new CustomI18nException(i18n, value);
        }
    }

    @Override
    public void checkUserNameUnique(SysUserVo vo) {
        checkUnique(vo.getUserId(), SysUser::getUserName, vo.getUserName(), "user.account.repeat");
    }

    @Override
    public void checkPhoneEmailUnique(SysUserVo vo) {
        checkUnique(vo.getUserId(), SysUser::getTelephone, vo.getTelephone(), "user.phone.repeat");
        checkUnique(vo.getUserId(), SysUser::getEmail, vo.getEmail(), "user.email.repeat");
    }

    @Override
    public void checkUserAllowed(SysUserVo vo) {
        if (vo.isAdmin()) {
            throw new CustomI18nException("sys.admin.allow");
        }
    }

    /**
     * 更新角色
     *
     * @param userId 用户ID
     * @param roles  用户角色
     */
    private void resetUserRole(Long userId, Long[] roles) {
        // 角色已被清空
        if (null == roles) return;
        SysUser sysUser = SecurityUtils.getLoginUser().getUser();
        // 非超级管理员(1L:超级管理员),读取当前用户权限最高的角色
        if (!sysUser.isAdmin()) {
            // 2L:管理员 100L:总部 101:L分店
            final Long mRole = roleService.selectRolesByUserId(sysUser.getUserId(), t -> t.map(SysRole::getRoleId).filter(t1 -> t1 <= 101).min((v1, v2) -> (int) (v1 - v2)).orElse(101L));
            // 只能操作比自身级别低的角色
            roles = Arrays.stream(roles).filter(t -> t > mRole).toArray(Long[]::new);
        }
        // 写入角色
        for (Long role : roles) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(userId);
            userRole.setRoleId(role);
            userRoleMapper.insert(userRole);
        }
    }

    @GenParamValue
    @Transactional
    @Override
    public SysUserVo insertUser(SysUserVo vo) {
        vo.setCreateBy(SecurityUtils.getUsername());
        vo.setPassword(SecurityUtils.encryptPassword(vo.getPassword()));
        if (!addVo(vo, SysUser.class)) throw new CustomI18nException();
        // 设置角色
        resetUserRole(vo.getUserId(), vo.getRoleIds());
        return vo;
    }

    @Transactional
    @Override
    public SysUserVo updateUser(SysUserVo vo) {
        if (StringUtils.isBlank(vo.getPassword())) {
            vo.setPassword(null);
        } else {
            // 对比密码
            String password = lambdaQuery().select(SysUser::getPassword).eq(SysUser::getUserId, vo.getUserId()).one().getPassword();
            String nPassword = SecurityUtils.encryptPassword(vo.getPassword());
            vo.setPassword(null);
            vo.setPassword(password.equals(nPassword) ? null : nPassword);
        }
        vo.setUpdateBy(SecurityUtils.getUsername());
        if (!editVo(vo, SysUser.class)) throw new CustomI18nException();
        Long userId = vo.getUserId();
        // 已有角色
        List<SysUserRole> roleList = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId).select(SysUserRole::getRoleId));
        Set<Long> roles = roleList.stream().map(SysUserRole::getRoleId).collect(Collectors.toSet());

        Set<Long> list = Arrays.stream(Optional.ofNullable(vo.getRoleIds()).orElse(new Long[0])).filter(Objects::nonNull).collect(Collectors.toSet());
        // 删除
        Set<Long> delete = roles.stream().filter(t -> !list.contains(t)).collect(Collectors.toSet());
        if (!delete.isEmpty()) {
            userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId).in(SysUserRole::getRoleId, delete));
        }
        // 新增
        Long[] insert = list.stream().filter(t -> !roles.contains(t)).distinct().toArray(Long[]::new);

        resetUserRole(userId, insert.length == 0 ? null : insert);
        return vo;
    }

    @Override
    @Transactional
    public int deleteUserByIds(Long[] userIds) {
        if (null == userIds) return 0;
        // 不允许删除超级管理员与自身
        final Long id = SecurityUtils.getLoginUser().getUser().getUserId();
        Set<Long> sets = Arrays.stream(userIds).filter(t -> !t.equals(id)).filter(t -> !new SysUserVo(t).isAdmin()).collect(Collectors.toSet());
        if (sets.isEmpty()) return 0;
        // 删除用户与角色关联
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().in(SysUserRole::getUserId, sets));
        return baseMapper.deleteBatchIds(sets);
    }
}