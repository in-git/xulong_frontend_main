package com.vanvov.modules.store.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.SecurityUtils;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.goods.category.domain.EptGoodsCategory;
import com.vanvov.modules.goods.category.service.IEptGoodsCategoryService;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.mapper.EptStoreMapper;
import com.vanvov.modules.store.service.IEptStoreService;
import com.vanvov.modules.store.vo.EptStoreParents;
import com.vanvov.modules.store.vo.EptStoreTree;
import com.vanvov.modules.store.vo.EptStoreVo;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.system.domain.SysRole;
import com.vanvov.system.domain.SysUser;
import com.vanvov.system.domain.SysUserRole;
import com.vanvov.system.mapper.SysRoleMapper;
import com.vanvov.system.mapper.SysUserRoleMapper;
import com.vanvov.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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
    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final TokenService tokenService;
    private final IEptTemplateService templateService;
    private final IEptGoodsCategoryService goodsCategoryService;
    private final IEptGoodsFieldService goodsFieldService;
    private final IEptGoodsService goodsService;

    /**
     * 门店 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue(scope = true)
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
    @GenParamValue(scope = true)
    @Override
    public List<EptStoreVo> mList(EptStoreVo vo) {
        if (vo == null) new EptStoreVo();
        List<EptStoreVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    @GenParamValue(scope = true)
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
        // 设置上级门店ID
        vo.setParentId(vo.getId());
        vo.setId(null);

        if (!addVo(vo, EptStore.class)) {
            throw new CustomI18nException("store.data.save.failed");
        }
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());

        SysUser user = new SysUser();
        user.setSex("0");
        // 设置账号为启用状态
        user.setStatus("0");
        // 门店关联
        user.setDeptId(vo.getId());
        user.setUserName(vo.getUsername());
        user.setNickName(StringUtils.isBlank(vo.getStoreManager()) ? vo.getStoreName() : vo.getStoreManager());
        user.setPassword(SecurityUtils.encryptPassword(vo.getPassword()));
        user.setLang(loginUser.getUser().getLang());
        if (!userService.save(user)) {
            throw new CustomI18nException("store.user.create.failed");
        }

        // 设置门店编号
        String No = String.format("E%08d", user.getUserId());
        if (!lambdaUpdate().set(EptStore::getStoreNo, No).eq(EptStore::getId, vo.getId()).update()) {
            throw new CustomI18nException("store.data.save.failed");
        }

        vo.setUserId(user.getUserId());
        vo.setId(user.getDeptId());

        // 激活类型与主控创建都为顶层门店
        Long roleId = (auto || loginUser.getRoles().stream().anyMatch(t -> "admin".equals(t) || "common".equals(t) || "manager".equals(t))) ? 100L : 101L;
        // 账号角色
        SysUserRole userRole = new SysUserRole();
        userRole.setRoleId(roleId);
        userRole.setUserId(user.getUserId());

        if (userRoleMapper.insert(userRole) == 0) {
            throw new CustomI18nException("store.user.role.setting.failed");
        }
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public EptStoreVo updateStoreAccount(EptStoreVo vo) {
        String username = StringUtils.isBlank(vo.getUsername()) ? null : vo.getUsername();
        String encrypt = StringUtils.isBlank(vo.getPassword()) ? null : SecurityUtils.encryptPassword(vo.getPassword());

        if (username != null || encrypt != null) {
            LambdaUpdateChainWrapper<SysUser> update = userService.lambdaUpdate().set(username != null, SysUser::getUserName, username).set(encrypt != null, SysUser::getPassword, encrypt).eq(SysUser::getUserId, vo.getUserId());

            if (!update.update()) {
                throw new CustomI18nException("user.password.update.failed");
            }
        }

        if (!editVo(vo, EptStore.class)) {
            throw new CustomI18nException("store.data.update.failed");
        }

        return vo;
    }

    private <T> LambdaQueryWrapper<T> mWrapper(SFunction<T, ?> column, List<Long> ids) {
        return new LambdaQueryWrapper<T>().eq(ids.size() == 1, column, ids.get(0)).in(ids.size() > 1, column, ids);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void destroyStoreAccount(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return;
        SysUser sysUser = tokenService.getLoginUser(ServletUtils.getRequest()).getUser();
        // 不包括自己
        ids = ids.stream().filter(t -> !Objects.equals(sysUser.getDeptId(), t)).collect(Collectors.toList());
        if (ids.isEmpty()) return;

        // 删除门店关联的账号
        Long[] users = userService.lambdaQuery().in(SysUser::getDeptId, ids).select(SysUser::getUserId).list().stream().map(SysUser::getUserId).distinct().toArray(Long[]::new);
        if (users.length > 0) {
            // 删除相关角色关联
            userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().in(SysUserRole::getUserId, Arrays.asList(users)));
            // 删除账号
            userService.removeByIds(Arrays.asList(users));
        }

        // 删除门店创建的角色
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(SysRole::getDeptId, ids).select(SysRole::getRoleId);
        Long[] roles = roleMapper.selectList(wrapper).stream().map(SysRole::getRoleId).distinct().toArray(Long[]::new);
        if (roles.length > 0) {
            roleMapper.deleteBatchIds(Arrays.asList(roles));
        }
        // 删除模版
        templateService.remove(mWrapper(EptTemplate::getDeptId, ids));
        // 删除商品
        goodsCategoryService.remove(mWrapper(EptGoodsCategory::getDeptId, ids));
        goodsFieldService.remove(mWrapper(EptGoodsField::getDeptId, ids));
        goodsService.remove(mWrapper(EptGoods::getDeptId, ids));
        // 迁移基站
        IEptStationService stationService = SpringUtils.getBean(IEptStationService.class);
        Long[] stations = stationService.list(mWrapper(EptStation::getDeptId, ids)).stream().map(EptStation::getStationId).toArray(Long[]::new);
        stationService.refModify(sysUser.getDeptId(), stations);
        // 迁移价签
        IEptPriceTagService priceTagService = SpringUtils.getBean(IEptPriceTagService.class);
        Long[] priceTags = priceTagService.list(mWrapper(EptPriceTag::getDeptId, ids)).stream().map(EptPriceTag::getTagId).toArray(Long[]::new);
        priceTagService.refModify(sysUser.getDeptId(), priceTags);
        // 删除门店数据
        if (!removeByIds(ids)) {
            throw new CustomI18nException("store.data.delete.failed");
        }
    }

    @Override
    public SysUser resetStoreAccount(Long deptId, String username, String password) {

        Long[] array = userService.lambdaQuery().select(SysUser::getUserId).eq(SysUser::getDeptId, deptId).list().stream().map(SysUser::getUserId).toArray(Long[]::new);
        LambdaQueryWrapper<SysRole> queryWrapper = new LambdaQueryWrapper<SysRole>().select(SysRole::getRoleId, SysRole::getRoleKey).in(SysRole::getRoleKey, "major", "branch");
        List<SysRole> roles = roleMapper.selectList(queryWrapper);
        if (array.length > 0) {
            List<Long> roleId = roles.stream().map(SysRole::getRoleId).collect(Collectors.toList());
            LambdaQueryWrapper<SysUserRole> wrapper = new LambdaQueryWrapper<SysUserRole>().select(SysUserRole::getRoleId).in(SysUserRole::getRoleId, roleId);
            if (userRoleMapper.selectCount(wrapper) > 0) {
                throw new CustomI18nException("The store manager already exists!");
            }
        }
        if (roles == null) return null;

        Long[] roleIds = roles.stream().sorted((v1, v2) -> Math.toIntExact(v1.getRoleId() - v2.getRoleId())).map(SysRole::getRoleId).toArray(Long[]::new);
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        SysUser sysUser = new SysUser();
        sysUser.setSex("0");
        // 设置账号为启用状态
        sysUser.setStatus("0");
        // 门店关联
        sysUser.setDeptId(deptId);
        sysUser.setUserName(username);
        sysUser.setNickName(username);
        sysUser.setPassword(SecurityUtils.encryptPassword(password));
        sysUser.setLang(loginUser.getUser().getLang());
        sysUser.setCreateBy(loginUser.getUsername());
        sysUser.setCreateTime(new Date());

        if (!userService.save(sysUser)) {
            throw new CustomI18nException("store.user.create.failed");
        }

        // 激活类型与主控创建都为顶层门店
        Long roleId = loginUser.getRoles().stream().anyMatch(t -> "admin".equals(t) || "common".equals(t) || "manager".equals(t)) ? roleIds[0] : roleIds[1];
        // 账号角色
        SysUserRole userRole = new SysUserRole();
        userRole.setRoleId(roleId);
        userRole.setUserId(sysUser.getUserId());

        if (userRoleMapper.insert(userRole) == 0) {
            // 移除创建的用户
            userService.removeById(sysUser.getUserId());

            throw new CustomI18nException("store.user.role.setting.failed");
        }
        return sysUser;
    }

    private EptStoreTree tree(EptStoreTree node, List<EptStore> list) {
        List<EptStoreTree> nodes = list.stream().filter(t -> t.getParentId().equals(node.getId())).map(t -> {
            EptStoreTree tNode = new EptStoreTree();
            tNode.setId(t.getId());
            tNode.setName(t.getStoreName());
            tNode.setNum(t.getStoreNo());
            return tree(tNode, list);
        }).collect(Collectors.toList());

        node.setChildren(nodes);
        return node;
    }

    @Override
    public List<EptStoreTree> tree() {
        List<EptStore> stores = lambdaQuery().select(EptStore::getId, EptStore::getParentId, EptStore::getStoreNo, EptStore::getStoreName).list();
        return stores.stream().filter(t -> t.getParentId() == 0).map(t -> {
            EptStoreTree node = new EptStoreTree();
            node.setId(t.getId());
            node.setName(t.getStoreName());
            node.setNum(t.getStoreNo());
            return tree(node, stores);
        }).collect(Collectors.toList());
    }

    @Override
    public int resetNo() {
        int sum = 0;
        for (EptStore t : lambdaQuery().select(EptStore::getId)/*.isNull(EptStore::getStoreNo)*/.list()) {
            List<SysUser> sysUserList = userService.lambdaQuery().select(SysUser::getUserId).eq(SysUser::getDeptId, t.getId()).list();
            if (sysUserList != null && !sysUserList.isEmpty()) {
                SysUser sysUser = sysUserList.get(0);
                // 设置门店编号
                String No = String.format("E%08d", sysUser.getUserId());
                if (lambdaUpdate().set(EptStore::getStoreNo, No).eq(EptStore::getId, t.getId()).update()) {
                    sum += 1;
                }
            }
        }
        return sum;
    }

    private List<EptStoreParents> parents(List<EptStore> stores, Long id) {
        return stores.stream().filter(t -> t.getParentId().equals(id)).map(t -> {
            List<EptStoreParents> parents = parents(stores, t.getId());
            parents.add(new EptStoreParents(t.getId(), t.getStoreNo()));
            return parents.stream();
        }).reduce(Stream::concat).map(t -> t.collect(Collectors.toList())).orElse(new ArrayList<>());
    }

    @Override
    public Map<String, Long> parents(@NotNull LoginUser user) {
        List<EptStore> stores = lambdaQuery().select(EptStore::getId, EptStore::getParentId, EptStore::getStoreNo).isNotNull(EptStore::getStoreNo).list();
        Map<String, Long> map = new HashMap<>();
        Long id = user.getUser().getDeptId();
        if (!user.hasAnyRole("admin", "common", "manager")) {
            map.putAll(stores.stream().filter(t -> id.equals(t.getId())).collect(Collectors.toMap(EptStore::getStoreNo, EptStore::getId, (v1, v2) -> v1)));
            if (map.isEmpty()) return map;
        } else {
            // 管理员人员
            map.put("Y", 0L);
        }
        map.putAll(parents(stores, id).stream().collect(Collectors.toMap(EptStoreParents::getNo, EptStoreParents::getId, (v1, v2) -> v1)));
        return map;
    }
}