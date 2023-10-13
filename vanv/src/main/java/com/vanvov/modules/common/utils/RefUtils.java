package com.vanvov.modules.common.utils;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.service.IService;

import java.io.Serializable;
import java.util.Arrays;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 数据关系处理
 * @date 2023/10/13
 */
public class RefUtils {

    /**
     * 价签解绑模版或商品
     *
     * @param column       模版ID或商品ID
     * @param serializable 关联的ID
     */
    public static <T> void refObject(IService<T> service, SFunction<T, ?> column, Serializable[] serializable) {
        if (serializable == null || serializable.length == 0) return;
        LambdaUpdateWrapper<T> wrapper = new LambdaUpdateWrapper<>();
        // 置空模版ID或商品ID
        wrapper.set(column, null).eq(serializable.length == 1, column, serializable[0]).in(serializable.length > 1, column, Arrays.asList(serializable));
        service.update(wrapper);
    }

    /**
     * 数据转移
     *
     * @param column       门店标识字段
     * @param to           转移目标
     * @param where        部分转移时条件字段
     * @param serializable 部分转移时条件参数
     */
    public static <T> boolean refObject(IService<T> service, SFunction<T, ?> column, Long to, SFunction<T, ?> where, Long[] serializable) {
        if (serializable == null || serializable.length == 0) return false;
        LambdaUpdateWrapper<T> wrapper = new LambdaUpdateWrapper<>();
        // 转移数据
        wrapper.set(column, to).eq(serializable.length == 1, where, serializable[0]).in(serializable.length > 1, where, Arrays.asList(serializable));
        return service.update(wrapper);
    }
}
