package com.vanvov.modules.station.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.common.annotation.TimeZone;
import com.vanvov.modules.common.mqtt.domain.MQStationInfo;
import com.vanvov.modules.common.mqtt.topic.GwApi;
import com.vanvov.modules.common.mqtt.topic.GwReset;
import com.vanvov.modules.common.mqtt.topic.GwUpdate;
import com.vanvov.modules.common.utils.EasyExcelUtils;
import com.vanvov.modules.common.utils.RefUtils;
import com.vanvov.modules.common.utils.ReflectExcelUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.common.vo.ShiftModel;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.station.vo.EptStationUpgrade;
import com.vanvov.modules.station.vo.EptStationVo;
import com.vanvov.mqtt.client.MqttService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author vanv
 * @version 1.0
 * @description 基站控制器
 * @date 2022-12-23
 */

@Slf4j
@Api(value = "基站控制器", tags = {"基站管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/station/station")
public class EptStationController {
    private final IEptStationService iEptStationService;
    private final RedisCache redisCache;
    private final IEptSendQueueService sendQueueService;
    private final MqttService mqttService;
    private final TokenService tokenService;
    private final IEptPriceTagService iEptPriceTagService;

    /**
     * 查询所有尺寸
     */
    @ApiOperation("查询所有基站")
    @PreAuthorize("hasAuthority('station:station:query')")
    @GetMapping("/query")
    public Object query(EptStationVo param) {
        return iEptStationService.mList(param);
    }

    /**
     * 查询基站
     */
    @ApiOperation("查询基站")
    @TimeZone
    @PreAuthorize("hasAuthority('station:station:list')")
    @GetMapping("/list")
    public Object list(EptStationVo param) {
        return iEptStationService.mListPage(param);
    }

    /**
     * 导出基站
     */
    @ApiOperation("导出基站")
    @PreAuthorize("hasAuthority('station:station:export')")
    @GetMapping("/export")
    public void export(HttpServletResponse resp, EptStationVo param) {
        List<EptStationVo> list = iEptStationService.mList(param);
        try (OutputStream out = resp.getOutputStream()) {
            Class<EptStationVo> tClass = ReflectExcelUtils.reflectField(EptStationVo.class);
            ReflectExcelUtils.makeFieldValue(tClass, list);
            byte[] bytes = EasyExcelUtils.exportExcel(list, tClass, "Sheet", null);

            final Locale locale = tokenService.getBrowseLocale();
            String name = MessageUtils.message("filename.station.export", locale);

            resp.setContentType("application/octet-stream;charset=utf-8");
            resp.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(name + "_" + RandomStringUtils.randomNumeric(5) + ".xlsx", StandardCharsets.UTF_8));
            resp.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
            out.write(bytes);
            out.flush();
        } catch (IOException e) {
            throw new CustomI18nException("data.output.error", e);
        }
    }

    /**
     * 获取基站详细信息
     */
    @ApiOperation("获取基站详细信息")
    @PreAuthorize("hasAuthority('station:station:query')")
    @GetMapping("/{stationId}")
    public Object getInfo(@NotNull(message = "form.input.key.empty") @PathVariable("stationId") Long stationId) {
        EptStation obj = iEptStationService.getById(stationId);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", stationId);
        }
        return obj;
    }

    /**
     * 新增基站
     */
    @GenParamValue
    @ApiOperation("新增基站")
    @PreAuthorize("hasAuthority('station:station:add')")
    @PostMapping
    public Object add(@RequestBody @Valid EptStationVo vo) {
        EptStation target = new EptStation();
        CglibBeanCopierUtils.copyProperties(vo, target);
        Object value = redisCache.getCacheMapValue(RedisKey.STATION_NEWS, target.getStationNum());
        if (value != null) {
            target.setStatus("0");
            redisCache.deleteMapField(RedisKey.STATION_NEWS, target.getStationNum());
        }
        if (!iEptStationService.save(target)) {
            throw new CustomI18nException();
        }
        return target;
    }

    /**
     * 修改基站
     */
    @ApiOperation("修改基站")
    @PreAuthorize("hasAuthority('station:station:edit')")
    @PutMapping
    public Object edit(@RequestBody @Valid EptStationVo vo) {
        if (!iEptStationService.editVo(vo, EptStation.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 删除基站
     */
    @ApiOperation("删除基站")
    @PreAuthorize("hasAuthority('station:station:remove')")
    @DeleteMapping("/{stationIds}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable Long[] stationIds) {
        if (stationIds == null || stationIds.length == 0) return "SUCCESS";
        // 待删除在线基站列表
        List<EptStation> stations = iEptStationService.lambdaQuery().select(EptStation::getStationNum, EptStation::getStationIp, EptStation::getMac, EptStation::getFwVersion, EptStation::getStatus).in(stationIds.length > 1, EptStation::getStationId, Arrays.asList(stationIds)).eq(stationIds.length == 1, EptStation::getStationId, stationIds[0]).list();
        if (!iEptStationService.removeByIds(Arrays.asList(stationIds))) {
            throw new CustomI18nException();
        }
        // 解绑基站
        RefUtils.refObject(iEptPriceTagService, EptPriceTag::getStationId, stationIds);
        // 添加到待添加基站列表
        stations.stream().filter(t -> "0".equals(t.getStatus())).map(t -> {
            MQStationInfo info = new MQStationInfo();
            info.setStationNum(t.getStationNum());
            info.setStationIp(t.getStationIp());
            info.setMac(t.getMac());
            info.setVersion(t.getFwVersion());
            info.setTime(new Date());
            return info;
        }).forEach(t -> redisCache.setCacheMapValue(RedisKey.STATION_NEWS, t.getStationNum(), t));

        // 离线的重新通知基站重新上报
        final long sec = LocalDateTime.now().plusMinutes(3).toEpochSecond(ZoneOffset.of("+8"));
        stations.stream().filter(t -> "1".equals(t.getStatus())).forEach(t -> {
            Map<String, Long> map = new HashMap<>();
            // 下次重发时间
            map.put("sec", sec);
            map.put("times", 0L);
            // 添加到已删除列表中
            redisCache.setCacheMapValue(RedisKey.STATION_DELETE, t.getStationNum(), map);
            // 下发通知
            GwApi object = new GwApi();
            object.setStationNum(t.getStationNum());
            object.setReqTarget((byte) 0);
            log.info("主题：{}  内容:{} --> {}", object.sendAddr(), JSON.toJSONString(object, JSONWriter.Feature.NotWriteDefaultValue), mqttService.send(object.sendAddr(), JSON.toJSONBytes(object, JSONWriter.Feature.NotWriteDefaultValue)));
        });
        return "SUCCESS";
    }

    /**
     * 检测重复编号
     */
    @PostMapping("/exist")
    public Object exist(@RequestBody EptStation vo) {
        return (iEptStationService.lambdaQuery().eq(EptStation::getStationNum, vo.getStationNum()).ne(vo.getStationId() != null, EptStation::getStationId, vo.getStationId()).count()) > 0;
    }

    @GetMapping("/news")
    public Object news() {
        return iEptStationService.listNews();
    }

    /**
     * 清除发送任务
     */
    @PostMapping("/cleanSendQueue")
    public Object cleanSendQueue(@RequestBody Serializable id) {
        EptStation one = iEptStationService.lambdaQuery().select(EptStation::getStationNum).eq(EptStation::getStationId, id).one();
        if (one == null) return "Not found station[" + id + "]";
        sendQueueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.CANCEL).eq(EptSendQueue::getStationNum, one.getStationNum()).eq(EptSendQueue::getStatus, QueueStatus.SENDING).update();
        return "SUCCESS";
    }

    @ApiOperation("基站固件更新")
    @SuccessHandle
    @PostMapping("/upgrade")
    public Object upgrade(@RequestBody EptStationUpgrade object) {
        String num = iEptStationService.lambdaQuery().eq(EptStation::getStationId, object.getId()).oneOpt().map(EptStation::getStationNum).orElse(null);
        if (num == null) {
            throw new CustomI18nException("data.queue.empty", object.getId());
        }
        if (!StrUtils.isURL(object.getUri())) {
            throw new CustomI18nException("station.upgrade.uri");
        }
        Matcher matcher = Pattern.compile("^[0-2]$").matcher(object.getType());
        if (!matcher.matches()) {
            throw new CustomI18nException("station.upgrade.type");
        }
        GwUpdate upgrade = new GwUpdate();
        upgrade.setStationNum(num);
        upgrade.setBinUrl(object.getUri());
        upgrade.setUpgradeTarget(Byte.parseByte(object.getType()));
        log.info("主题：{}  内容:{}", upgrade.sendAddr(), JSON.toJSONString(upgrade, JSONWriter.Feature.NotWriteDefaultValue));
        if (mqttService.send(upgrade.sendAddr(), JSON.toJSONBytes(upgrade, JSONWriter.Feature.NotWriteDefaultValue))) {
            return upgrade;
        }
        throw new CustomI18nException();
    }

    @ApiOperation("基站信息")
    @PostMapping("/resp")
    public Object resp(@RequestBody GwApi object) {
        object.setReqTarget((byte) 0);
        log.info("主题：{}  内容:{}", object.sendAddr(), JSON.toJSONString(object, JSONWriter.Feature.NotWriteDefaultValue));
        if (mqttService.send(object.sendAddr(), JSON.toJSONBytes(object, JSONWriter.Feature.NotWriteDefaultValue))) {
            return object;
        }
        throw new CustomI18nException();
    }

    @ApiOperation("基站MQTT配置")
    @PostMapping("/mqtt")
    public Object mqtt(@RequestBody GwReset object) {
        object.setReqTarget((byte) 1);
        String port = object.getPort();
        port = port == null ? "1883" : port;
        object.setPort(port);
        log.info("主题：{}  内容:{}", object.sendAddr(), JSON.toJSONString(object, JSONWriter.Feature.NotWriteDefaultValue));
        if (mqttService.send(object.sendAddr(), JSON.toJSONBytes(object, JSONWriter.Feature.NotWriteDefaultValue))) {
            return object;
        }
        throw new CustomI18nException();
    }

    @ApiOperation("基站运行状态")
    @PostMapping("/state")
    public Object state(@RequestBody GwApi object) {
        object.setReqTarget((byte) 2);
        log.info("主题：{}  内容:{}", object.sendAddr(), JSON.toJSONString(object, JSONWriter.Feature.NotWriteDefaultValue));
        if (mqttService.send(object.sendAddr(), JSON.toJSONBytes(object, JSONWriter.Feature.NotWriteDefaultValue))) {
            return object;
        }
        throw new CustomI18nException();
    }

    /**
     * @param from 转出门店
     * @param to   转入门店
     */
    @GetMapping("shift")
    public Object shift(@NotNull(message = "sunlux.dept.from.empty") Long from, @NotNull(message = "sunlux.dept.to.empty") Long to) {
        return iEptStationService.refModify(from, to);
    }

    /**
     * 基站转移
     */
    @PostMapping("shift")
    public Object shift(@RequestBody @Valid ShiftModel momo) {
        Long[] forms = momo.getList();
        if (forms == null || forms.length == 0) return 0;
        return iEptStationService.refModify(momo.getTo(), forms);
    }

    /**
     * @param from 转出门店
     */
    @GetMapping("recover")
    public Object recover(@NotNull(message = "sunlux.dept.from.empty") Long from) {
        return iEptStationService.recover(from);
    }

    /**
     * @param list 转出门店
     */
    @PostMapping("recover")
    public Object recover(@RequestBody Long[] list) {
        return iEptStationService.recover(list);
    }
}