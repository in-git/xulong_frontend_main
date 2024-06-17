package com.vanvov.modules.station.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.domain.LoginUser;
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
import com.vanvov.modules.common.mqtt.topic.gateway.GwApi;
import com.vanvov.modules.common.mqtt.topic.gateway.GwReset;
import com.vanvov.modules.common.mqtt.topic.gateway.GwUpdate;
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
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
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
        Object value = redisCache.getCacheMapValue(RedisKey.JSON_STATION_NEWS, target.getStationNum());
        if (value != null) {
            target.setStatus("0");
            target.setMac(((MQStationInfo) value).getVersion());
            target.setStationIp(((MQStationInfo) value).getStationIp());
            target.setFwVersion(((MQStationInfo) value).getVersion());
            redisCache.deleteMapField(RedisKey.JSON_STATION_NEWS, target.getStationNum());
        }
        if (!iEptStationService.save(target)) {
            throw new CustomI18nException();
        }
        // 组网分配
        iEptStationService.belongNetwork(vo.getDeptId());
        // 重置组网
        iEptStationService.belongNetworkCache(vo.getDeptId());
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

        LambdaQueryWrapper<EptStation> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptStation::getStationNum, EptStation::getStationIp, EptStation::getMac, EptStation::getFwVersion, EptStation::getStatus).in(stationIds.length > 1, EptStation::getStationId, Arrays.asList(stationIds)).eq(stationIds.length == 1, EptStation::getStationId, stationIds[0]);
        List<EptStation> list = iEptStationService.list(wrapper);
        if (list == null || list.isEmpty()) return "SUCCESS";
        // 待删除在线基站列表
        if (!iEptStationService.removeByIds(Arrays.asList(stationIds))) {
            throw new CustomI18nException();
        }
        // 移除组网
        list.stream().map(t -> RedisKey.GROUP_STATION_BELONG + t.getStationNum()).forEach(redisCache::deleteObject);
        // 重置组网
        list.stream().map(EptStation::getDeptId).distinct().forEach(iEptStationService::belongNetworkCache);
        // 解绑基站
        RefUtils.refObject(iEptPriceTagService, EptPriceTag::getStationId, stationIds);
        iEptStationService.removed(list);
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

    /**
     * 文件写入
     **/
    private void outWrite(HttpServletResponse resp, byte[] bytes, String filename) throws IOException {
        try (OutputStream out = resp.getOutputStream()) {
            resp.setContentType("application/octet-stream;charset=utf-8");
            resp.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(filename, StandardCharsets.UTF_8));
            resp.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
            out.write(bytes);
            out.flush();
        }
    }

    /**
     * 入库/转移(表格下载)
     */
    @GetMapping("{type}/xlsx")
    public void xlsx(HttpServletResponse resp, @PathVariable("type") String type) {
        try {
            Locale locale = tokenService.getBrowseLocale();
            String filename = String.format("%s.xlsx", RandomStringUtils.randomNumeric(5));
            String tagCode = MessageUtils.message(locale, "poi.head.station.num");
            List<List<String>> headers = new ArrayList<>(List.of(List.of(tagCode)));
            if ("shift".equals(type)) {
                String storeNo = MessageUtils.message(locale, "poi.head.store.no");
                headers.add(List.of(storeNo));
            }
            byte[] bytes = EasyExcelUtils.exportExcel(RandomStringUtils.randomNumeric(5), headers, null);
            outWrite(resp, bytes, filename);
        } catch (IOException e) {
            throw new CustomI18nException("poi.sheet.write.err", e);
        }
    }

    /**
     * 基站入库/转移
     */
    @SuccessHandle
    @PostMapping("{type}/xlsx")
    public Object xlsx(HttpServletRequest request, @NotNull MultipartFile file, @PathVariable("type") String type) throws IOException {
        LoginUser loginUser = tokenService.getLoginUser(request);
        if ("shift".equals(type)) {
            return iEptStationService.shift(file.getBytes(), loginUser);
        } else if ("warehouse".equals(type)) {
            return iEptStationService.warehouse(file.getBytes(), loginUser);
        }
        return new CustomI18nException();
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
        LambdaQueryWrapper<EptStation> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptStation::getBelongSn).eq(EptStation::getStationNum, object.getStationNum());
        Byte belong = iEptStationService.getOneOpt(wrapper).map(EptStation::getBelongSn).orElse(Byte.parseByte("0"));

        object.setBelongSn(belong);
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
        LambdaQueryWrapper<EptStation> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptStation::getBelongSn).eq(EptStation::getStationNum, object.getStationNum());
        Byte belong = iEptStationService.getOneOpt(wrapper).map(EptStation::getBelongSn).orElse(Byte.parseByte("0"));

        object.setBelongSn(belong);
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
    public Object shift(@RequestBody @Valid ShiftModel<Long> momo) {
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