package com.vanvov.modules.station.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.mqtt.domain.MQStationInfo;
import com.vanvov.modules.common.utils.RefUtils;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.mapper.EptStationMapper;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.station.vo.EptStationVo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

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
    private final HashSet<String> keys = new HashSet<>();

    /**
     * 基站 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue(children = true)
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
    @GenParamValue(children = true)
    @Override
    public List<EptStationVo> mList(EptStationVo vo) {
        if (vo == null) new EptStationVo();
        List<EptStationVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    @Override
    public List<MQStationInfo> listNews() {
        Map<String, MQStationInfo> map = redisCache.getCacheMap(RedisKey.STATION_NEWS);
        if (map == null || map.isEmpty()) return new ArrayList<>();
        return new ArrayList<>(map.values());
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

    /**
     * @param to           目标
     * @param serializable 数据
     */
    @Override
    public int refModify(Long to, Long[] serializable) {
        if (serializable == null) return 0;
        if (RefUtils.refObject(this, EptStation::getDeptId, to, EptStation::getStationId, serializable, true)) {
            // 解除价签绑定
            RefUtils.refObject(SpringUtils.getBean(IEptPriceTagService.class), EptPriceTag::getStationId, serializable);
            return serializable.length;
        }
        return 0;
    }

    /**
     * @param from 数据来源
     * @param to   目标
     */
    @Override
    public int refModify(Long from, Long to) {
        LambdaQueryWrapper<EptStation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptStation::getDeptId, from);
        return refModify(to, list(wrapper).stream().map(EptStation::getStationId).toArray(Long[]::new));
    }

    /**
     * @param serializable 转入价签
     */
    @Override
    public int recover(Long[] serializable) {
        LoginUser loginUser = SpringUtils.getBean(TokenService.class).getLoginUser(ServletUtils.getRequest());
        Long deptId = loginUser.getUser().getDeptId();
        return refModify(deptId, serializable);
    }

    /**
     * @param from 转出门店ID
     */
    @Override
    public int recover(Long from) {
        LambdaQueryWrapper<EptStation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptStation::getStationId, from);
        return recover(list(wrapper).stream().map(EptStation::getStationId).toArray(Long[]::new));
    }
}
