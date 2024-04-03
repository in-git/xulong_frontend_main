package com.vanvov.modules.common.redis;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.enums.QueueError;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.framework.config.properties.AliProperties;
import com.vanvov.modules.common.domain.BelongStation;
import com.vanvov.modules.common.mqtt.topic.gateway.GwWhiteList;
import com.vanvov.modules.common.mqtt.topic.hardware.*;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.mqtt.client.MqttService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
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
    private final static Logger logger = LoggerFactory.getLogger("mqtt-logs");

    private final VanvConfig config;

    private final AliProperties properties;

    private final MqttService mqttService;

    private final IEptPriceTagService priceTagService;

    private final IEptStationService stationService;

    private final IEptSendQueueService sendQueueService;

    private final RedisCacheService redisCacheService;

    private final ScheduledExecutorService executorService;


    /**
     * @param key  缓存数据KEY
     * @param rows 读取行数
     * @param func 回调
     */
    private <T> T remove_duplicates(String key, int rows, Function<List<PriceTagPacket>, T> func) {
        // 读取重推数据
        List<PriceTagPacket> objects = redisCacheService.lPop(key, rows);
        // 去重
        List<PriceTagPacket> packets = objects.stream().collect(Collectors.groupingBy(PriceTagPacket::getTagCode)).values().stream().map(value -> {
            // 超过一条
            if (value.size() > 1) {
                int end = value.size() - 1;
                for (int i = 0; i < end; i++) {
                    PriceTagPacket packet = value.get(i);
                    sendQueueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.UPDATED).set(EptSendQueue::getErr, QueueError.REPLACED_NEW_TASK).set(EptSendQueue::getDoneTime, new Date()).eq(EptSendQueue::getQueueId, packet.getQueueId()).update();
                }
                return value.get(end);
            }
            return value.get(0);
        }).collect(Collectors.toList());

        return func.apply(packets);
    }

    /**
     * @param packets 下发数据
     * @param num     下发基站
     * @param type    下发标识
     */
    private boolean queues_issued(List<PriceTagPacket> packets, String num, byte type) {
        if (packets == null || packets.isEmpty()) return false;
        // 云存储配置
        String bucket = properties.getBucket();
        // 存储节点
        String endpoint = properties.getOssEndpoint();
        // 前置URL
        String preURL = (config.isOss() ? ("http://" + bucket + "." + endpoint) : VanvConfig.getHttpPre()) + FileUtils.relativePath(VanvConfig.getTemplateTagPath(), VanvConfig.getProfile());
        // 构建批量下发数据
        PriceTagQueues queue = new PriceTagQueues();
        // 任务ID
        queue.setQueueId(StrUtils.snowIdStr());
        // 下发价签
        queue.setTags(packets);
        // 图片资源前缀
        queue.setImageStr(preURL);
        // 基站编号
        queue.setStationNum(num);
        // 发送标识
        queue.setStatus(type);

        if (!sendQueueService.issued(queue)) {
            log.error("MQTT ISSUED FAILED! {} {}", num, type);
            return true;
        }
        // 已用过此基站
        String EACH_IN = RedisKey.EACH_STATION_IN_PRICE_TAG;
        for (PriceTagPacket packet : packets) {
            String KEY = EACH_IN + packet.getTagCode() + "_" + packet.getPacketSn() + ":" + num;
            if (!redisCacheService.hashObject(KEY)) {
                redisCacheService.setObjectCache(KEY, "Y", 15, TimeUnit.MINUTES);
            }
        }
        return false;
    }

    /**
     * 设置超时
     *
     * @param packet 任务
     */
    private void queue_timeout(String num, PriceTagPacket packet) {
        String queueId = packet.getQueueId();
        sendQueueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.TIMEOUT).set(EptSendQueue::getDoneTime, new Date()).eq(EptSendQueue::getQueueId, queueId).update();
        logger.warn("{} => {} TIMEOUT_{}", num, packet.getTagCode(), packet);
    }

    /**
     * @param num 基站编码
     */
    private void execCacheTask(String num) {
        synchronized (RedisMessageListener.class) {
            // 执行线程标记
            String ALIVE = RedisKey.GROUP_THREAD_ALIVE + num;
            // 名单状态
            String RECV = RedisKey.GROUP_STATION_WHITE_RECV + num;
            // 线程未启动且基站已接收名单
            if (!redisCacheService.hashObject(ALIVE) && "Y".equals(redisCacheService.getObjectCache(RECV))) {
                redisCacheService.setObjectCache(ALIVE, "RUNNING", 1, TimeUnit.HOURS);

                executorService.schedule(() -> {
                    // 名单
                    String ENROLL_RECV = RedisKey.GROUP_STATION_WHITE_ENROLL_RECV + num;

                    // 超时重推任务
                    String RE_QUEUE = RedisKey.GROUP_RE_SEND_QUEUE + num;

                    // 非在册下发任务
                    //String NO_ENROLL_QUEUE = RedisKey.GROUP_NOT_ENROLL_QUEUE + num;
                    // 非在册更新任务
                    String NOT_ENROLL_UPGRADE = RedisKey.GROUP_NOT_ENROLL_UPGRADE + num;
                    // 非在册闪灯任务
                    String NOT_ENROLL_LIGHT = RedisKey.GROUP_NOT_ENROLL_LIGHT + num;

                    // 推图任务
                    String ENROLL_QUEUE = RedisKey.GROUP_SEND_QUEUE + num;
                    // 固件更新
                    String ENROLL_UPGRADE = RedisKey.GROUP_SEND_UPGRADE + num;
                    // 闪灯任务
                    String ENROLL_LIGHT = RedisKey.GROUP_SEND_LIGHT + num;

                    // 发送失败计数
                    int error = 0;
                    try {
                        while (error < 120 && (!Thread.currentThread().isInterrupted())) {
                            // 超时推图任务
                            Long count0 = redisCacheService.countList(RE_QUEUE);
                            // 剩余推图任务
                            Long count1 = redisCacheService.countList(ENROLL_QUEUE);
                            // 剩余固件升级任务
                            Long count2 = redisCacheService.countList(ENROLL_UPGRADE);
                            // 剩余闪灯任务
                            Long count3 = redisCacheService.countList(ENROLL_LIGHT);

                            // 超时任务
                            List<PriceTagPacket> timeoutPackets = remove_duplicates(RE_QUEUE, count0.intValue(), packetList -> packetList);
                            if (queues_issued(timeoutPackets, num, (byte) 1)) {
                                // 数据推送失败,任务重新入列
                                timeoutPackets.forEach(packet -> redisCacheService.rPush(RE_QUEUE + num, packet));
                                error++;
                            }

                            // 白名单状态
                            boolean object = "Y".equals(redisCacheService.getObjectCache(RECV));
                            // 还有未完成的任务且基站端已终止接收，重新发送白名单
                            if (!object && (count1 > 0 || count2 > 0 || count3 > 0)) {
                                redisCacheService.deleteObject(ALIVE);
                                doWhitelist(num);
                                return;
                            }

                            // 发送失败计数
                            int tError = error;
                            // 读取推图数据
                            if (count1 > 0) {
                                // 读取数据
                                List<PriceTagPacket> packets = remove_duplicates(ENROLL_QUEUE, 100, packetList -> packetList.stream().filter(t -> {
                                    if (!redisCacheService.hashSetKey(ENROLL_RECV, t.getTagCode())) {
                                        // 不在名单中转移到重推列表
                                        redisCacheService.rPush(RE_QUEUE, t);
                                        return false;
                                    }
                                    return true;
                                }).collect(Collectors.toList()));

                                if (queues_issued(packets, num, (byte) 0)) {
                                    // 数据推送失败,任务重新入列
                                    packets.forEach(packet -> redisCacheService.rPush(RedisKey.GROUP_SEND_QUEUE + num, packet));
                                    error++;
                                }
                            }

                            // 读取固件升级数据
                            if (count2 > 0) {
                                // 读取数据
                                List<TagUpgrade> upgrades = redisCacheService.lPop(ENROLL_UPGRADE, 3);
                                // TODO 非在册升级任务
                                for (TagUpgrade upgrade : upgrades) {
                                    logger.info("主题：{}  内容:{}", upgrade.sendAddr(), JSON.toJSONString(upgrade, JSONWriter.Feature.NotWriteDefaultValue));
                                    if (!mqttService.send(upgrade.sendAddr(), JSON.toJSONBytes(upgrade, JSONWriter.Feature.NotWriteDefaultValue))) {
                                        error++;
                                    } else {
                                        // 已用过此基站
                                        String EACH_IN = RedisKey.EACH_STATION_IN_PRICE_TAG;
                                        String fwCode = upgrade.getFwCode();
                                        for (PriceTagCode t : upgrade.getTags()) {
                                            priceTagService.lambdaUpdate().set(EptPriceTag::getFwTarget, fwCode).apply("tag_code REGEXP '^(([0-9]{6})|([0-9]{8})){0,1}" + t.getTagCode() + "$'").update();
                                            String KEY = EACH_IN + t.getTagCode() + "_" + upgrade.getPacketSn() + ":" + num;
                                            redisCacheService.setObjectCache(KEY, "Y", 15, TimeUnit.MINUTES);
                                        }
                                    }
                                }
                            }

                            // 读取闪灯任务数据
                            if (count3 > 0) {
                                // 读取数据
                                List<FlashLight> lights = redisCacheService.lPop(ENROLL_LIGHT, 100);

                                lights = lights.stream().filter(t -> {
                                    // 在名单之后转入的任务,存入非在册任务列表
                                    if (!redisCacheService.hashSetKey(ENROLL_RECV, t.getTagCode())) {
                                        redisCacheService.rPush(NOT_ENROLL_LIGHT, t);
                                        return false;
                                    }
                                    return true;
                                }).collect(Collectors.toList());

                                // 已用过此基站
                                String EACH_IN = RedisKey.EACH_STATION_IN_PRICE_TAG;
                                for (FlashLight light : lights) {
                                    // TODO 闪灯任务记录
                                    logger.info("主题：{}  内容:{}", light.sendAddr(), JSON.toJSONString(light, JSONWriter.Feature.NotWriteDefaultValue));
                                    if (!mqttService.send(light.sendAddr(), JSON.toJSONBytes(light))) {
                                        error++;
                                    } else {
                                        String KEY = EACH_IN + light.getTagCode() + "_" + light.getPacketSn() + ":" + num;
                                        redisCacheService.setObjectCache(KEY, "Y", 15, TimeUnit.MINUTES);
                                    }
                                }
                            }

                            if (error - tError > 0) continue;

                            try {
                                TimeUnit.MILLISECONDS.sleep(2000L);
                            } catch (InterruptedException ignored) {
                            }
                            count0 = redisCacheService.countList(RE_QUEUE);
                            count1 = redisCacheService.countList(ENROLL_QUEUE);
                            count2 = redisCacheService.countList(ENROLL_UPGRADE);
                            count3 = redisCacheService.countList(ENROLL_LIGHT);

                            log.info("THREAD: {} => {} , {} => {} , {} => {} , {} => {}", RE_QUEUE, count0, ENROLL_QUEUE, count1, ENROLL_UPGRADE, count2, ENROLL_LIGHT, count3);
                            // 所有任务已完成,终止线程
                            if (count0 == 0 && count1 == 0 && count2 == 0 && count3 == 0) {
                                redisCacheService.deleteObject(ALIVE);
                                log.info("{} PUSH FINISH.", num);
                                return;
                            }
                        }
                    } catch (Exception e) {
                        logger.error("TASK EXCEPTION. {}", num, e);
                        redisCacheService.deleteObject(ALIVE);
                        return;
                    }
                    log.info("{} 未全部下发,循环已终止!", num);
                }, 1, TimeUnit.SECONDS);
            }
        }
    }

    /**
     * @param num 基站编码
     */
    private synchronized void doWhitelist(String num) {
        // 白名单状态标识
        String RECV = RedisKey.GROUP_STATION_WHITE_RECV + num;
        // 已生效白名单
        String ENROLL_RECV = RedisKey.GROUP_STATION_WHITE_ENROLL_RECV + num;
        // 临时名单
        String ENROLL_ACROSS = RedisKey.GROUP_STATION_WHITE_ACROSS + num;

        // 当前基未进入白名单周期
        if (!redisCacheService.hashObject(RECV)) {
            LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(EptPriceTag::getTagCode).apply(" station_id = (select station_id from ept_station where station_num = '" + num + "')");
            // 此基站绑定价签
            Set<Long> whiteSet = priceTagService.list(wrapper).stream().map(t -> StrUtils.subAfterStr(t.getTagCode(), 10)).map(Long::parseLong).filter(t -> t < 4294967295L).collect(Collectors.toSet());

            // 追加名单
            Set<String> objects = redisCacheService.getSetAll(ENROLL_ACROSS);
            if (!objects.isEmpty()) {
                whiteSet.addAll(objects.stream().map(Long::parseLong).filter(t -> t < 4294967295L).collect(Collectors.toSet()));
            }

            // 过滤已下发的价签
            List<GwWhiteList.TagWhite> whites = whiteSet.stream().filter(t -> !redisCacheService.hashSetKey(ENROLL_RECV, String.format("%010d", t))).map(GwWhiteList.TagWhite::new).collect(Collectors.toList());
            if (whites.isEmpty()) {
                log.info("待下发的白名单列表为空. {}", num);
                return;
            }
            GwWhiteList whiteList = new GwWhiteList();
            whiteList.setStationNum(num);
            whiteList.setListTags(whites);
            whiteList.setListLen(whites.size());
            whiteList.setPacketSn(StrUtils.shortId());

            if (!mqttService.sendEx(whiteList.sendAddr(), JSON.toJSONBytes(whiteList, JSONWriter.Feature.NotWriteDefaultValue))) {
                log.error("MQTT 消息推送失败. {}", num);
                return;
            }
            logger.info("[WHITE] 主题：{}  内容:{}", whiteList.sendAddr(), JSON.toJSONString(whiteList));

            // 标记白名单已推送,设置等待基站15s
            redisCacheService.setObjectCache(RECV, "N", 15, TimeUnit.SECONDS);
            // 启动线程检测名单状态
            executorService.schedule(() -> {
                if (!"Y".equals(redisCacheService.getObjectCache(RECV))) {
                    logger.error("未在指定时间内收到基站名单响应,执行切换策略. {}", num);
                    // 组网顺序
                    String belongs = RedisKey.GROUP_STATION_BELONG + num;
                    Set<BelongStation> belongStationSets = redisCacheService.getSetAll(belongs);
                    // 已用过的基站
                    String EACH_IN = RedisKey.EACH_STATION_IN_STATION + num;
                    String nNum = belongStationSets.stream()
                            // 过滤出未下发过的基站
                            .filter(t -> !redisCacheService.hashSetKey(EACH_IN, t.getNum()))
                            // 获取第一个
                            .min(Comparator.comparing(BelongStation::getBelong)).map(BelongStation::getNum).orElse(null);

                    // 非在册下发任务、更新任务、闪灯任务
                    String NOT_ENROLL_QUEUE = RedisKey.GROUP_NOT_ENROLL_QUEUE + num;
                    String NOT_ENROLL_UPGRADE = RedisKey.GROUP_NOT_ENROLL_UPGRADE + num;
                    String NOT_ENROLL_LIGHT = RedisKey.GROUP_NOT_ENROLL_LIGHT + num;
                    // 在册下发任务、更新任务、闪灯任务
                    String ENROLL_QUEUE = RedisKey.GROUP_SEND_QUEUE + num;
                    String ENROLL_UPGRADE = RedisKey.GROUP_SEND_UPGRADE + num;
                    String ENROLL_LIGHT = RedisKey.GROUP_SEND_LIGHT + num;
                    // 超时下发任务
                    String RE_QUEUE = RedisKey.GROUP_RE_SEND_QUEUE + num;

                    // 任务设置超时
                    if (nNum == null) {
                        redisCacheService.popAll(NOT_ENROLL_QUEUE).forEach(t -> queue_timeout(num, (PriceTagPacket) t));
                        redisCacheService.popAll(ENROLL_QUEUE).forEach(t -> queue_timeout(num, (PriceTagPacket) t));
                        redisCacheService.popAll(RE_QUEUE).forEach(t -> queue_timeout(num, (PriceTagPacket) t));
                        return;
                    }

                    redisCacheService.addHashSet(RedisKey.EACH_STATION_IN_STATION + num, nNum);
                    redisCacheService.addHashSet(RedisKey.EACH_STATION_IN_STATION + nNum, nNum);

                    // 新下发任务KEY
                    String KEY_QUEUE = RedisKey.GROUP_SEND_QUEUE + nNum;
                    // 新升级任务KEY
                    String KEY_UPGRADE = RedisKey.GROUP_NOT_ENROLL_UPGRADE + nNum;
                    // 新闪灯任务KEY
                    String KEY_LIGHT = RedisKey.GROUP_SEND_LIGHT + nNum;
                    // 新临时名单
                    String KEY_ACROSS = RedisKey.GROUP_STATION_WHITE_ACROSS + nNum;

                    // 迁移非在册推图任务
                    redisCacheService.popAll(NOT_ENROLL_QUEUE).stream().filter(t1 -> !redisCacheService.hashObject(RedisKey.EACH_STATION_IN_PRICE_TAG + ((PriceTagPacket) t1).getTagCode() + "_" + ((PriceTagPacket) t1).getPacketSn() + ":" + nNum)).forEach(t1 -> {
                        // 临时名单
                        redisCacheService.addHashSet(KEY_ACROSS, ((PriceTagPacket) t1).getTagCode());
                        redisCacheService.rPush(KEY_QUEUE, t1);
                    });
                    // 迁移非在册升级任务
                    redisCacheService.popAll(NOT_ENROLL_UPGRADE).stream().peek(t1 -> ((TagUpgrade) t1).setStationNum(nNum)).forEach(t1 -> {
                        ((TagUpgrade) t1).getTags().forEach(t2 -> {
                            // 临时名单
                            redisCacheService.addHashSet(KEY_ACROSS, t2.getTagCode());
                        });
                        redisCacheService.rPush(KEY_UPGRADE, t1);
                    });
                    // 迁移非在册闪灯任务
                    redisCacheService.popAll(NOT_ENROLL_LIGHT).stream().peek(t1 -> ((FlashLight) t1).setStationNum(nNum)).forEach(t1 -> {
                        // 临时名单
                        redisCacheService.addHashSet(KEY_ACROSS, ((FlashLight) t1).getTagCode());
                        redisCacheService.rPush(KEY_LIGHT, t1);
                    });
                    // 迁移在册任务
                    redisCacheService.popAll(ENROLL_QUEUE).stream().filter(t1 -> !redisCacheService.hashObject(RedisKey.EACH_STATION_IN_PRICE_TAG + ((PriceTagPacket) t1).getTagCode() + "_" + ((PriceTagPacket) t1).getPacketSn() + ":" + nNum)).forEach(t1 -> {
                        // 临时名单
                        redisCacheService.addHashSet(KEY_ACROSS, ((PriceTagPacket) t1).getTagCode());
                        redisCacheService.rPush(KEY_QUEUE, t1);
                    });
                    // 迁移在册升级任务
                    redisCacheService.popAll(ENROLL_UPGRADE).stream().peek(t1 -> ((TagUpgrade) t1).setStationNum(nNum)).forEach(t1 -> {
                        ((TagUpgrade) t1).getTags().forEach(t2 -> {
                            // 临时名单
                            redisCacheService.addHashSet(KEY_ACROSS, t2.getTagCode());
                        });
                        redisCacheService.rPush(KEY_UPGRADE, t1);
                    });
                    // 迁移在册闪灯任务
                    redisCacheService.popAll(ENROLL_LIGHT).stream().peek(t1 -> ((FlashLight) t1).setStationNum(nNum)).forEach(t1 -> {
                        // 临时名单
                        redisCacheService.addHashSet(KEY_ACROSS, ((FlashLight) t1).getTagCode());
                        redisCacheService.rPush(KEY_LIGHT, t1);
                    });
                    doWhitelist(nNum);
                }
            }, 15, TimeUnit.SECONDS);
            return;
        }
        execCacheTask(num);
    }

    @Override
    public void onMessage(@NotNull Message message, byte[] pattern) {
        if (!JSON.isValid(message.toString())) {
            log.error("无效的JSON格式 {}", message);
            return;
        }

        // 订阅频道
        String string = new String(pattern);

        JSONObject t = JSON.parseObject(message.getBody());
        // 基站编号
        String name = t.getString("subscriber");
        // 启动任务线程
        if (RedisKey.GROUP_TASK_RUN.equals(string)) {
            Integer integer = t.getInteger("topic");
            if (integer == 0) {
                // 移除白名单标识
                redisCacheService.deleteObject(RedisKey.GROUP_STATION_WHITE_ENROLL_RECV + name);
                return;
            }
            execCacheTask(name);
            return;
        }

        // 同一组网基站顺序
        String belongs = RedisKey.GROUP_STATION_BELONG + name;
        if (!redisCacheService.hashObject(belongs)) {
            LambdaQueryWrapper<EptStation> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(EptStation::getStationNum, EptStation::getBelongSn).ne(EptStation::getStationNum, name).isNotNull(EptStation::getBelongSn).apply("dept_id = (select dept_id from ept_station where station_num = '" + name + "')");
            Set<String> strings = stationService.list(wrapper).stream().sorted(Comparator.comparing(EptStation::getBelongSn)).map(EptStation::getStationNum).collect(Collectors.toSet());
            short index = 1;
            for (String s : strings) {
                redisCacheService.addHashSet(belongs, new BelongStation(s, index++));
            }
        }

        // 数据KEY值
        String key = string + name;
        if (RedisKey.GROUP_SEND_QUEUE.equals(string) || RedisKey.GROUP_RE_SEND_QUEUE.equals(string)) {
            redisCacheService.rPush(key, t.getObject("topic", PriceTagPacket.class));
        } else if (RedisKey.GROUP_SEND_UPGRADE.equals(string)) {
            redisCacheService.rPush(key, t.getObject("topic", TagUpgrade.class));
        } else {
            redisCacheService.rPush(key, t.getObject("topic", FlashLight.class));
        }
        doWhitelist(name);
    }
}