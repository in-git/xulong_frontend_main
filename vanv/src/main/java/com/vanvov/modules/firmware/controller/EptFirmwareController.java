package com.vanvov.modules.firmware.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.exception.file.InvalidExtensionException;
import com.vanvov.common.utils.file.FileUploadUtils;
import com.vanvov.common.utils.file.MimeTypeUtils;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.common.mqtt.topic.TagUpgrade;
import com.vanvov.modules.common.utils.EasyExcelUtils;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.firmware.domain.EptFirmware;
import com.vanvov.modules.firmware.service.IEptFirmwareService;
import com.vanvov.modules.firmware.vo.EptFirmwareVo;
import com.vanvov.modules.firmware.vo.EptUpgrade;
import com.vanvov.modules.firmware.vo.EptUpgradeFw;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.mqtt.client.MqttService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 固件版本控制器
 * @date 2023-02-06
 */
@Slf4j
@Api(value = "固件版本控制器", tags = {"固件版本管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/firmware/firmware")
public class EptFirmwareController {
    private final IEptFirmwareService iEptFirmwareService;

    private final IEptPriceTagService priceTagService;

    private final IEptStationService stationService;

    private final IEptResolutionService resolutionService;

    private final MqttService mqttService;

    /**
     * 查询固件版本
     */
    @ApiOperation("查询固件版本")
    @PreAuthorize("@ss.hasPermi('firmware:firmware:list')")
    @GetMapping("/list")
    public Object list(EptFirmwareVo param) {
        return iEptFirmwareService.mListPage(param);
    }

    /**
     * 导出固件版本
     */
    @ApiOperation("导出固件版本")
    @PreAuthorize("@ss.hasPermi('firmware:firmware:export')")
    @GetMapping("/export")
    public Object export(EptFirmwareVo param) {
        List<EptFirmwareVo> list = iEptFirmwareService.mList(param);
        try {
            byte[] bytes = EasyExcelUtils.exportExcel(list, EptFirmwareVo.class, "固件版本", null);
            String name = "/" + UUID.randomUUID() + "_固件版本.xlsx";
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
        } catch (IOException e) {
            throw new CustomException("固件版本数据导出失败");
        }
    }

    /**
     * 获取固件版本详细信息
     */
    @ApiOperation("获取固件版本详细信息")
    @PreAuthorize("@ss.hasPermi('firmware:firmware:query')")
    @GetMapping("/{firmwareId}")
    public Object getInfo(@NotNull(message = "id not be null") @PathVariable("firmwareId") Long firmwareId) {
        EptFirmware obj = iEptFirmwareService.getById(firmwareId);
        if (obj == null) {
            throw new CustomException("没有查询到与[" + firmwareId + "]相关的固件版本");
        }
        return obj;
    }

    /**
     * 新增固件版本
     */
    @ApiOperation("新增固件版本")
    @PreAuthorize("@ss.hasPermi('firmware:firmware:add')")
    @PostMapping
    public Object add(@RequestBody EptFirmwareVo vo) {
        if (!iEptFirmwareService.addVo(vo, EptFirmware.class)) {
            throw new CustomException("固件版本add failed");
        }
        return vo;
    }

    /**
     * 修改固件版本
     */
    @ApiOperation("修改固件版本")
    @PreAuthorize("@ss.hasPermi('firmware:firmware:edit')")
    @PutMapping
    public Object edit(@RequestBody EptFirmwareVo vo) {
        if (!iEptFirmwareService.editVo(vo, EptFirmware.class)) {
            throw new CustomException("固件版本修改失败");
        }
        return vo;
    }

    /**
     * 删除固件版本
     */
    @ApiOperation("删除固件版本")
    @PreAuthorize("@ss.hasPermi('firmware:firmware:remove')")
    @DeleteMapping("/{firmwareIds}")
    public Object remove(@NotEmpty(message = "id not be null") @PathVariable Long[] firmwareIds) {
        if (!iEptFirmwareService.removeByIds(Arrays.asList(firmwareIds))) {
            throw new CustomException("固件版本删除失败");
        }
        return "固件版本删除成功";
    }

    @ApiOperation("固件版本列表")
    @SuccessHandle
    @GetMapping("/listFw")
    public Object fwList(@RequestParam("resolutionId") Serializable id) {
        if (id == null) {
            return new ArrayList<>();
        }
        return iEptFirmwareService.lambdaQuery().select(EptFirmware::getFwVersion).eq(EptFirmware::getResolutionId, id).list().stream().map(EptFirmware::getFwVersion).filter(Objects::nonNull).sorted((o1, o2) -> {
            Integer[] v1 = Arrays.stream(o1.split("\\.")).map(Integer::parseInt).toArray(Integer[]::new);
            Integer[] v2 = Arrays.stream(o2.split("\\.")).map(Integer::parseInt).toArray(Integer[]::new);
            int min = Math.min(v1.length, v2.length);
            for (int i = 0; i < min; i++) {
                if (v1[i] < v2[i]) return 1;
            }
            return v1.length > v2.length ? -1 : 0;
        }).collect(Collectors.toList());
    }

    /**
     * @param file 固件
     */
    @PreAuthorize("@ss.hasPermi('admin')")
    @ApiOperation("固件上传")
    @SuccessHandle
    @PostMapping("/upload")
    public Object fwFileUpload(@NotNull MultipartFile file) throws InvalidExtensionException {
        FileUploadUtils.assertAllowed(file, MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION);

        String filename = file.getOriginalFilename();
        if (StringUtils.isBlank(filename)) {
            throw new CustomException("not found upgrade file name!");
        }
        // 根据文件名解析尺寸版本
        String regex = "(?<=ESL)(\\d+-[\\d.]+\\d)";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(filename);
        if (!matcher.find()) {
            throw new CustomException("can't not parse file name:" + filename + "（eg:ESL29-1.0.1)");
        }
        String group = matcher.group();
        String[] strings = group.split("-");
        if (strings.length < 2) {
            throw new CustomException("lack resolution or version:" + Arrays.toString(strings) + "（eg:ESL29-1.0.1)");
        }
        String version = strings[1];
        // 查询尺寸对应的价签
        String string = strings[0];
        String endstring = string.substring(1);
        String size = string.charAt(0) + (endstring.length() > 0 ? (".") : "") + endstring;
        Long id = -1L;
        regex = "^" + size + "\\D*";
        pattern = Pattern.compile(regex);
        for (EptResolution t : resolutionService.list()) {
            matcher = pattern.matcher(t.getDescription());
            // 全匹配
            if (matcher.matches()) {
                id = t.getResolutionId();
                break;
            }
        }
        if (id == -1) {
            throw new CustomException("not found which resolution of file!");
        }
        EptFirmware firmware = iEptFirmwareService.lambdaQuery().eq(EptFirmware::getFwVersion, version).eq(EptFirmware::getResolutionId, id).oneOpt().orElse(new EptFirmware());
        // 读取后缀
        String format = Optional.ofNullable(FileUtils.suffixName(filename)).orElse("bin");
        String rename = FileUtils.prefixName(filename);
        filename = rename + "." + format;
        firmware.setResolutionId(id);
        // 存储文件
        try {
            FileUtils.writeFile(VanvConfig.getUpgradePath(), rename, format, file.getBytes());
            String download = VanvConfig.getHttpPreURL() + Constants.RESOURCE_PREFIX + FileUtils.relativePath(VanvConfig.getUpgradePath(), VanvConfig.getProfile()) + "/" + filename;
            firmware.setFwFile(download);
            firmware.setFwVersion(version);
        } catch (IOException e) {
            throw new CustomException("file write to disk error!");
        }
        if (!iEptFirmwareService.saveOrUpdate(firmware)) {
            throw new CustomException("can't not save upgrade file version message to database!");
        }
        return CglibBeanCopierUtils.copyProperties(firmware, EptFirmwareVo.class);
    }

    @ApiOperation("固件升级")
    @SuccessHandle(1)
    @PostMapping("/upgrade")
    public Object fwUpgrade(@NotNull @RequestBody @Validated EptUpgrade eptUpgrade) {
        List<Long> tags = eptUpgrade.getTags();
        // 所有待处理的价签,按尺寸分组
        Map<String, List<EptPriceTag>> mMap = tags.stream().distinct().map(t -> priceTagService.lambdaQuery().select(EptPriceTag::getTagId, EptPriceTag::getTagCode, EptPriceTag::getTagResolution, EptPriceTag::getStationId, EptPriceTag::getFwVersion).eq(EptPriceTag::getTagId, t).ne(EptPriceTag::getStationId, 0).one()).filter(Objects::nonNull).collect(Collectors.groupingBy(eptPriceTag -> eptPriceTag.getStationId() + "_" + eptPriceTag.getTagResolution()));
        // 提取尺寸名
        final Pattern pattern = Pattern.compile("[\\d.]+\\d");
        int count = 0;
        StringBuilder message = new StringBuilder();
        // 指定的固件
        EptUpgradeFw fw = eptUpgrade.getFirmware();
        // 对比升级文件
        for (Map.Entry<String, List<EptPriceTag>> entry : mMap.entrySet()) {
            // 对应尺寸的所有版本
            String key = entry.getKey();
            String[] strings = key.split("_");
            EptFirmware firmware;
            if (fw != null && strings[1].equals(fw.getResolutionId())) {
                // 指定的固件版本
                firmware = iEptFirmwareService.lambdaQuery().select(EptFirmware::getFwFile, EptFirmware::getFwVersion).eq(EptFirmware::getResolutionId, strings[1]).eq(EptFirmware::getFwVersion, fw.getVersion()).one();
            } else {
                // 最新固件版本
                firmware = iEptFirmwareService.lambdaQuery().select(EptFirmware::getFwFile, EptFirmware::getFwVersion).eq(EptFirmware::getResolutionId, strings[1]).last("ORDER BY INET_ATON(CONCAT('1.0',fw_version)) DESC LIMIT 1").one();
            }
            String desc = resolutionService.lambdaQuery().select(EptResolution::getDescription).eq(EptResolution::getResolutionId, strings[1]).oneOpt().map(EptResolution::getDescription).orElse("[Not Description]");
            // 没有对应的尺寸固件
            if (firmware == null) {
                message.append("not found upgrade file of ").append(desc).append(";");
                continue;
            }
            // 查询基站
            EptStation station = stationService.lambdaQuery().select(EptStation::getStationNum).eq(EptStation::getStationId, strings[0]).one();
            String num = Optional.ofNullable(station).map(EptStation::getStationNum).orElse(null);
            if (StringUtils.isBlank(num)) {
                log.warn("not found station: [" + strings[0] + "]");
                continue;
            }
            String fwVersion = firmware.getFwVersion();
            TagUpgrade upgrade = new TagUpgrade();
            upgrade.setStationNum(num);
            upgrade.setFwCode(fwVersion);
            upgrade.setBinUrl(firmware.getFwFile());
            Matcher matcher = pattern.matcher(desc);
            if (!matcher.find()) {
                upgrade.setEptScreenSize("0.0");
            } else {
                upgrade.setEptScreenSize(matcher.group());
            }
            List<EptPriceTag> upgradeList = new ArrayList<>();
            Integer[] v1 = Arrays.stream(firmware.getFwVersion().split("\\.")).map(Integer::parseInt).toArray(Integer[]::new);
            // 过滤出升级文件
            for (EptPriceTag tag : entry.getValue()) {
                // 价签的版本
                Integer[] v2 = Optional.ofNullable(tag.getFwVersion()).map(t -> Arrays.stream(t.split("\\.")).map(Integer::parseInt).toArray(Integer[]::new)).orElse(null);
                // 升级
                if (v2 == null) {
                    EptPriceTag t = new EptPriceTag();
                    t.setTagId(tag.getTagId());
                    t.setTagCode(tag.getTagCode());
                    t.setFwTarget(fwVersion);
                    upgradeList.add(t);
                } else {
                    int check = 0;
                    int length = Math.min(v1.length, v2.length);
                    for (int i = 0; i < length; i++) {
                        if (v2[i] > v1[i]) {
                            check = -1;
                            break;
                        } else if (Objects.equals(v2[i], v1[i])) {
                            check++;
                        }
                    }
                    if (check == 0 || check != length) {
                        EptPriceTag t = new EptPriceTag();
                        t.setTagId(tag.getTagId());
                        t.setTagCode(tag.getTagCode());
                        t.setFwTarget(fwVersion);
                        upgradeList.add(t);
                    }
                }
            }
            if (upgradeList.size() > 0) {
                upgrade.setTags(upgradeList.stream().map(t -> new TagUpgrade.TagsCode(t.getTagCode())).collect(Collectors.toList()));
                log.info("主题：{}  内容:{}", upgrade.sendAddr(), JSON.toJSONString(upgrade, SerializerFeature.NotWriteDefaultValue));
                if (mqttService.send(upgrade.sendAddr(), JSON.toJSONBytes(upgrade, SerializerFeature.NotWriteDefaultValue))) {
                    priceTagService.updateBatchById(upgradeList);
                    count += upgradeList.size();
                }
            }
        }
        String msg;
        int i = message.lastIndexOf(";");
        if (i != -1) msg = message.substring(0, i);
        else msg = message.toString();

        return "TOTAL: " + tags.size() + " UPGRADING/DOWNGRADING: " + count + (msg.length() == 0 ? "" : " [" + msg + "]");
    }
}