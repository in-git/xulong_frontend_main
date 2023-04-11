package com.vanvov.modules.store.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.core.domain.entity.SysRole;
import com.vanvov.common.core.domain.entity.SysUser;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.SecurityUtils;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.mapper.EptStoreMapper;
import com.vanvov.modules.store.service.IEptStoreService;
import com.vanvov.modules.store.vo.EptStoreVo;
import com.vanvov.system.domain.SysUserRole;
import com.vanvov.system.mapper.SysUserRoleMapper;
import com.vanvov.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 门店业务层处理
 * @date 2022-12-27
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class EptStoreServiceImpl extends ServiceImpl<EptStoreMapper, EptStore> implements IEptStoreService {

    private final ISysUserService userService;

    private final SysUserRoleMapper userRoleMapper;

    private final TokenService tokenService;

    /**
     * 门店 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue(pk = true)
    @Override
    public IPage<EptStoreVo> mListPage(EptStoreVo vo) {
        IPage<EptStoreVo> page = new Page<>();
        if (vo == null) {
            vo = new EptStoreVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptStoreVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @GenParamValue(pk = true)
    @Override
    public List<EptStoreVo> mList(EptStoreVo vo) {
        if (vo == null) new EptStoreVo();
        List<EptStoreVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public EptStoreVo createStoreAccount(EptStoreVo vo, boolean auto) {
        if (StringUtils.isAnyBlank(vo.getStoreName(), vo.getUsername(), vo.getPassword())) {
            throw new CustomI18nException("other.store.param.invalid");
        }
        // 判断账号是否存在
        if (userService.count(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUserName, vo.getUsername())) > 0) {
            throw new CustomI18nException("user.account.exists", vo.getUsername());
        }
        // 设置账号的角色
        SysUserRole userRole = new SysUserRole();
        // 获取总店
        SysUser sysUser = tokenService.getLoginUser(ServletUtils.getRequest()).getUser();
        Set<String> set = sysUser.getRoles().stream().map(SysRole::getRoleKey).collect(Collectors.toSet());
        // 主控账号角色,设置新增的账号为总店账号
        if (auto || set.stream().anyMatch(t -> "admin".equals(t) || "common".equals(t) || "manager".equals(t))) {
            vo.setParentId(0L);
            userRole.setRoleId(100L);
        } else if (set.stream().anyMatch("major"::equals)) {
            EptStore store = getBaseMapper().selectOne(new LambdaQueryWrapper<EptStore>().eq(EptStore::getId, sysUser.getDeptId()));
            if (store == null) {
                throw new CustomI18nException("notfound.data.with", vo.getUsername());
            }
            // 设置关联总店
            vo.setParentId(store.getId());
            userRole.setRoleId(101L);
        } else {
            throw new CustomI18nException("user.access.denied");
        }
        // 创建新门店
        if (!addVo(vo, EptStore.class)) {
            throw new CustomException("store data write error");
        }
        // 创建新账号
        SysUser user = new SysUser();
        user.setSex("0");
        // 设置账号为启用状态
        user.setStatus("0");
        // 设置门店关联
        user.setDeptId(vo.getId());
        user.setUserName(vo.getUsername());
        user.setNickName(StringUtils.isBlank(vo.getStoreManager()) ? vo.getStoreName() : vo.getStoreManager());
        user.setPassword(SecurityUtils.encryptPassword(vo.getPassword()));
        if (!userService.save(user)) {
            throw new CustomException("create store account failed");
        }
        // 设置为分店账号
        userRole.setUserId(user.getUserId());
        if (userRoleMapper.insert(userRole) == 0) {
            throw new CustomException("can't set role for account");
        }
        vo.setUserId(user.getUserId());
        vo.setId(user.getDeptId());
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean updateStoreAccount(EptStoreVo vo) {
        // 更新账号或密码
        if (StringUtils.isNotBlank(vo.getUsername()) || StringUtils.isNotBlank(vo.getPassword())) {
            String encrypt = "";
            if (StringUtils.isNotBlank(vo.getPassword())) {
                encrypt = SecurityUtils.encryptPassword(vo.getPassword());
            }
            LambdaUpdateChainWrapper<SysUser> update = userService.lambdaUpdate().set(StringUtils.isNotBlank(vo.getUsername()), SysUser::getUserName, vo.getUsername()).set(StringUtils.isNotBlank(encrypt), SysUser::getPassword, encrypt).eq(SysUser::getUserId, vo.getUserId());

            if (!update.update()) {
                throw new CustomException("can't update password!");
            }
        }
        if (!editVo(vo, EptStore.class)) {
            throw new CustomException("store update failed!");
        }
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean destroyStoreAccount(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return true;

        SysUser sysUser = tokenService.getLoginUser(ServletUtils.getRequest()).getUser();
        // 不包括自己
        ids = ids.stream().filter(t -> !Objects.equals(sysUser.getDeptId(), t)).collect(Collectors.toList());
        if (ids.isEmpty()) return true;

        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>().in(SysUser::getDeptId, ids).select(SysUser::getUserId);
        List<SysUser> users = userService.list(wrapper);

        // 删除关联的账号
        if (users.size() > 0) {
            List<Long> longs = users.stream().map(SysUser::getUserId).distinct().collect(Collectors.toList());
            // 删除相关角色关联
            userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().in(SysUserRole::getUserId, longs));
            // 删除账号
            userService.removeByIds(longs);
        }
        // 删除门店数据
        if (!removeByIds(ids)) {
            throw new CustomException("store delete failed");
        }

        return true;
    }
}