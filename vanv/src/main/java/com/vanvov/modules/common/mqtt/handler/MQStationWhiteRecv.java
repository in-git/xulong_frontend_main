package com.vanvov.modules.common.mqtt.handler;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.modules.common.mqtt.domain.MQWhiteRecv;
import com.vanvov.modules.common.mqtt.topic.gateway.GwWhiteList;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.mqtt.service.MqttMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/1/26
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service("taskListRec")
public class MQStationWhiteRecv implements MqttMessageHandler {
    private final static Logger logger = LoggerFactory.getLogger("mqtt-logs");
    private final RedisCacheService redisCacheService;

    @Override
    public void process(JSONObject jo) {
        MQWhiteRecv recv = jo.toJavaObject(MQWhiteRecv.class);
        // 基站编号
        String name = recv.getStationNum();
        // 设置白名单
        List<GwWhiteList.TagWhite> whites = recv.getListTags();
        // 接收名单数量
        int size = whites.size();
        // 名单溢出
        boolean OVERFLOW = recv.getRecListLen() > size;

        whites.stream().map(t -> String.format("%010d", t.getId())).forEach(t -> {
            redisCacheService.addHashSet(RedisKey.GROUP_STATION_WHITE_ENROLL + name, t);
            // 临时名单移除
            log.debug("DEL WHITE IN: {}", redisCacheService.delHashSet(RedisKey.GROUP_STATION_WHITE_IN_LIST + name, t));
            // 记录历史名单
            if (OVERFLOW) redisCacheService.addHashSet(RedisKey.GROUP_STATION_WHITE_ENROLL_RECV + name, t);
        });
        // 名单状态长期生效
        redisCacheService.setObjectCache(RedisKey.GROUP_STATION_WHITE_RECV + name, "Y");
        logger.info("[{}] RECV ENROLL_WHITE_NAME. {}", name, JSON.toJSONString(recv, JSONWriter.Feature.NotWriteEmptyArray));
        redisCacheService.publish(name, RedisKey.GROUP_TASK_RUN, size);
    }
}