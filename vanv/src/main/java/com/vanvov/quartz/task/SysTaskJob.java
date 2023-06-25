package com.vanvov.quartz.task;

import cn.hutool.core.img.ImgUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.common.enums.QueueError;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.utils.DateUtils;
import com.vanvov.common.utils.YmlUtil;
import com.vanvov.common.utils.paint.ImageDrawUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.modules.common.mqtt.topic.GwApi;
import com.vanvov.modules.common.mqtt.topic.TagQueue;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.demo.service.impl.DemoService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.modules.saas.service.IEptSaasMapService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.mqtt.client.MqttService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 定时任务
 * @date 2022/12/15
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component("sysTask")
public class SysTaskJob {
    private final IEptResolutionService resolutionService;
    private final IEptStationService stationService;
    private final IEptPriceTagService tagService;
    private final IEptSaasMapService mapService;
    private final IEptSendQueueService queueService;
    private final RedisCacheService redisCacheService;
    private final MqttService mqttService;
    private final DemoService demoService;
    private final ConcurrentHashMap<String, String> mTagsCode = new ConcurrentHashMap<>();

    private volatile boolean save = true;

    /**
     * @param offline 离线
     * @param retry   重试
     * @param timeout 超时
     */
    public void timer(Integer offline, Integer retry, Integer timeout) {
        // 检测价签离线,默认20分钟
        LocalDateTime safe = LocalDateTime.now().minusMinutes(offline > 0 ? offline : 20);
        // 最后更新时间早于 safe 设置为离线
        tagService.lambdaUpdate().set(EptPriceTag::getStatus, OnlineStatus.OFF_LINE).lt(EptPriceTag::getLastOnlineTime, safe).update();

        // 准备就绪、已发送、更新中
        List<EptSendQueue> queues = queueService.lambdaQuery().select(EptSendQueue::getQueueId, EptSendQueue::getTagCode, EptSendQueue::getDeptId, EptSendQueue::getSendTime, EptSendQueue::getRetryTimes).in(EptSendQueue::getStatus, QueueStatus.READY, QueueStatus.SENDING, QueueStatus.UPDATING).list().stream().filter(Objects::nonNull).collect(Collectors.toList());

        // 重发
        queues.stream().filter(t -> {
            if (QueueStatus.READY.equals(t.getStatus())) return true;
            // 已重发次数
            long retryTimes = Optional.ofNullable(t.getRetryTimes()).orElse(0);
            // 已发出
            LocalDateTime send = LocalDateTime.ofInstant(t.getSendTime().toInstant(), ZoneId.systemDefault());
            // 重发阈值
            LocalDateTime retryTm = send.plusMinutes(retry * (retryTimes + 1));
            // 超时阈值
            LocalDateTime tm = send.plusMinutes(timeout);
            // 当前时间
            LocalDateTime now = LocalDateTime.now();
            // 在重发阈值之后超时阈值之前
            return now.isAfter(retryTm) && now.isBefore(tm);
        }).forEach(t -> {
            TagQueue topic = redisCacheService.getObjectCache(RedisKey.QUEUE_CACHE + t.getQueueId());
            // 缓存已过期,标记为已被删除
            if (topic == null) {
                queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.DELETED).set(EptSendQueue::getErr, QueueError.CACHE_DELETE).eq(EptSendQueue::getQueueId, t.getQueueId()).update();
                return;
            }
            long count = tagService.lambdaQuery().select(EptPriceTag::getTagId).eq(EptPriceTag::getTagCode, t.getTagCode()).eq(EptPriceTag::getDeptId, t.getDeptId()).eq(EptPriceTag::getStatus, OnlineStatus.ON_LINE).count();
            // 重发次数
            int retryTimes = t.getRetryTimes() == null ? 1 : (t.getRetryTimes() + 1);
            // 更新重试次数
            queueService.lambdaUpdate().set(EptSendQueue::getRetryTimes, retryTimes).eq(EptSendQueue::getQueueId, t.getQueueId()).set(count == 0, EptSendQueue::getErr, QueueError.OFFLINE).update();
            // 不在线，直接返回
            if (count == 0) return;
            // 推送主题
            if (mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.WriteMapNullValue))) {
                // 设置状态为更新中
                queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.SENDING).eq(EptSendQueue::getQueueId, t.getQueueId()).update();
                log.info("Job Retry:{} -> 主题：{}  内容:{}", retryTimes, topic.sendAddr(), JSON.toJSONString(topic, SerializerFeature.NotWriteDefaultValue));

                String sn = topic.getTagCode() + "_" + topic.getPacketSn();
                // 价签映射队列
                redisCacheService.setExpireObjectCache(RedisKey.TAG_QUEUE + sn, topic.getQueueId(), 30, TimeUnit.MINUTES);
                // 队列映射价签
                redisCacheService.setExpireObjectCache(RedisKey.QUEUE_TAG + topic.getQueueId(), t.getTagCode(), 30, TimeUnit.MINUTES);
                // 下发次数
                redisCacheService.increment(RedisKey.TAG_COUNT_SVR + topic.getTagCode(), 1, 1);
            } else {
                // 消息发送失败
                queueService.lambdaUpdate().set(EptSendQueue::getErr, QueueError.NOT_SEND).eq(EptSendQueue::getQueueId, t.getQueueId()).update();
                log.error("Job Retry: {} 价签刷新下发失败: {}", retryTimes, topic);
            }
        });

        // 超时处理
        List<EptSendQueue> timeoutList = queues.stream().filter(t -> !QueueStatus.READY.equals(t.getStatus())).filter(t -> {
            // 发送时间
            LocalDateTime send = LocalDateTime.ofInstant(t.getSendTime().toInstant(), ZoneId.systemDefault());
            // 超时阈值
            LocalDateTime tm = send.plusMinutes(timeout);
            // 已超时
            return LocalDateTime.now().isAfter(tm);
        }).map(t -> {
            TagQueue topic = redisCacheService.getObjectCache(RedisKey.QUEUE_CACHE + t.getQueueId());
            if (topic == null) {
                EptSendQueue queue = new EptSendQueue();
                queue.setQueueId(t.getQueueId());
                queue.setStatus(QueueStatus.DELETED);
                log.error("Job TIMEOUT ERROR: {} NO_CACHE", t.getTagCode());
                return queue;
            }
            // 标识超时
            topic.setStatus((byte) 1);
            // 发送超时
            if (mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.WriteMapNullValue))) {
                EptSendQueue queue = new EptSendQueue();
                queue.setQueueId(t.getQueueId());
                queue.setStatus(QueueStatus.OVERDUE);
                log.info("Job TIMEOUT: {} 价签超时下发: {}", topic.getTagCode(), topic);
                return queue;
            }
            // 发送失败
            log.error("Job TIMEOUT ERROR: {} NOT_SEND", topic.getTagCode());
            return null;
        }).filter(Objects::nonNull).collect(Collectors.toList());
        // 批量更新超时
        queueService.updateBatchById(timeoutList);
<<<<<<< HEAD
        // 重新上线
        Map<String, Map<String, Long>> mMap = redisCacheService.getObjectCache(RedisKey.STATION_DELETE);
        if (mMap == null || mMap.size() == 0) return;
        RedisCache redisCache = SpringUtils.getBean(RedisCache.class);
        LocalDateTime now = LocalDateTime.now();
        // 通知基站重新上报
        long sec = now.plusMinutes(3).toEpochSecond(ZoneOffset.of("+8"));
        for (Map.Entry<String, Map<String, Long>> entry : mMap.entrySet()) {
            String string = entry.getKey();
            Map<String, Long> value = entry.getValue();
            Long times = value.get("times");
=======

        RedisCache redisCache = SpringUtils.getBean(RedisCache.class);
        // 重新上线
        Map<String, Map<String, Integer>> mMap = redisCache.getCacheMap(RedisKey.STATION_DELETE);
        if (mMap == null || mMap.size() == 0) return;
        LocalDateTime now = LocalDateTime.now();
        // 通知基站重新上报
        long sec = (now.plusMinutes(3).toEpochSecond(ZoneOffset.of("+8")));
        for (Map.Entry<String, Map<String, Integer>> entry : mMap.entrySet()) {
            String string = entry.getKey();
            Map<String, Integer> value = entry.getValue();

            int times = value.get("times");
>>>>>>> a75cdfcfbd029c66c9ac104d1debea4e8c9bf20d
            // 超过次数,移除出列表
            if (times > 30) {
                log.info("已超过30次，移除出通知列表 {}", string);
                redisCache.deleteMapField(RedisKey.STATION_DELETE, string);
                continue;
            }
            LocalDateTime tm = LocalDateTime.ofEpochSecond(value.get("sec"), 0, ZoneOffset.of("+8"));
            if (tm.isBefore(now)) {
                // 大于5次通知时间延长
<<<<<<< HEAD
                sec = times > 5 ? ((times - 5) * 15 * 60) : sec;

                value.put("sec", sec);
=======
                sec = times > 5 ? (sec + ((times - 5) * 15 * 60)) : sec;

                value.put("sec", (int) sec);
>>>>>>> a75cdfcfbd029c66c9ac104d1debea4e8c9bf20d
                value.put("times", times + 1);
                redisCache.setCacheMapValue(RedisKey.STATION_DELETE, string, value);
                // 下发通知
                GwApi object = new GwApi();
                object.setStationNum(string);
                object.setReqTarget((byte) 0);
                log.info("主题：{}  内容:{} --> {}", object.sendAddr(), JSON.toJSONString(object, SerializerFeature.NotWriteDefaultValue), mqttService.send(object.sendAddr(), JSON.toJSONBytes(object, SerializerFeature.NotWriteDefaultValue)));
            }
        }
    }

    private void task(String key, String num, EptResolution res, Set<String> strings) {
        if (strings.size() == 0) return;

        int width = res.getWidth();
        int height = res.getHeight();
        Integer rotate = res.getToRotate();
        int degree = (rotate == null || rotate == 0) ? 0 : ImageDrawUtils.IMAGE_DEGREE;

        redisCacheService.increment(key, 1, 1);
        int t = redisCacheService.getObjectCache(key);
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();
        g2d.setColor(Color.BLACK);
        g2d.fillRect(0, 0, width, height);
        g2d.setColor(Color.WHITE);
        // 设置渲染字体
        Font font = new Font("微软雅黑", Font.BOLD, 24);
        g2d.setFont(font);
        String format = String.format("第%03d次", t);
        g2d.drawString(format, width / 2 - 50, height / 2 + 10);
        g2d.dispose();
        if (degree != 0) {
            image = (BufferedImage) ImgUtil.rotate(image, degree);
        }
        // 前置URL
        String pre = VanvConfig.getHttpPre();

        BufferedImage cache1 = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_BYTE_BINARY);
        BufferedImage cache2 = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_BYTE_BINARY);
        for (int i = 0; i < image.getWidth(); i++) {
            for (int j = 0; j < image.getHeight(); j++) {
                if (Color.BLACK.getRGB() == image.getRGB(i, j)) {
                    cache1.setRGB(i, j, Color.BLACK.getRGB());
                } else {
                    cache1.setRGB(i, j, Color.WHITE.getRGB());
                }
                cache2.setRGB(i, j, Color.WHITE.getRGB());
            }
        }

        String str = pre + FileUtils.bufferImageToFile(VanvConfig.getTemplateTagPath(), key + "_0", ImageDrawUtils.IMAGE_FORMAT, cache1, VanvConfig.getProfile());
        if (t % 2 == 0) {
            str += "#" + pre + FileUtils.bufferImageToFile(VanvConfig.getTemplateTagPath(), key + "_1", ImageDrawUtils.IMAGE_FORMAT, cache2, VanvConfig.getProfile());
        } else {
            str = pre + FileUtils.bufferImageToFile(VanvConfig.getTemplateTagPath(), key + "_1", ImageDrawUtils.IMAGE_FORMAT, cache2, VanvConfig.getProfile()) + "#" + str;
        }

        TagQueue topic;
        for (String s : strings) {

            topic = new TagQueue(s);
            topic.setQueueId(StrUtils.snowStr());
            topic.setPacketSn(StrUtils.shortId());
            topic.setImageStr(str);
            topic.setStatus((byte) 0);
            topic.setStationNum(num);

            if (mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.WriteMapNullValue))) {
                log.info("[FUNC] 主题：{}  内容:{}", topic.sendAddr(), JSON.toJSONString(topic, SerializerFeature.NotWriteDefaultValue));
                // 记录价签CODE
                String tagCode = topic.getTagCode();
                if (!mTagsCode.containsKey(tagCode)) {
                    redisCacheService.setHashSet(RedisKey.TAG_SET, tagCode);
                    mTagsCode.put(tagCode, DateUtils.dateTime());
                    log.debug("[FUNC] 价签:{} 下发次数加入redis统计", tagCode);
                }
                String sn = tagCode + "_" + topic.getPacketSn();
                // 价签映射队列
                redisCacheService.setExpireObjectCache(RedisKey.TAG_QUEUE + sn, topic.getQueueId(), 30, TimeUnit.MINUTES);
                // 队列映射价签
                redisCacheService.setExpireObjectCache(RedisKey.QUEUE_TAG + topic.getQueueId(), s, 30, TimeUnit.MINUTES);
                // 下发次数
                redisCacheService.increment(RedisKey.TAG_COUNT_SVR + topic.getTagCode(), 1, 1);
                // 最后下发时间
                redisCacheService.setHashMap(RedisKey.TAG_COUNT_SVR_TM, tagCode, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            } else {
                log.error("[FUNC] 价签刷新下发失败 {}", topic);
            }
        }
    }

    public void func(String num) {
        String prefix = YmlUtil.getPrefix();
        if (!"epts:prod:".equals(prefix)) return;

        Long id = stationService.lambdaQuery().select(EptStation::getStationId).eq(EptStation::getStationNum, num).oneOpt().map(EptStation::getStationId).orElse(null);
        if (id == null) return;
        // 按尺寸分组
        for (Map.Entry<Long, List<EptPriceTag>> entry : tagService.lambdaQuery().select(EptPriceTag::getTagCode, EptPriceTag::getResolutionId).eq(EptPriceTag::getStationId, id).eq(EptPriceTag::getStatus, OnlineStatus.ON_LINE).list().stream().collect(Collectors.groupingBy(EptPriceTag::getResolutionId)).entrySet()) {
            Long rid = entry.getKey();
            EptResolution r = resolutionService.lambdaQuery().select(EptResolution::getWidth, EptResolution::getHeight, EptResolution::getToRotate).eq(EptResolution::getResolutionId, rid).one();
            Set<String> strings = entry.getValue().stream().map(EptPriceTag::getTagCode).collect(Collectors.toSet());
            task("FUNC_D5E7D1A9BBE1_" + rid, num, r, strings);
        }
    }

    public void t_func(Long id, String num) {
        String prefix = YmlUtil.getPrefix();
        if (!"epts:test:".equals(prefix)) return;

        LocalDateTime now = LocalDateTime.now();
        if (save && now.getHour() == 0) {
            // 存储到磁盘
            byte[] redis = demoService.redis();
            if (redis.length > 0) {
                FileUtils.writeFile(VanvConfig.getDownloadPath(), now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")), "txt", redis);
            }
            save = false;
        } else if (now.getHour() == 1) {
            save = true;
        }
        EptResolution res = resolutionService.lambdaQuery().select(EptResolution::getWidth, EptResolution::getHeight, EptResolution::getToRotate).eq(EptResolution::getResolutionId, id).one();
        // 读取名单
        Set<String> whitelist = redisCacheService.getObjectCache(RedisKey.TAG_LIST);
        if (whitelist == null) {
            whitelist = new HashSet<>();
        }
        Set<String> strings = new HashSet<>();
        List<String> list = tagService.lambdaQuery().select(EptPriceTag::getTagCode).eq(EptPriceTag::getResolutionId, id).eq(EptPriceTag::getStatus, OnlineStatus.ON_LINE).list().stream().map(EptPriceTag::getTagCode).collect(Collectors.toList());
        for (String s : list) {
            if (whitelist.contains(s)) {
                continue;
            }
            strings.add(s);
        }

        task("FUNC_D5E7D1A9BBE1", num, res, strings);
    }

    /**
     * 定时消息重推
     */
    public void notice() {
        mapService.noticeRetry();
    }
}