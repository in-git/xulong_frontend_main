package com.vanvov.modules.sendqueue.redis;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.modules.common.mqtt.topic.hardware.PriceTagPacket;
import com.vanvov.modules.common.mqtt.topic.hardware.PriceTagQueues;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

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
    private final IEptSendQueueService sendQueueService;

    private final RedisCacheService redisCacheService;

    private final ScheduledExecutorService executorService;

    @Override
    public void onMessage(@NotNull Message message, byte[] pattern) {
        if (!JSON.isValid(message.toString())) {
            log.error("无效的JSON格式 {}", message);
            return;
        }
        JSONObject t = JSON.parseObject(message.getBody());
        // 订阅
        String name = t.getString("subscriber");
        // 数据KEY值
        String key = "GROUP_SEND_NAME_" + name;
        // 缓存队列
        redisCacheService.rPush(key, t.getObject("topic", PriceTagPacket.class));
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
                        // 读取数据
                        List<PriceTagPacket> tags = redisCacheService.lPop(key, 100);
                        if (!tags.isEmpty()) {
                            // 构建批量下发数据
                            PriceTagQueues queue = new PriceTagQueues();
                            // 任务ID
                            queue.setQueueId("" + StrUtils.snowId());
                            // 下发价签
                            queue.setTags(tags);
                            // 图片资源前缀
                            queue.setImageStr(preURL);
                            // 基站编号
                            queue.setStationNum(name);
                            // 发送标识
                            queue.setStatus((byte) 0);
                            // 重新进入队列
                            if (!sendQueueService.issued(queue)) {
                                redisCacheService.rPush(key, tags);
                                error++;
                            }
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
