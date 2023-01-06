package com.vanvov.modules.store.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.core.domain.entity.SysUser;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.SecurityUtils;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.framework.web.service.TokenService;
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
    @Override
    public List<EptStoreVo> mList(EptStoreVo vo) {
        if (vo == null) new EptStoreVo();
        List<EptStoreVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public EptStoreVo createStoreAccount(EptStoreVo vo) {
        if (StringUtils.isAnyBlank(vo.getStoreName(), vo.getUsername(), vo.getPassword())) {
            throw new CustomException("店名、账号、密码不能为空");
        }
        // 判断账号是否存在
        if (userService.count(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUserName, vo.getUsername())) > 0) {
            throw new CustomException("[" + vo.getUsername() + "]账号已存在");
        }
        // 获取总店
        SysUser sysUser = tokenService.getLoginUser(ServletUtils.getRequest()).getUser();
        EptStore store = getBaseMapper().selectOne(new LambdaQueryWrapper<EptStore>().eq(EptStore::getId, sysUser.getDeptId()));
        if (store == null) {
            throw new CustomException("该账号没有关联到店铺");
        }
        // 设置总店
        vo.setParentId(store.getId());

        // 创建新门店
        if (!addVo(vo, EptStore.class)) {
            throw new CustomException("门店数据写入失败");
        }
        // 创建新账号
        SysUser user = new SysUser();
        user.setSex("0");
        // 设置账号为启用状态
        user.setStatus("0");
        // 设置门店关联
        user.setDeptId(vo.getId());
        user.setUserName(vo.getUsername());
        user.setNickName(vo.getStoreManager());
        user.setPassword(SecurityUtils.encryptPassword(vo.getPassword()));
        if (!userService.saveOrUpdate(user)) {
            throw new CustomException("门店账号创建失败");
        }
        // 设置账号的角色
        SysUserRole userRole = new SysUserRole();
        // 设置为分店账号
        userRole.setUserId(user.getUserId());
        userRole.setRoleId(101L);
        if (userRoleMapper.insert(userRole) == 0) {
            throw new CustomException("无法为账户设定角色");
        }

        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean destroyStoreAccount(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return true;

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
            throw new CustomException("门店删除失败");
        }

        return true;
    }
}
