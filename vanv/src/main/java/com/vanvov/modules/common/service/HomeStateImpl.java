package com.vanvov.modules.common.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.domain.entity.SysUser;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.service.IEptStoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/3/14
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class HomeStateImpl implements HomeService {
    private final TokenService tokenService;

    private final IEptStoreService storeService;

    private final IEptSendQueueService sendQueueService;

    private final IEptPriceTagService tagService;

    private final IEptStationService stationService;

    private final RedisCache redisCache;

    /**
     * 设置关联的门店
     */
    private <T, R> void settingDept(List<Long> deptList, LambdaQueryWrapper<T> wrapper, SFunction<T, R> column) {
        if (deptList.size() == 0) return;
        if (deptList.size() == 1) {
            wrapper.eq(column, deptList.get(0));
        } else {
            wrapper.in(column, deptList);
        }
    }

    /**
     * 首页统计
     */
    @Override
    public Map<String, Object> homeState() {
        // 当前用户
        SysUser sysUser = tokenService.getLoginUser(ServletUtils.getRequest()).getUser();

        List<Long> deptList = new ArrayList<>();
        if (!sysUser.isAdmin()) {
            if (sysUser.getRoles().stream().anyMatch(t -> "major".equals(t.getRoleKey()))) {
                deptList = storeService.lambdaQuery().select(EptStore::getId).eq(EptStore::getParentId, sysUser.getDeptId()).list().stream().map(EptStore::getId).collect(Collectors.toList());
            }
            deptList.add(sysUser.getDeptId());
            deptList = deptList.stream().distinct().collect(Collectors.toList());
        }

        Map<String, Object> map = new HashMap<>();
        // 下发队列
        LambdaQueryWrapper<EptSendQueue> sendWrapper = new LambdaQueryWrapper<EptSendQueue>().select(EptSendQueue::getStatus).and(wr -> wr.eq(EptSendQueue::getStatus, QueueStatus.UPDATING).or().eq(EptSendQueue::getStatus, QueueStatus.UPDATED).or().eq(EptSendQueue::getStatus, QueueStatus.OVERDUE));
        settingDept(deptList, sendWrapper, EptSendQueue::getDeptId);
        // 所有状态
        Map<QueueStatus, List<EptSendQueue>> mQueue = sendQueueService.list(sendWrapper).stream().collect(Collectors.groupingBy(EptSendQueue::getStatus));
        Map<String, Integer> mQueueValue = new HashMap<>();
        // 待更新
        mQueueValue.put("updating", Optional.ofNullable(mQueue.get(QueueStatus.UPDATING)).map(List::size).orElse(0));
        // 已完成
        mQueueValue.put("updated", Optional.ofNullable(mQueue.get(QueueStatus.UPDATED)).map(List::size).orElse(0));
        // 已超时
        mQueueValue.put("timeout", Optional.ofNullable(mQueue.get(QueueStatus.OVERDUE)).map(List::size).orElse(0));
        map.put("queue", mQueueValue);

        // 价签状态
        LambdaQueryWrapper<EptPriceTag> tagWrapper = new LambdaQueryWrapper<EptPriceTag>().select(EptPriceTag::getStatus);
        settingDept(deptList, tagWrapper, EptPriceTag::getDeptId);
        Map<String, List<EptPriceTag>> mTag = tagService.list(tagWrapper).stream().collect(Collectors.groupingBy(EptPriceTag::getStatus));
        Map<String, Integer> mTagValue = new HashMap<>();
        // 在线
        mTagValue.put("online", Optional.ofNullable(mTag.get(OnlineStatus.ON_LINE.getValue())).map(List::size).orElse(0));
        // 离线
        mTagValue.put("offline", Optional.ofNullable(mTag.get(OnlineStatus.OFF_LINE.getValue())).map(List::size).orElse(0));
        map.put("tag", mTagValue);

        // 基站状态
        LambdaQueryWrapper<EptStation> stWrapper = new LambdaQueryWrapper<EptStation>().select(EptStation::getStatus);
        settingDept(deptList, stWrapper, EptStation::getDeptId);
        Map<String, List<EptStation>> mStation = stationService.list(stWrapper).stream().collect(Collectors.groupingBy(EptStation::getStatus));
        Map<String, Integer> mStationValue = new HashMap<>();
        // 在线
        mStationValue.put("online", Optional.ofNullable(mStation.get(OnlineStatus.ON_LINE.getValue())).map(List::size).orElse(0));
        // 离线
        mStationValue.put("offline", Optional.ofNullable(mStation.get(OnlineStatus.OFF_LINE.getValue())).map(List::size).orElse(0));
        map.put("station", mStationValue);

        Long id = sysUser.getUserId();
        // 变频
        Map<String, String> mHz = new LinkedHashMap<>();
        LocalDate time = LocalDate.now();
        DateTimeFormatter pattern = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        for (int i = 0; i < 7; i++) {
            String format = pattern.format(time.minusDays(6 - i));
            String key = RedisKey.PRICE_TAG_CHANGE + id + format;
            String val = null;
            if (i < 6) {
                val = redisCache.getCacheObject(key);
            }
            if (val == null) {
                LambdaQueryWrapper<EptSendQueue> wrapper = new LambdaQueryWrapper<EptSendQueue>().select(EptSendQueue::getQueueId).eq(EptSendQueue::getStatus, QueueStatus.UPDATED).between(EptSendQueue::getDoneTime, format + " 00:00:00", format + " 23:59:59");
                settingDept(deptList, wrapper, EptSendQueue::getDeptId);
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
            mHz.put(format, val);
        }
        map.put("hz", mHz);
        return map;
    }
}
