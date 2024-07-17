package com.vanvov.modules.station.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.domain.BelongStation;
import com.vanvov.modules.common.mqtt.domain.MQStationInfo;
import com.vanvov.modules.common.mqtt.topic.gateway.GwApi;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.common.utils.EasyExcelUtils;
import com.vanvov.modules.common.utils.RefUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.common.vo.DomainShift;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.mapper.EptStationMapper;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.station.vo.EptStationVo;
import com.vanvov.modules.store.service.IEptStoreService;
import com.vanvov.mqtt.client.MqttService;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.concurrent.TimeUnit;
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
    private final TokenService tokenService;

    private final RedisCacheService redisCacheService;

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
        Map<String, MQStationInfo> map = redisCacheService.getHashAll(RedisKey.JSON_STATION_NEWS);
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
        LambdaQueryWrapper<EptStation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EptStation::getStationNum, num);
        EptStation one = baseMapper.selectOne(queryWrapper);
        if (one != null) {
            LambdaUpdateWrapper<EptStation> wrapper = new LambdaUpdateWrapper<>();
            wrapper.set(EptStation::getStatus, status).eq(EptStation::getStationNum, num).eq(EptStation::getStatus, OnlineStatus.ON_LINE.equals(status) ? OnlineStatus.OFF_LINE : OnlineStatus.ON_LINE);

            func.accept(update(wrapper));

            if (OnlineStatus.ON_LINE.equals(status) && one.getBelongSn() != null) {
                mqttResp(num, one.getBelongSn());
            }
        }
        // 标记基站状态
        redisCacheService.setObjectCache(RedisKey.GROUP_STATION_STATE + num, status.getValue(), 30, TimeUnit.MINUTES);
        keys.remove(num);
    }

    /**
     * @param to           目标
     * @param serializable 数据
     */
    @Override
    public int refModify(Long to, Long[] serializable) {
        if (serializable == null) return 0;
        if (RefUtils.refObject(this, EptStation::getDeptId, to, EptStation::getStationId, serializable, true, EptStation::getBelongSn)) {
            // 解除价签绑定
            RefUtils.refObject(SpringUtils.getBean(IEptPriceTagService.class), EptPriceTag::getStationId, serializable);
            // 清除组编号
            LambdaUpdateWrapper<EptStation> wrapper = new LambdaUpdateWrapper<>();
            wrapper.set(EptStation::getBelongSn, null)
                    .eq(serializable.length == 1, EptStation::getStationId, serializable[0])
                    .in(serializable.length > 1, EptStation::getStationId, Arrays.asList(serializable));
            baseMapper.update(wrapper);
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

    /**
     * 入库
     *
     * @param bytes 字节流
     */
    @SneakyThrows
    @Override
    public Object warehouse(byte[] bytes, LoginUser user) {
        if (!user.hasAnyRole("admin", "common", "manager")) {
            throw new CustomI18nException("user.access.denied");
        }
        List<Map<String, String>> list = EasyExcelUtils.parseExcel(bytes);
        Locale locale = tokenService.getBrowseLocale();
        final String num = MessageUtils.message(locale, "poi.head.station.num");
        // 待入库基站
        List<String> strings = list.stream().map(t -> t.get(num)).collect(Collectors.toList());
        // 已存在基站
        List<String> stations = lambdaQuery().select(EptStation::getStationNum).isNotNull(EptStation::getStationNum).list().stream().map(t -> t.getStationNum().strip()).collect(Collectors.toList());

        int index = 2, exists = 0;
        List<JSONObject> objects = new ArrayList<>();
        List<EptStation> stationList = new ArrayList<>();
        for (String string : strings) {
            JSONObject object = new JSONObject();
            object.put("index", index++);
            if (stations.contains(string)) {
                exists++;
                object.put("name", string);
                object.put("msg", MessageUtils.message(locale, "shift.num.exists"));
                objects.add(object);
                continue;
            }
            EptStation station = new EptStation();
            // 基站编号
            station.setStationNum(string);
            // 基站名称
            station.setStationName(string);
            // 基站状态
            station.setStatus(OnlineStatus.OFF_LINE.getValue());
            // 门店ID
            station.setDeptId(0L);
            // 清除Redis缓存
            Object value = redisCacheService.getHash(RedisKey.JSON_STATION_NEWS, string);
            if (value != null) {
                station.setMac(((MQStationInfo) value).getVersion());
                station.setStationIp(((MQStationInfo) value).getStationIp());
                station.setFwVersion(((MQStationInfo) value).getVersion());
                redisCacheService.deleteHash(RedisKey.JSON_STATION_NEWS, string);
            }
            stationList.add(station);
        }
        int sum = 0;
        if (!stationList.isEmpty() && saveBatch(stationList)) {
            sum += stationList.size();
        }

        JSONObject jo = new JSONObject();
        jo.put("sum", strings.size());
        jo.put("suc", sum);
        jo.put("exists", exists);
        jo.put("tips", objects);

        return jo;
    }

    /**
     * 转移
     *
     * @param bytes 字节流
     */
    @SneakyThrows
    @Override
    public Object shift(byte[] bytes, LoginUser user) {
        List<Map<String, String>> list = EasyExcelUtils.parseExcel(bytes);
        if (list.isEmpty()) {
            throw new CustomI18nException("poi.read.invalid");
        }
        // 表格数据转换
        Locale locale = tokenService.getBrowseLocale();
        final String num = MessageUtils.message(locale, "poi.head.station.num");
        final String no = MessageUtils.message(locale, "poi.head.store.no");

        List<DomainShift> maps = list.stream().map(t -> {
            String tagCode = t.get(num);
            String No = t.get(no);

            DomainShift tag = new DomainShift();
            tag.setTagCode(tagCode);
            tag.setStoreNo(No);
            return tag;
        })/*.filter(t -> StringUtils.isNotBlank(t.getTagCode())).filter(t -> StringUtils.isNotBlank(t.getStoreNo()))*/.collect(Collectors.toList());

        // 管理员类型
        final boolean hasAnyRole = user.hasAnyRole("admin", "common", "manager");
        // 允许操作的门店
        Map<String, Long> parents = SpringUtils.getBean(IEptStoreService.class).parents(user);
        Map<Long, String> tParents = parents.entrySet().stream().collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey, (v1, v2) -> v1));
        // 基站ID
        List<EptStation> stationList = lambdaQuery().select(EptStation::getStationId, EptStation::getStationNum, EptStation::getDeptId).in(EptStation::getStationNum, maps.stream().map(DomainShift::getTagCode).filter(StringUtils::isNotBlank).collect(Collectors.toSet())).list();
        Map<String, Long> tMap = stationList.stream().collect(Collectors.toMap(EptStation::getStationNum, EptStation::getStationId, (v1, v2) -> v1));
        // 基站归属
        Map<String, String> tDept = stationList.stream().collect(Collectors.toMap(EptStation::getStationNum, t -> {
            // 入库状态
            if (t.getDeptId() == null) return "Y";
            String string = tParents.get(t.getDeptId());
            return string == null ? (hasAnyRole ? "Y" : "") : string;
        }, (v1, v2) -> v1));

        // 转移列表
        Map<Long, List<Long>> shift = new HashMap<>();

        // 源门店
        Set<Long> source = new HashSet<>();

        int index = 2, unAuths = 0, unknown = 0;
        List<JSONObject> objects = new ArrayList<>();

        for (DomainShift t : maps) {
            JSONObject object = new JSONObject();
            object.put("index", index++);

            if (StringUtils.isBlank(t.getStoreNo())) {
                if (!hasAnyRole) {
                    object.put("msg", MessageUtils.message(locale, "shift.storeNo.null"));
                    objects.add(object);
                    continue;
                }
                // 设置为入库
                t.setStoreNo("Y");
            }

            if (StringUtils.isBlank(t.getTagCode())) {
                object.put("msg", MessageUtils.message(locale, "shift.num.null"));
                objects.add(object);
                continue;
            }
            // 有效基站判断
            if (!tMap.containsKey(t.getTagCode())) {
                unknown++;
                object.put("name", t.getTagCode());
                object.put("msg", MessageUtils.message(locale, "shift.num.unknown"));
                objects.add(object);
                continue;
            }
            // 转入目标权限判断
            if (!parents.containsKey(t.getStoreNo())) {
                unAuths++;
                object.put("name", t.getStoreNo());
                object.put("msg", MessageUtils.message(locale, "shift.no.permission"));
                objects.add(object);
                continue;
            }
            // 转出目标权限判断
            String string = tDept.get(t.getTagCode());
            if (!parents.containsKey(string)) {
                unAuths++;
                object.put("name", t.getTagCode());
                object.put("msg", MessageUtils.message(locale, "shift.no.permission"));
                objects.add(object);
                continue;
            }

            // 当前基站所在门店ID
            Long id = parents.get(t.getStoreNo());
            List<Long> groups = shift.containsKey(id) ? shift.get(id) : new ArrayList<>();

            groups.add(tMap.get(t.getTagCode()));
            shift.put(id, groups);

            source.add(parents.get(string));
        }

        int sum = 0;
        // 执行迁移操作
        for (Map.Entry<Long, List<Long>> entry : shift.entrySet()) {
            sum += refModify(entry.getKey(), entry.getValue().toArray(Long[]::new));
            // 重建组网
            belongNetwork(entry.getKey());
            // 重建组网缓存
            belongNetworkCache(entry.getKey());
        }
        // 重建源门店组网缓存
        for (Long id : source) {
            belongNetworkCache(id);
        }

        JSONObject jo = new JSONObject();
        jo.put("sum", maps.size());
        jo.put("suc", sum);
        jo.put("unknown", unknown);
        jo.put("unAuths", unAuths);
        jo.put("tips", objects);

        return jo;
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
        }).forEach(t -> redisCacheService.addHash(RedisKey.JSON_STATION_NEWS, t.getStationNum(), t));

        // 离线的重新通知基站重新上报
        final long sec = LocalDateTime.now().plusMinutes(3).toEpochSecond(ZoneOffset.of("+8"));
        list.stream().filter(t -> "1".equals(t.getStatus())).forEach(t -> {
            Map<String, Long> map = new HashMap<>();
            // 下次重发时间
            map.put("sec", sec);
            map.put("times", 0L);
            // 已删除列表中
            redisCacheService.addHash(RedisKey.JSON_STATION_DELETE, t.getStationNum(), map);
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

        byte index = 1;
        for (EptStation t : stationList) {
            if (t.getBelongSn() == null) {
                while (bytes.contains(index)) index++;
                bytes.add(index);

                LambdaUpdateWrapper<EptStation> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.set(EptStation::getBelongSn, index).eq(EptStation::getStationNum, t.getStationNum());
                // 分配序号
                if (baseMapper.update(updateWrapper) > 0) {
                    mqttResp(t.getStationNum(), index);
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

    @Override
    public void belongNetworkCache(Long deptId) {
        LambdaQueryWrapper<EptStation> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptStation::getStationNum, EptStation::getBelongSn).isNotNull(EptStation::getBelongSn).eq(EptStation::getDeptId, deptId);
        List<EptStation> stationList = baseMapper.selectList(wrapper);

        stationList.stream().map(EptStation::getStationNum).forEach(name -> {
            // 同一组网基站顺序
            String belongs = RedisKey.GROUP_STATION_BELONG + name;
            redisCacheService.deleteObject(belongs);
            Set<String> strings = stationList.stream().filter(t -> !name.equals(t.getStationNum())).sorted(Comparator.comparing(EptStation::getBelongSn)).map(EptStation::getStationNum).collect(Collectors.toSet());
            short index = 1;
            for (String s : strings) {
                redisCacheService.addHashSet(belongs, new BelongStation(s, index++));
            }
        });
    }
}