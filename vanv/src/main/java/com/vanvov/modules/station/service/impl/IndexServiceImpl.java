package com.vanvov.modules.station.service.impl;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.modules.station.mapper.IndexMapper;
import com.vanvov.modules.station.service.IndexService;
import com.vanvov.modules.station.vo.EChartsLineVO;
import com.vanvov.modules.station.vo.StatisticsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @description: 首页统计
 * @author: Mao
 * @create: 2021-10-08 17:09
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class IndexServiceImpl implements IndexService {

    private final IndexMapper indexMapper;

    private final RedisCache redisCache;

    @Override
    public EChartsLineVO statPriceTagChange() {
        DateTime now = DateTime.now();
        List<DateTime> historys = this.get6day(now);
        List<String> datas = new ArrayList<>();
        for (DateTime history : historys) {
            datas.add(this.getCacheStat(history, true));
        }
        datas.add(this.getCacheStat(now, false));

        EChartsLineVO vo = new EChartsLineVO();
        List<String> times = historys.stream().map(x -> DateUtil.formatDate(x)).collect(Collectors.toList());
        times.add(DateUtil.formatDate(now));
        vo.setTimes(times);
        vo.setDatas(datas);
        return vo;
    }

    private String getCacheStat(DateTime time, boolean cache) {
        String val = null;
        String timeStr = null;
        if (cache) {
            timeStr = DateUtil.formatDate(time);
            val = redisCache.getCacheObject(RedisKey.PRICE_TAG_CHANGE + timeStr);
        }
        if (val == null) {
            val = indexMapper.statPriceTagChange(DateUtil.beginOfDay(time), DateUtil.endOfDay(time));
            if (val != null && cache) {
                redisCache.setCacheObject(RedisKey.PRICE_TAG_CHANGE + timeStr, val,
                        8, TimeUnit.DAYS);
            }
        }
        return val;
    }

    private List<DateTime> get6day(DateTime now) {
        List<DateTime> res = new ArrayList<>();
        for (int i=6; i>0; i--) {
            res.add(DateUtil.offsetDay(now, -1 * i));
        }
        return res;
    }

    @Override
    public StatisticsVO statPullList() {
        return indexMapper.statPullList();
    }

    @Override
    public StatisticsVO statPriceTagStatus() {
        return indexMapper.statPriceTagStatus();
    }

    @Override
    public StatisticsVO statStationStatus() {
        return indexMapper.statStationStatus();
    }
}
