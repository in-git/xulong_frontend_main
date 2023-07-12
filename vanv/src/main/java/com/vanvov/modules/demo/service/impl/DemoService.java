package com.vanvov.modules.demo.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/5/24
 */
@SuppressWarnings(value = {"unchecked", "rawtypes"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class DemoService {
    private final RedisTemplate redisTemplate;

    private final IEptPriceTagService tagService;

    public byte[] redis() {
        Set<String> keys = redisTemplate.keys(RedisKey.TAG_COUNT_SVR + "*");
        if (keys == null) return new byte[0];

        Map<String, String> mMap = tagService.lambdaQuery().select(EptPriceTag::getTagCode, EptPriceTag::getSoc).eq(EptPriceTag::getDeptId, 1L).isNotNull(EptPriceTag::getSoc).list().stream().collect(Collectors.toMap(t -> StrUtils.subAfterStr(t.getTagCode(), 10), t -> String.valueOf(t.getSoc().floatValue()), (v1, v2) -> v1));

        List<Map<String, Object>> maps = keys.stream().map(t -> {
            String key = t.substring(RedisKey.TAG_COUNT_SVR.length());
            Object svr = redisTemplate.opsForValue().get(t);
            Object value = redisTemplate.opsForValue().get(RedisKey.TAG_COUNT_RECEIVE + key);
            if (svr == null || value == null) return null;
            Object tm = redisTemplate.opsForHash().get(RedisKey.TAG_COUNT_SVR_TM, key);
            if (tm == null) return null;

            Map<String, Object> obj = new LinkedHashMap<>();
            obj.put("code", key);
            obj.put("srv", svr);
            obj.put("rev", value);

            obj.put("soc", Optional.ofNullable(mMap.get(key)).orElse("0"));
            obj.put("tm", tm);
            return obj;
        }).filter(Objects::nonNull).sorted(Comparator.comparingInt(v -> ((Integer) v.get("rev")))).collect(Collectors.toList());
        // 返回byte
        return JSON.toJSONBytes(maps, SerializerFeature.NotWriteDefaultValue);
    }
}
