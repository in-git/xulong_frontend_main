package com.vanvov.modules.station.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.common.mqtt.topic.GatewayUpgrade;
import com.vanvov.modules.common.utils.EasyExcelUtils;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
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

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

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
    private final IEptPriceTagService priceTagService;

    /**
     * 查询基站
     */
    @ApiOperation("查询基站")
    @PreAuthorize("@ss.hasPermi('station:station:list')")
    @GetMapping("/list")
    public Object list(EptStationVo param) {
        return iEptStationService.mListPage(param);
    }

    /**
     * 导出基站
     */
    @ApiOperation("导出基站")
    @PreAuthorize("@ss.hasPermi('station:station:export')")
    @GetMapping("/export")
    public Object export(EptStationVo param) {
        List<EptStationVo> list = iEptStationService.mList(param);
        try {
            byte[] bytes = EasyExcelUtils.exportExcel(list, EptStationVo.class, "基站", null);
            String name = UUID.randomUUID() + "_基站.xlsx";
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
        } catch (IOException e) {
            throw new CustomI18nException("data.output.error", e);
        }
    }

    /**
     * 获取基站详细信息
     */
    @ApiOperation("获取基站详细信息")
    @PreAuthorize("@ss.hasPermi('station:station:query')")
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
    @GenParamValue(scope = true)
    @ApiOperation("新增基站")
    @PreAuthorize("@ss.hasPermi('station:station:add')")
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
    @PreAuthorize("@ss.hasPermi('station:station:edit')")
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
    @PreAuthorize("@ss.hasPermi('station:station:remove')")
    @DeleteMapping("/{stationIds}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable Long[] stationIds) {
        if (!iEptStationService.removeByIds(Arrays.asList(stationIds))) {
            throw new CustomI18nException();
        }
        // 价签解绑
        priceTagService.refObject(EptPriceTag::getStationId, stationIds);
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
     * 清除为发送任务
     */
    @PostMapping("/cleanSendQueue")
    public Object cleanSendQueue(@RequestBody Serializable id) {
        EptStation one = iEptStationService.lambdaQuery().select(EptStation::getStationNum).eq(EptStation::getStationId, id).one();
        if (one == null) return "Not found station[" + id + "]";
        sendQueueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.DELETED).eq(EptSendQueue::getStationNum, one.getStationNum()).eq(EptSendQueue::getStatus, QueueStatus.SENDING).update();
        return "SUCCESS";
    }

    @ApiOperation("基站固件更新")
    @SuccessHandle
    @PostMapping("/upgrade")
    public Object upgrade(MultipartFile file, String num, Byte type) {
        if (file == null) {
            throw new CustomI18nException("upload.unselect.file");
        }
        if (iEptStationService.lambdaQuery().eq(EptStation::getStationNum, num).count() == 0) {
            throw new CustomI18nException("data.queue.empty", num);
        }
        String format = "bin";
        String name = RandomStringUtils.randomAlphabetic(6).toLowerCase();
        File temp = FileUtils.touchFile(VanvConfig.getCommonPath(), name, format);
        String uri;
        // 存储文件
        try {
            FileUtils.writeFile(temp.getParent(), name, format, file.getBytes());
            String relativePath = FileUtils.relativePath(temp.getPath(), VanvConfig.getProfile());
            uri = VanvConfig.getHttpPreURL() + Constants.RESOURCE_PREFIX + relativePath;
        } catch (IOException e) {
            throw new CustomI18nException("io.output.error", e);
        }

        GatewayUpgrade upgrade = new GatewayUpgrade();
        upgrade.setStationNum(num);
        upgrade.setUpgradeTarget(type);
        upgrade.setBinUrl(uri);

        log.info("主题：{}  内容:{}", upgrade.sendAddr(), JSON.toJSONString(upgrade, SerializerFeature.NotWriteDefaultValue));
        if (mqttService.send(upgrade.sendAddr(), JSON.toJSONBytes(upgrade, SerializerFeature.NotWriteDefaultValue))) {
            return upgrade;
        }

        throw new CustomI18nException();
    }
}