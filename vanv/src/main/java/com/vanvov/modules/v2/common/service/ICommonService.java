package com.vanvov.modules.v2.common.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;

import java.util.List;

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

}