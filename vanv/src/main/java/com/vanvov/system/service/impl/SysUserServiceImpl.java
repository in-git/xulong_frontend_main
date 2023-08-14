package com.vanvov.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.system.domain.SysUser;
import com.vanvov.system.domain.SysUserRole;
import com.vanvov.system.mapper.SysUserMapper;
import com.vanvov.system.mapper.SysUserRoleMapper;
import com.vanvov.system.service.ISysUserService;
import com.vanvov.system.vo.SysUserVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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

    @Override
    public void checkUserNameUnique(SysUserVo vo) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(vo.getUserId() != null, SysUser::getUserId, vo.getUserId()).eq(SysUser::getUserName, vo.getUserName());
        if (baseMapper.selectCount(wrapper) > 0) {
            throw new CustomI18nException("user.account.repeat", vo.getUserName());
        }
    }

    @Override
    public void checkPhoneEmailUnique(SysUserVo user) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(user.getUserId() != null, SysUser::getUserId, user.getUserId()).eq(SysUser::getTelephone, user.getTelephone());
        if (baseMapper.selectCount(wrapper) > 0) {
            throw new CustomI18nException("user.phone.repeat", user.getTelephone());
        }
        wrapper.clear();
        wrapper.ne(user.getUserId() != null, SysUser::getUserId, user.getUserId()).eq(SysUser::getEmail, user.getEmail());
        if (baseMapper.selectCount(wrapper) > 0) {
            throw new CustomI18nException("user.email.repeat", user.getEmail());
        }
    }

    @Override
    public void checkUserAllowed(SysUserVo vo) {
        if (vo.isAdmin()) {
            throw new CustomI18nException("sys.admin.allow");
        }
    }

    /**
     * 新增用户角色信息
     *
     * @param vo    用户对象
     * @param clear 清空原角色
     */
    private void resetUserRole(SysUserVo vo, boolean clear) {
        if (null == vo.getRoleIds()) return;
        // 新增用户与角色管理
        final Long userId = vo.getUserId();
        if (clear) {
            userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));
        }
        List<SysUserRole> list = Arrays.stream(vo.getRoleIds()).map(t -> {
            SysUserRole role = new SysUserRole();
            role.setUserId(userId);
            role.setRoleId(t);
            return role;
        }).collect(Collectors.toList());

        for (SysUserRole sysUserRole : list) {
            userRoleMapper.insert(sysUserRole);
        }
    }

    @GenParamValue
    @Transactional
    @Override
    public SysUserVo insertUser(SysUserVo vo) {
        if (!addVo(vo, SysUser.class)) throw new CustomI18nException();
        // 新增用户与角色管理
        resetUserRole(vo, false);
        return vo;
    }

    @Transactional
    @Override
    public SysUserVo updateUser(SysUserVo vo) {
        // 不修改密码
        vo.setPassword(null);
        if (!editVo(vo, SysUser.class)) throw new CustomI18nException();
        // 新增用户与角色管理
        resetUserRole(vo, true);
        return vo;
    }

    @Override
    @Transactional
    public int deleteUserByIds(Long[] userIds) {
        for (Long userId : userIds) {
            checkUserAllowed(new SysUserVo(userId));
        }
        List<Long> ids = Arrays.asList(userIds);
        // 删除用户与角色关联
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().in(SysUserRole::getUserId, ids));
        return baseMapper.deleteBatchIds(ids);
    }
}