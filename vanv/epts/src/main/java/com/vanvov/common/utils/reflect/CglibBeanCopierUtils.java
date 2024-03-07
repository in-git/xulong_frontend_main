package com.vanvov.common.utils.reflect;

import com.vanvov.common.exception.CustomI18nException;
import org.springframework.cglib.beans.BeanCopier;

import java.lang.reflect.InvocationTargetException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2022/12/28
 */
public final class CglibBeanCopierUtils {
    /**
     * BeanCopier 缓存Map
     */
    private final static Map<String, BeanCopier> CACHE = new ConcurrentHashMap<>();

    /**
     * 将source对象的属性拷贝到target对象中去
     *
     * @param source 源对象
     * @param target 目标对象
     */
    public static void copyProperties(Object source, Object target) {
        // Map 缓存Key
        String cacheKey = source.getClass() + "_" + target.getClass();
        BeanCopier copier;
        if (CACHE.containsKey(cacheKey)) {
            copier = CACHE.get(cacheKey);
        } else {
            copier = BeanCopier.create(source.getClass(), target.getClass(), false);
            CACHE.put(cacheKey, copier);
        }
        copier.copy(source, target, null);
    }

    /**
     * @param source 源
     * @param t      目标对象
     * @param <T>    目标对象的类型
     */
    public static <T> T copyProperties(Object source, Class<T> t) {
        T t1;
        try {
            t1 = t.getDeclaredConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                 NoSuchMethodException e) {
            throw new CustomI18nException("utils.cglib.init.error", e, t.getSimpleName());
        }
        copyProperties(source, t1);
        return t1;
    }
}
