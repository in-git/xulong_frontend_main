package com.vanvov.modules.common.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.modules.common.domain.KvObject;
import com.vanvov.system.domain.SysUser;

import java.io.Serializable;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @authoer: HuangYongLang
 * @datetime: 2022/11/30 15:49
 * @description: 通用接口
 */
public interface ICommonService<T, V> extends IService<T> {
    /**
     * @param vo 查询条件
     */
    IPage<V> mListPage(V vo);

    /**
     * @param vo 查询条件
     */
    List<V> mList(V vo);

    /**
     * 添加
     *
     * @param vo     视图对象
     * @param tClass domain类型
     */
    default boolean addVo(V vo, Class<T> tClass) {
        // 拷贝数据
        T t1 = CglibBeanCopierUtils.copyProperties(vo, tClass);
        // 添加数据
        if (this.getBaseMapper().insert(t1) == 0) return false;

        CglibBeanCopierUtils.copyProperties(t1, vo);
        return true;
    }

    /**
     * 修改
     *
     * @param vo     视图对象
     * @param tClass domain类型
     */
    default boolean editVo(V vo, Class<T> tClass) {
        // 拷贝数据
        T t1 = CglibBeanCopierUtils.copyProperties(vo, tClass);
        // 更新数据
        if (this.getBaseMapper().updateById(t1) == 0) return false;

        CglibBeanCopierUtils.copyProperties(t1, vo);
        return true;
    }

    /**
     * 单个权限校验
     */
    default void iPermission(LoginUser loginUser, Serializable id, SFunction<T, ?> column, Function<T, KvObject<Long, String>> func, List<SFunction<T, ?>> columns) {
        if (!loginUser.hasAnyRole("admin", "common", "manager")) {
            LambdaQueryWrapper<T> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(columns).eq(column, id);

            T t = getBaseMapper().selectOne(wrapper);
            if (t == null) return;

            KvObject<Long, String> object = func.apply(t);
            SysUser sysUser = loginUser.getUser();
            if (object.getId() == null || !sysUser.getDeptId().equals(object.getId())) {
                throw new CustomI18nException("sys.no.permission", object.getName());
            }
        }
    }

    /**
     * 无权限操作列表
     */
    default void iPermissions(LoginUser loginUser, Serializable[] id, SFunction<T, ?> column, Function<T, KvObject<Long, String>> func, List<SFunction<T, ?>> columns) {
        if (!loginUser.hasAnyRole("admin", "common", "manager")) {
            LambdaQueryWrapper<T> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(columns).eq(id.length == 1, column, id[0]).in(id.length > 1, column, Arrays.asList(id));

            List<T> list = getBaseMapper().selectList(wrapper);
            if (list == null || list.isEmpty()) return;

            Long deptId = loginUser.getUser().getDeptId();
            Set<String> strings = list.stream().map(func).filter(t -> t.getId() == null || !deptId.equals(t.getId())).map(KvObject::getName).collect(Collectors.toSet());

            if (!strings.isEmpty()) {
                throw new CustomI18nException("sys.no.permission", strings);
            }
        }
    }

    /**
     * 单条数据操作权限判断
     */
    default void permission(LoginUser loginUser, Serializable id) {
        System.out.println("Not overwrite permission in children class.");
    }


    /**
     * 多条数据操作权限判断
     */
    default void permissions(LoginUser loginUser, Serializable[] id) {
        System.out.println("Not overwrite permissions in children class.");
    }
}