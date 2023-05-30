package com.vanvov.modules.station.service.impl;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.mqtt.domain.MQStationInfo;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.mapper.EptStationMapper;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.station.vo.EptStationVo;
import com.vanvov.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;

/**
 * @author vanv
 * @version 1.0
 * @description 基站业务层处理
 * @date 2022-12-23
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class EptStationServiceImpl extends ServiceImpl<EptStationMapper, EptStation> implements IEptStationService {
    private final RedisCache redisCache;
    private final ISysConfigService sysConfigService;
    private final HashSet<String> keys = new HashSet<>();

    /**
     * 基站 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue(scope = true)
    @Override
    public IPage<EptStationVo> mListPage(EptStationVo vo) {
        IPage<EptStationVo> page = new Page<>();
        if (vo == null) {
            vo = new EptStationVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptStationVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @GenParamValue(scope = true)
    @Override
    public List<EptStationVo> mList(EptStationVo vo) {
        if (vo == null) new EptStationVo();
        List<EptStationVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    @Override
    public List<MQStationInfo> listNews() {
        Map<String, MQStationInfo> map = redisCache.getCacheMap(RedisKey.STATION_NEWS);

        if (map == null || map.size() == 0) return new ArrayList<>();

        int minute = 5;
        String validMinute = sysConfigService.selectConfigByKey("stationValidMinute");
        if (Pattern.compile("[0-9]+").matcher(validMinute).matches()) {
            minute = Integer.parseInt(validMinute);
        }
        List<MQStationInfo> list = new ArrayList<>();
        Date now = new Date();
        for (MQStationInfo value : map.values()) {
            if (DateUtil.between(value.getTime(), now, DateUnit.MINUTE) < minute) {
                list.add(value);
            } else {
                redisCache.deleteMapField(RedisKey.STATION_NEWS, value.getStationNum());
            }
        }
        return list;
    }

    /**
     * @param num    基站编号
     * @param status 状态
     */
    @Override
    public void listen(String num, OnlineStatus status) {
        synchronized (EptStationServiceImpl.class) {
            if (keys.contains(num)) return;
            keys.add(num);
        }
        if (lambdaQuery().eq(EptStation::getStationNum, num).count() > 0) {
            lambdaUpdate().set(EptStation::getStatus, status).eq(EptStation::getStationNum, num).update();
        }
        keys.remove(num);
    }
}
