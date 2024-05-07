package com.vanvov.modules.common.utils;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.DateTimeUtils;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.reflect.ReflectUtils;
import com.vanvov.modules.common.annotation.I18n;
import com.vanvov.modules.common.domain.EasyI18nColumn;
import lombok.SneakyThrows;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 数据关系处理
 * @date 2023/10/13
 */
public class RefUtils {
    private final static Logger logger = LoggerFactory.getLogger("refUtils-logs");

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
     * @param ne           存在则不做转移
     * @param clear        置空字段
     */
    public static <T> boolean refObject(IService<T> service, SFunction<T, ?> column, Long to, SFunction<T, ?> where, Serializable[] serializable, boolean ne, SFunction<T, ?> clear) {
        if (serializable == null || serializable.length == 0) return false;
        LambdaUpdateWrapper<T> wrapper = new LambdaUpdateWrapper<>();
        // 转移数据
        wrapper.set(column, to).set(clear != null, clear, null).ne(ne, column, to).eq(serializable.length == 1, where, serializable[0]).in(serializable.length > 1, where, Arrays.asList(serializable));
        return service.update(wrapper);
    }

    /**
     * 数据转移
     *
     * @param column       门店标识字段
     * @param to           转移目标
     * @param where        部分转移时条件字段
     * @param serializable 部分转移时条件参数
     */
    public static <T> void refObject(IService<T> service, SFunction<T, ?> column, Long to, SFunction<T, ?> where, Serializable[] serializable) {
        refObject(service, column, to, where, serializable, false, null);
    }

    /**
     * 字段列表
     */
    @SneakyThrows
    public static <T> List<EasyI18nColumn> refColumns(Class<T> tClass, Class<? extends Annotation> anno) {
        List<EasyI18nColumn> columns = new ArrayList<>();
        Method method = anno.getDeclaredMethod("value");
        for (Field field : tClass.getDeclaredFields()) {
            if (field.isAnnotationPresent(anno)) {
                field.setAccessible(true);
                String value = field.getAnnotation(I18n.class).value();
                Annotation annotation = field.getAnnotation(anno);
                columns.add(new EasyI18nColumn((int) method.invoke(annotation), value, field.getName()));
            }
        }
        return columns;
    }

    public static <T> List<List<String>> refColumnsList(Class<T> tClass, Class<? extends Annotation> aclass, @NotNull final Locale locale) {
        List<EasyI18nColumn> columns = refColumns(tClass, aclass);
        if (columns.isEmpty()) return new ArrayList<>();
        return columns.stream().sorted(Comparator.comparingInt(EasyI18nColumn::getSort)).map(t -> List.of(MessageUtils.message(locale, t.getI18n()))).collect(Collectors.toList());
    }

    /**
     * Excel表数据转实体
     */
    @SneakyThrows
    public static <T> List<T> refExcel2Object(Class<T> tClass, Class<? extends Annotation> aclass, byte[] bytes, Locale locale, BiConsumer<T, Map<String, String>> func) {
        List<Map<String, String>> mList = EasyExcelUtils.parseExcel(bytes);
        if (mList.isEmpty()) {
            throw new CustomI18nException("poi.read.invalid");
        }
        Map<String, String> map = refColumns(tClass, aclass).stream().collect(Collectors.toMap(t -> MessageUtils.message(t.getI18n(), locale), EasyI18nColumn::getName));
        return mList.stream().map(t -> {
            T vo = null;
            try {
                vo = tClass.getDeclaredConstructor().newInstance();
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                     NoSuchMethodException ignored) {
            }
            for (Map.Entry<String, String> entry : t.entrySet()) {
                String key = entry.getKey();
                if (map.containsKey(key)) {
                    String name = map.get(key);
                    name = "set" + StrUtils.upperFirst(name);
                    ReflectUtils.invokeMethodByName(vo, name, new Object[]{entry.getValue()});
                }
            }
            if (func != null) func.accept(vo, t);
            return vo;
        }).collect(Collectors.toList());
    }

    public static <T, E> List<T> refExcel2Object(Class<T> tClass, Class<? extends Annotation> aclass, byte[] bytes, Locale locale) {
        return refExcel2Object(tClass, aclass, bytes, locale, null);
    }

    /**
     * 数据转excel清单
     *
     * @param list 数据源
     */
    @SneakyThrows
    public static <T> List<List<String>> refAnnotData(Class<T> tClass, Class<? extends Annotation> aclass, Function<Field, Integer> sFunc, List<T> list, Function<T, List<String>> func) {
        if (list == null || list.isEmpty()) return new ArrayList<>();
        // 方法排序
        List<Method> methods = Arrays.stream(tClass.getDeclaredFields()).filter(t -> t.isAnnotationPresent(aclass)).peek(t -> t.setAccessible(true)).sorted(Comparator.comparingInt(sFunc::apply)).map(t -> {
            String name = "get" + t.getName().substring(0, 1).toUpperCase() + t.getName().substring(1);
            try {
                return tClass.getMethod(name);
            } catch (NoSuchMethodException e) {
                logger.error("No such method: {}", name);
                return null;
            }
        }).collect(Collectors.toList());
        // 构造值
        List<List<String>> values = new ArrayList<>();
        for (T t : list) {
            List<String> tList = new ArrayList<>();
            for (Method method : methods) {
                String value = "";
                if (method == null) {
                    tList.add(value);
                    continue;
                }
                Object o = method.invoke(t);
                if (o == null) {
                    tList.add(value);
                    continue;
                }
                if (o instanceof String) {
                    value = (String) o;
                } else if (o instanceof Date) {
                    value = DateTimeUtils.formatDatetime((Date) o);
                } else if (o instanceof LocalDateTime) {
                    value = DateTimeUtils.formatLocalDatetime((LocalDateTime) o);
                } else {
                    value = o.toString();
                }
                tList.add(value);
            }
            // 额外项
            if (func != null) {
                tList.addAll(func.apply(t));
            }
            values.add(tList);
        }
        return values;
    }

    /**
     * @param list 数据源
     */
    public static <T> List<List<String>> refAnnotData(Class<T> tClass, Class<? extends Annotation> aclass, Function<Field, Integer> sFunc, List<T> list) {
        return refAnnotData(tClass, aclass, sFunc, list, null);
    }
}