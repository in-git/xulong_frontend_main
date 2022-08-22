package com.vanvov.modules.station.service.impl;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.page.TableDataInfo;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.common.utils.PageUtils;
import com.vanvov.modules.station.bo.EptStationQueryBo;
import com.vanvov.modules.station.bo.StationInfo;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.mapper.EptStationMapper;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.station.vo.EptStationVo;
import com.vanvov.system.service.ISysConfigService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 基站管理Service业务层处理
 *
 * @author vanv
 * @date 2021-10-08
 */
@Service
public class EptStationServiceImpl extends ServiceImpl<EptStationMapper, EptStation> implements IEptStationService {

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private ISysConfigService sysConfigService;

    @Override
    public TableDataInfo<EptStationVo> queryPageList(EptStationQueryBo bo) {
        Page<EptStationVo> result = this.baseMapper.listPage(PageUtils.buildPage(), bo);
        return PageUtils.buildDataInfo(result);
    }

    @Override
    public List<EptStationVo> queryList(EptStationQueryBo bo) {
        Page<EptStationVo> result = this.baseMapper.listPage(PageUtils.buildExcelPage(), bo);
        return result.getRecords();
    }

    @Override
    public List<StationInfo> listNews() {
        List<StationInfo> all = new ArrayList<>();
        Map<String, StationInfo> cacheMap = redisCache.getCacheMap(RedisKey.STATION_NEWS);
        if (cacheMap != null) {
            DateTime now = DateTime.now();
            int minute = 5;
            String validMinute = sysConfigService.selectConfigByKey("stationValidMinute");
            if (StringUtils.isNotBlank(validMinute)) {
                try {
                    minute = Integer.parseInt(validMinute);
                } catch (NumberFormatException e) {
                    log.error("基站有效分钟数配置非整数错误");
                }
            }
            for (StationInfo info : cacheMap.values()) {
                if (DateUtil.between(info.getTime(), now, DateUnit.MINUTE) < minute) {
                    all.add(info);
                } else {
                    redisCache.deleteMapField(RedisKey.STATION_NEWS, info.getStationNum());
                }
            }
        }
        return all;
    }

}
