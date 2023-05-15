package com.vanvov.modules.demo.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.modules.common.mqtt.topic.TagQueue;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.mqtt.client.MqttService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/3/30
 */
@SuppressWarnings(value = {"unchecked", "rawtypes"})
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
public class DemoController {
    private final MqttService mqttService;

    private final RedisTemplate redisTemplate;

    private final IEptPriceTagService tagService;

    /**
     * @param num 基站编号
     */

    @GetMapping("demo")
    public List<String> test(String num, int x, int y) {
        List<String> strings = new LinkedList<>();

        TagQueue topic;
        String[] images = new String[]{"1620718171660992511", "1620957525960474625", "1620971752976728065", "1620975290037530625", "1620975428248236034", "1620975508564963329", "1621042555370008578", "1627866462026600449", "1622419294490853378", "1622790045152759809", "1623149005688950785", "1623938345214091265", "1636219560717635585", "1627631336202047490", "1627866697499021313", "1627866662635966466"};

        int length = images.length;
        for (int i = x; i < y; i++) {
            String format = String.format("22072900203206%04d", i);
            topic = new TagQueue(format);
            topic.setQueueId(String.valueOf(StrUtils.snowId()));
            topic.setPacketSn(StrUtils.shortId());
            int i1 = i % length;
            topic.setImageStr(String.format("http://192.168.0.166:9020/epts-api/profile/upload/tag/%s_1.bmp#http://192.168.0.166:9020/epts-api/profile/upload/tag/%s_2.bmp", images[i1], images[i1]));
            topic.setStatus((byte) 0);
            topic.setStationNum(num);
            if (mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.WriteMapNullValue))) {
                strings.add(format);
            }
        }
        return strings;
    }

    @SuppressWarnings(value = {"unchecked"})
    @GetMapping("t_redis")
    public Object redis() {
        Set<String> keys = redisTemplate.keys(RedisKey.TAG_COUNT_SVR + "*");
        if (keys == null) return "[]";

        Map<String, String> mMap = tagService.lambdaQuery().select(EptPriceTag::getTagCode, EptPriceTag::getSoc).eq(EptPriceTag::getDeptId, 1L).isNotNull(EptPriceTag::getSoc).list().stream().collect(Collectors.toMap(t -> StrUtils.subAfterStr(t.getTagCode(), 10), t -> String.valueOf(t.getSoc().floatValue()), (v1, v2) -> v1));

        List<Map<String, Object>> maps = keys.stream().map(t -> {
            String key = t.substring(RedisKey.TAG_COUNT_SVR.length());
            Object svr = redisTemplate.opsForValue().get(t);
            Object value = redisTemplate.opsForValue().get(RedisKey.TAG_COUNT_RECEIVE + key);
            if (svr == null || value == null) return null;
            Object tm = redisTemplate.opsForHash().get(RedisKey.TAG_COUNT_SVR_TM, key);
            Map<String, Object> obj = new LinkedHashMap<>();
            obj.put("code", key);
            obj.put("srv", svr);
            obj.put("rev", value);

            obj.put("soc", Optional.ofNullable(mMap.get(key)).orElse("0"));
            obj.put("tm", tm == null ? "" : tm);
            return obj;
        }).filter(Objects::nonNull).sorted(Comparator.comparingInt(v -> ((Integer) v.get("rev")))).collect(Collectors.toList());

        return JSON.toJSONString(maps, SerializerFeature.PrettyFormat);
    }
}