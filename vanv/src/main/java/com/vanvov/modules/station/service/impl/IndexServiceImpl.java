package com.vanvov.modules.station.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.station.service.IndexService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @description: 首页统计
 * @author: Mao
 * @create: 2021-10-08 17:09
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class IndexServiceImpl implements IndexService {
    private final IEptSendQueueService sendQueueService;

    private final IEptPriceTagService tagService;

    private final IEptStationService stationService;

    private final RedisCache redisCache;

    /**
     * 价签跳频
     */
    @Override
    public Map<String, List<String>> statPriceTagChange() {
        LocalDate time = LocalDate.now();
        List<String> times = new ArrayList<>();
        List<String> dataList = new ArrayList<>();
        DateTimeFormatter pattern = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        for (int i = 0; i < 7; i++) {
            String format = pattern.format(time.minusDays(6 - i));
            String key = RedisKey.PRICE_TAG_CHANGE + format;
            String val = null;
            if (i < 6) {
                val = redisCache.getCacheObject(key);
            }
            if (val == null) {
                LambdaQueryWrapper<EptSendQueue> wrapper = new LambdaQueryWrapper<EptSendQueue>().select(EptSendQueue::getQueueId);
                wrapper.eq(EptSendQueue::getStatus, QueueStatus.UPDATED.getValue()).between(EptSendQueue::getDoneTime, format + " 00:00:00", format + " 23:59:59");
                List<EptSendQueue> list = sendQueueService.list(wrapper);
                if (list == null || list.size() == 0) {
                    val = "0";
                } else {
                    val = String.valueOf(list.size());
                }
                if (i < 6) {
                    redisCache.setCacheObject(key, val, 8, TimeUnit.DAYS);
                }
            }
            times.add(format);
            dataList.add(val);
        }
        Map<String, List<String>> vo = new HashMap<>();
        vo.put("times", times);
        vo.put("datas", dataList);
        return vo;
    }

    /**
     * 下发队列统计
     */
    @Override
    public Map<String, Long> statPullList() {
        LambdaQueryWrapper<EptSendQueue> wrapper = new LambdaQueryWrapper<EptSendQueue>().select(EptSendQueue::getStatus);
        List<EptSendQueue> list = sendQueueService.list(wrapper);
        Map<String, Long> vo = new HashMap<>();
        if (list == null || list.size() == 0) {
            vo.put("v1", 0L);
            vo.put("v2", 0L);
            vo.put("v3", 0L);
            return vo;
        }
        vo.put("v1", list.stream().filter(t -> "1".equals(t.getStatus())).count());
        vo.put("v2", list.stream().filter(t -> "3".equals(t.getStatus())).count());
        vo.put("v3", list.stream().filter(t -> "4".equals(t.getStatus())).count());
        return vo;
    }

    /**
     * 价签状态统计
     */
    @Override
    public Map<String, Long> statPriceTagStatus() {
        LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<EptPriceTag>().select(EptPriceTag::getStatus);
        List<EptPriceTag> list = tagService.list(wrapper);
        Map<String, Long> vo = new HashMap<>();
        if (list == null || list.size() == 0) {
            vo.put("v1", 0L);
            vo.put("v2", 0L);
            return vo;
        }
        vo.put("v1", list.stream().filter(t -> "0".equals(t.getStatus())).count());
        vo.put("v2", list.stream().filter(t -> "1".equals(t.getStatus())).count());
        return vo;
    }

    @Override
    public Map<String, Long> statStationStatus() {
        LambdaQueryWrapper<EptStation> wrapper = new LambdaQueryWrapper<EptStation>().select(EptStation::getStatus);
        List<EptStation> list = stationService.list(wrapper);

        Map<String, Long> vo = new HashMap<>();
        if (list == null || list.size() == 0) {
            vo.put("v1", 0L);
            vo.put("v2", 0L);
            return vo;
        }
        vo.put("v1", list.stream().filter(t -> "0".equals(t.getStatus())).count());
        vo.put("v2", list.stream().filter(t -> "1".equals(t.getStatus())).count());
        return vo;
    }
}
