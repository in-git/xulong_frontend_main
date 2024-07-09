package com.vanvov.modules.common.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONPath;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.common.domain.EptAttribute;
import com.vanvov.modules.common.domain.EptTemplateSubs;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 模板缓存维护
 * @date 2024/5/30
 */
public class RedisCacheManage<T> {
    /**
     * 缓存 KEY
     */
    private final String prefix;
    /**
     * Redis操作对象
     */
    private final RedisCacheService redisCacheService;


    public RedisCacheManage(@NotNull String prefix, @NotNull RedisCacheService redisCacheService) {
        this.prefix = prefix;
        this.redisCacheService = redisCacheService;
    }

    /**
     * 读取缓存数据
     *
     * @param id   缓存 KEY
     * @param db   从数据中读取模板
     * @param func 读取缓存回调
     */
    public <R> R readCache(Long id, BaseMapper<T> baseMapper, Function<T, String> db, Function<JSONObject, R> func) {
        // 缓存内容
        String string = redisCacheService.getHash(prefix, "" + id);
        // 缓存数据不存在
        if (string == null || string.isEmpty()) {
            // 从数据库中读取
            T t = baseMapper.selectById(id);
            if (t == null) {
                throw new CustomI18nException("template.data.not.found", id);
            }
            string = db.apply(t);
            if (!JSON.isValid(string)) {
                throw new CustomI18nException("template.data.not.found", id);
            }
            // 回写缓存
            writeHashCache(id, string);
        } else {
            // JSON格式错误
            if (!JSON.isValid(string)) return null;
        }

        JSONObject object = JSONObject.parseObject(string);
        JSONPath.set(object, "$.stage.id", id);

        // JSON版本切换
        if (!JSONPath.contains(string, "$.stage.subs") || object.getJSONObject("stage").getJSONArray("subs").isEmpty()) {

            JSONPath.set(object, "$.stage.version", "甲");
            JSONPath.set(object, "$.stage.split", "0");
            List<EptAttribute> attributes = object.getObject("templateList", new TypeReference<>() {
            });
            // 画布
            JSONObject t = object.getJSONObject("stage");
            if (!t.containsKey("resolutionId")) {
                t.put("resolutionId", t.getString("templateResolution"));
            }
            EptTemplateSubs subs = object.getObject("stage", EptTemplateSubs.class);
            subs.setAttributes(attributes == null ? new ArrayList<>() : attributes);
            subs.setAlias("a");

            JSONPath.set(object, "$.stage.subs", List.of(subs));
        }
        return func.apply(object);
    }

    /**
     * 缓存数据到Hash表中
     *
     * @param id     缓存 KEY
     * @param object 缓存数据
     */
    public void writeHashCache(Long id, String object) {
        // 执行添加操作
        redisCacheService.addHash(prefix, "" + id, object);
    }

    /**
     * 删除Hash表中的缓存
     *
     * @param serializables 删除列表
     */
    public int deleteHashCache(Long[] serializables) {
        // 删除对象集合
        Object[] objects = Arrays.stream(serializables).map(String::valueOf).toArray(Object[]::new);
        // 执行删除操作
        return redisCacheService.deleteHash(prefix, objects);
    }

}