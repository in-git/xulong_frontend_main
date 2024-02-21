package com.vanvov.modules.station.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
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
import com.vanvov.modules.common.mqtt.topic.gateway.GwApi;
import com.vanvov.modules.common.utils.RefUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.mapper.EptStationMapper;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.station.vo.EptStationVo;
import com.vanvov.mqtt.client.MqttService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 基站业务层处理
 * @date 2022-12-23
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class EptStationServiceImpl extends ServiceImpl<EptStationMapper, EptStation> implements IEptStationService {
    private final RedisCache redisCache;

    private final MqttService mqttService;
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
        Map<String, MQStationInfo> map = redisCache.getCacheMap(RedisKey.JSON_STATION_NEWS);
        if (map == null || map.isEmpty()) return new ArrayList<>();
        return new ArrayList<>(map.values());
    }

    /**
     * @param num    基站编号
     * @param status 状态
     */
    @Override
    public void listen(String num, OnlineStatus status, Consumer<Boolean> func) {
        synchronized (EptStationServiceImpl.class) {
            if (keys.contains(num)) return;
            keys.add(num);
        }
        if (lambdaQuery().eq(EptStation::getStationNum, num).count() > 0) {
            LambdaUpdateWrapper<EptStation> wrapper = new LambdaUpdateWrapper<>();
            wrapper.set(EptStation::getStatus, status).eq(EptStation::getStationNum, num).eq(EptStation::getStatus, OnlineStatus.ON_LINE.equals(status) ? OnlineStatus.OFF_LINE : OnlineStatus.ON_LINE);

            func.accept(update(wrapper));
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

    @Override
    public void initMqttResp() {
        // 通知基站上报消息
        LambdaQueryWrapper<EptStation> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptStation::getStationNum, EptStation::getBelongSn).isNotNull(EptStation::getStationNum);
        List<EptStation> list = baseMapper.selectList(wrapper);
        if (list == null || list.isEmpty()) return;
        for (EptStation t : list) {
            mqttResp(t.getStationNum(), t.getBelongSn());
        }
    }

    @Override
    public void mqttResp(String stationNum, Byte belong) {
        GwApi topic = new GwApi();
        topic.setStationNum(stationNum);
        topic.setBelongSn(belong);
        topic.setReqTarget((byte) 0);
        log.info("[INIT] 主题：{}  内容:{}", topic.sendAddr(), JSON.toJSONString(topic, JSONWriter.Feature.NotWriteDefaultValue));
        mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, JSONWriter.Feature.NotWriteDefaultValue));
    }

    @Override
    public void removed(List<EptStation> list) {
        // 添加到待添加基站列表
        list.stream().filter(t -> "0".equals(t.getStatus())).map(t -> {
            MQStationInfo info = new MQStationInfo();
            info.setStationNum(t.getStationNum());
            info.setStationIp(t.getStationIp());
            info.setMac(t.getMac());
            info.setVersion(t.getFwVersion());
            info.setTime(new Date());
            return info;
        }).forEach(t -> redisCache.setCacheMapValue(RedisKey.JSON_STATION_NEWS, t.getStationNum(), t));

        // 离线的重新通知基站重新上报
        final long sec = LocalDateTime.now().plusMinutes(3).toEpochSecond(ZoneOffset.of("+8"));
        list.stream().filter(t -> "1".equals(t.getStatus())).forEach(t -> {
            Map<String, Long> map = new HashMap<>();
            // 下次重发时间
            map.put("sec", sec);
            map.put("times", 0L);
            // 已删除列表中
            redisCache.setCacheMapValue(RedisKey.JSON_STATION_DELETE, t.getStationNum(), map);
            GwApi object = new GwApi();
            object.setStationNum(t.getStationNum());
            // 未入网状态
            object.setBelongSn((byte) 0);
            object.setReqTarget((byte) 0);
            log.info("主题：{}  内容:{} --> {}", object.sendAddr(), JSON.toJSONString(object, JSONWriter.Feature.NotWriteDefaultValue), mqttService.send(object.sendAddr(), JSON.toJSONBytes(object, JSONWriter.Feature.NotWriteDefaultValue)));
        });
    }

    @Override
    public void belongNetwork(Long deptId) {
        if (deptId == null) return;
        // 当前门店所有基站
        LambdaQueryWrapper<EptStation> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptStation::getStationNum, EptStation::getBelongSn, EptStation::getFwVersion).eq(EptStation::getDeptId, deptId).isNotNull(EptStation::getFwVersion);
        List<EptStation> stations = baseMapper.selectList(wrapper);
        if (stations == null || stations.isEmpty()) return;
        // 提取基站固件版本号
        final Pattern compile = Pattern.compile("(?<=Gw:)(\\d+[.]?)+");
        final Long GW = StrUtils.version2integer("1.3.0");
        // 组网基站列表
        List<EptStation> stationList = stations.stream().filter(t -> StrUtils.isNotEmpty(t.getFwVersion())).peek(t -> {
            Matcher matcher = compile.matcher(t.getFwVersion());
            if (matcher.find()) {
                t.setFwVersion(matcher.group());
            } else {
                t.setFwVersion("1.0.0");
            }
        }).filter(t -> StrUtils.version2integer(t.getFwVersion()) >= GW).collect(Collectors.toList());
        if (stationList.isEmpty()) return;
        // 已占用序号列表
        Set<Byte> bytes = stationList.stream().map(EptStation::getBelongSn).filter(Objects::nonNull).collect(Collectors.toSet());
        // 已全部分配序号
        if (stationList.size() == bytes.size()) {
            return;
        }
        // 均未分配序号
        if (bytes.isEmpty()) {
            byte num = 1;
            for (EptStation t : stationList) {
                LambdaUpdateWrapper<EptStation> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.set(EptStation::getBelongSn, num).eq(EptStation::getStationNum, t.getStationNum());
                // 分配序号
                if (baseMapper.update(updateWrapper) > 0) {
                    mqttResp(t.getStationNum(), num);
                    num++;
                }
            }
            return;
        }
        // 部分分配序号
        int max = stationList.size();
        byte num = 1;
        for (EptStation t : stationList) {
            if (t.getBelongSn() == null) {
                while (bytes.contains(num) || num > max) {
                    bytes.add(num++);
                }
                LambdaUpdateWrapper<EptStation> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.set(EptStation::getBelongSn, num).eq(EptStation::getStationNum, t.getStationNum());
                // 分配序号
                if (baseMapper.update(updateWrapper) > 0) {
                    mqttResp(t.getStationNum(), num);
                }
            }
        }
    }

    @Override
    public boolean isNewProto(String num) {
        LambdaQueryWrapper<EptStation> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptStation::getFwVersion).eq(EptStation::getStationNum, num);
        // 基站版本号
        String gw = getOneOpt(wrapper).map(t1 -> {
            Matcher tMatcher = Pattern.compile("(?<=Gw:)(\\d+[.]?)+").matcher(t1.getFwVersion());
            if (tMatcher.find()) {
                return tMatcher.group();
            }
            return "1.0.0";
        }).orElse("1.0.0");

        return StrUtils.version2integer(gw) >= StrUtils.version2integer("1.3.0");
    }

}