package com.vanvov.modules.sendqueue.redis;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.modules.common.mqtt.topic.gateway.GwWhiteList;
import com.vanvov.modules.common.mqtt.topic.hardware.PriceTagPacket;
import com.vanvov.modules.common.mqtt.topic.hardware.PriceTagQueues;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.mqtt.client.MqttService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/1/17
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class RedisMessageListener implements MessageListener {
    private final MqttService mqttService;

    private final IEptPriceTagService priceTagService;

    private final IEptSendQueueService sendQueueService;

    private final RedisCacheService redisCacheService;

    private final ScheduledExecutorService executorService;

    @Override
    public void onMessage(@NotNull Message message, byte[] pattern) {
        if (!JSON.isValid(message.toString())) {
            log.error("无效的JSON格式 {}", message);
            return;
        }

        // 订阅频道
        String string = new String(pattern);

        JSONObject t = JSON.parseObject(message.getBody());
        // 订阅
        String name = t.getString("subscriber");
        // 数据KEY值
        String key = "GROUP_SEND_NAME_" + name;
        // 名单占用状态
        String busy = Constants.BUSY_WHITE_NAME + name;

        // 缓存队列
        if (Constants.STASH_QUEUE_NOTIFY.equals(string)) {
            redisCacheService.rPush(key, t.getObject("topic", PriceTagPacket.class));

            String object = redisCacheService.getObjectCache(busy);
            System.out.println("object = " + object);
            if (!"0".equals(object)) {
                LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
                wrapper.select(EptPriceTag::getTagCode).apply(" station_id = (select station_id from ept_station where station_num = '" + name + "')");
                List<GwWhiteList.TagWhite> whites = priceTagService.list(wrapper).stream().map(t1 -> StrUtils.subAfterStr(t1.getTagCode(), 10)).map(Long::parseLong).filter(t1 -> t1 < 4294967295L).map(GwWhiteList.TagWhite::new).collect(Collectors.toList());

                Map<Long, Integer> map = new HashMap<>();
                for (GwWhiteList.TagWhite white : whites) {
                    if (map.containsKey(white.getId())) {
                        Integer integer = map.get(white.getId()) + 1;
                        map.put(white.getId(), integer);
                    } else {
                        map.put(white.getId(), 1);
                    }
                }

                System.out.println("whites.size() = " + whites.size());
                GwWhiteList whiteList = new GwWhiteList();
                whiteList.setStationNum(name);
                whiteList.setListTags(whites);
                whiteList.setListLen(whites.size());
                whiteList.setPacketSn(StrUtils.shortId());

                // TODO 名单推送失败,切换基站
                if (!mqttService.send(whiteList.sendAddr(), JSON.toJSONBytes(whiteList, JSONWriter.Feature.NotWriteDefaultValue))) {
                    return;
                }
                log.info("[WHITE] 主题：{}  内容:{}", whiteList.sendAddr(), JSON.toJSONString(whiteList));
                redisCacheService.setObjectCache(busy, "0");
            } else {
                redisCacheService.publish(name, Constants.SEND_QUEUE_NOTIFY, null);
            }
            return;
        }

        if (Constants.SEND_QUEUE_NOTIFY.equals(string)) {
            // 执行线程标记
            String alive = RedisKey.GROUP_SEND_THREAD_ALIVE + name;

            synchronized (RedisMessageListener.class) {
                if (!redisCacheService.hashObject(alive)) {
                    redisCacheService.setExpireObjectCache(alive, "RUNNING", 1, TimeUnit.HOURS);
                    executorService.schedule(() -> {
                        // 前置URL
                        String preURL = VanvConfig.getHttpPre() + FileUtils.relativePath(VanvConfig.getTemplateTagPath(), VanvConfig.getProfile());
                        // 发送失败次数
                        int error = 0;
                        while (error < 120) {
                            // TODO
                            String object = redisCacheService.getObjectCache(busy);
                            // 重新发送名单
                            if (!"0".equals(object) && redisCacheService.count(key) > 0) {
                                redisCacheService.deleteObject(alive);
                                return;
                            }

                            // 读取数据
                            List<PriceTagPacket> tags = redisCacheService.lPop(key, 100);
                            // 去重
                            List<PriceTagPacket> packets = tags.stream().collect(Collectors.groupingBy(PriceTagPacket::getTagCode)).values().stream().map(value -> {
                                // 超过一条
                                if (value.size() > 1) {
                                    int end = value.size() - 1;
                                    for (int i = 0; i < end; i++) {
                                        PriceTagPacket packet = value.get(i);
                                        sendQueueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.CANCEL).set(EptSendQueue::getErr, null).set(EptSendQueue::getDoneTime, new Date()).eq(EptSendQueue::getQueueId, packet.getQueueId()).update();
                                    }
                                    return value.get(end);
                                }
                                return value.get(0);
                            }).collect(Collectors.toList());

                            // 构建批量下发数据
                            PriceTagQueues queue = new PriceTagQueues();
                            // 任务ID
                            queue.setQueueId("" + StrUtils.snowId());
                            // 下发价签
                            queue.setTags(packets);
                            // 图片资源前缀
                            queue.setImageStr(preURL);
                            // 基站编号
                            queue.setStationNum(name);
                            // 发送标识
                            queue.setStatus((byte) 0);

                            // TODO 下发推送失败,切换基站
                            if (!sendQueueService.issued(queue)) {
                                log.error("SEND_ERROR ===> {}", queue);
                                error++;
                                continue;
                            }

                            try {
                                TimeUnit.MILLISECONDS.sleep(1000L);
                            } catch (InterruptedException e) {
                                log.error("SLEEP EX:", e);
                            }
                            // 查看队列个数
                            Long count = redisCacheService.count(key);
                            log.info("{} ==> {}", key, count);
                            if (count == 0) {
                                redisCacheService.deleteObject(alive);
                                log.info("{} PUSH FINISH.", name);
                                return;
                            }
                        }
                        // 未全部下发异常终止
                    }, 1, TimeUnit.SECONDS);
                }
            }
        }

    }
}
