package com.vanvov.modules.firmware.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.common.mqtt.topic.hardware.PriceTagPacket;
import com.vanvov.modules.common.mqtt.topic.hardware.TagUpgrade;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.device.domain.EptMediaDevice;
import com.vanvov.modules.device.service.IEptMediaDeviceService;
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
import com.vanvov.modules.upgrade.domain.EptQueueUpgrade;
import com.vanvov.modules.upgrade.service.IEptQueueUpgradeService;
import com.vanvov.mqtt.client.MqttService;
import com.vanvov.system.domain.SysUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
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

    private final IEptPriceTagService iEptPriceTagService;

    private final IEptMediaDeviceService iEptMediaDeviceService;

    private final IEptStationService iEptStationService;

    private final IEptResolutionService iEptResolutionService;

    private final IEptQueueUpgradeService iEptQueueUpgradeService;

    private final RedisCacheService redisCacheService;

    private final MqttService mqttService;

    private final TokenService tokenService;

    /**
     * 查询固件版本
     */
    @ApiOperation("查询固件版本")
    @PreAuthorize("hasAuthority('firmware:firmware:list')")
    @GetMapping("/list")
    public Object list(EptFirmwareVo param) {
        return iEptFirmwareService.mListPage(param);
    }

    /**
     * 获取固件版本详细信息
     */
    @ApiOperation("获取固件版本详细信息")
    @PreAuthorize("hasAuthority('firmware:firmware:query')")
    @GetMapping("/{firmwareId}")
    public Object getInfo(@NotNull(message = "form.input.key.empty") @PathVariable("firmwareId") Long firmwareId) {
        EptFirmware obj = iEptFirmwareService.getById(firmwareId);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", firmwareId);
        }
        return obj;
    }

    /**
     * 新增固件版本
     */
    @ApiOperation("新增固件版本")
    @PreAuthorize("hasAuthority('firmware:firmware:add')")
    @PostMapping
    public Object add(@RequestBody EptFirmwareVo vo) {
        if (!iEptFirmwareService.addVo(vo, EptFirmware.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 修改固件版本
     */
    @ApiOperation("修改固件版本")
    @PreAuthorize("hasAuthority('firmware:firmware:edit')")
    @PutMapping
    public Object edit(@RequestBody EptFirmwareVo vo) {
        if (!iEptFirmwareService.editVo(vo, EptFirmware.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 删除固件版本
     */
    @ApiOperation("删除固件版本")
    @PreAuthorize("hasAuthority('firmware:firmware:remove')")
    @DeleteMapping("/{firmwareIds}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable Long[] firmwareIds) {
        if (!iEptFirmwareService.removeByIds(Arrays.asList(firmwareIds))) {
            throw new CustomI18nException();
        }
        return "SUCCESS";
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
    @PreAuthorize("hasRole('admin')")
    @ApiOperation("固件上传")
    @SuccessHandle
    @PostMapping("/upload")
    public Object upload(@NotNull MultipartFile file) {
        //文件名
        String filename = Optional.ofNullable(file.getOriginalFilename()).orElse("");
        // 校验文件名同于提取信息
        // eg:QS154-RW-1.0.1-20230531.bin => 154-RW-1.0.1
        // eg:QS154-250x122-RW-1.0.1-20230531.bin => 154-250x122-RW-1.0.1
        String regex = "(?<=(RGB|ESL|QS|WP|ES))(\\d+(-\\d+[x|X]\\d+)?(-[RWBYKF]+)?-[\\d.]+\\d)";
        Matcher matcher = Pattern.compile(regex).matcher(filename);
        if (!matcher.find()) {
            throw new CustomI18nException("firmware.parse.filename.failed", filename);
        }
        String[] strings = matcher.group().split("-");
        matcher = Pattern.compile("\\d+[x|X]\\d+").matcher(strings[1]);
        Long id;
        // 根据分辨率查找
        if (matcher.find()) {
            String size = strings[1];
            String[] split = size.split(size.contains("x") ? "x" : "X");
            String SQL = "width=" + split[0] + " and height=" + split[1];
            // 款式标识
            if (Pattern.compile("[RWBYKF]+").matcher(strings[2]).find()) {
                SQL += " and instr(description,'" + strings[2] + "') > 0";
            }
            id = iEptResolutionService.lambdaQuery().select(EptResolution::getResolutionId).apply(SQL).oneOpt().map(EptResolution::getResolutionId).orElse(-1L);
        } else {// 根据尺寸描述查找
            // 固件尺寸
            char[] chars = strings[0].toCharArray();
            List<String> charList = new ArrayList<>(List.of("^"));
            for (char c : chars) {
                charList.add("" + c);
            }
            String join = String.join("(\\.)?", charList);
            id = iEptResolutionService.lambdaQuery().apply("description REGEXP '" + join + "'").list().stream().findFirst().map(EptResolution::getResolutionId).orElse(-1L);
        }
        if (id == -1) {
            throw new CustomI18nException("firmware.size.not.match");
        }
        // 固件版本
        String version = strings[strings.length - 1];
        EptFirmware firmware = iEptFirmwareService.lambdaQuery().eq(EptFirmware::getFwVersion, version).eq(EptFirmware::getResolutionId, id).oneOpt().orElse(new EptFirmware());
        // 读取后缀
        String format = Optional.ofNullable(FileUtils.suffixName(filename)).orElse("bin");
        String rename = FileUtils.prefixName(filename);
        filename = rename + "." + format;
        firmware.setResolutionId(id);
        // 存储文件
        try {
            FileUtils.writeFile(VanvConfig.getUpgradePath(), rename, format, file.getBytes());
            String download = VanvConfig.getHttpPre() + FileUtils.relativePath(VanvConfig.getUpgradePath(), VanvConfig.getProfile()) + "/" + filename;
            firmware.setFwFile(download);
            firmware.setFwVersion(version);
            firmware.setFwMd5(DigestUtils.md5Hex(file.getBytes()));
        } catch (IOException e) {
            throw new CustomI18nException("io.output.error", e);
        }
        if (!iEptFirmwareService.saveOrUpdate(firmware)) {
            throw new CustomI18nException();
        }
        return CglibBeanCopierUtils.copyProperties(firmware, EptFirmwareVo.class);
    }

    /**
     * LCD设备升级
     */
    @SuccessHandle(false)
    @PostMapping("rgb/upgrade")
    public Object rgbUpgrade(@NotNull @RequestBody @Validated EptUpgrade<String> eptUpgrade) {
        SysUser sysUser = tokenService.getLoginUser(ServletUtils.getRequest()).getUser();
        Set<String> tags = eptUpgrade.getTags();
        // 所有待升级LCD按尺寸分组
        Map<String, List<EptMediaDevice>> mMap = tags.stream().distinct().map(t -> {
            LambdaQueryWrapper<EptMediaDevice> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(EptMediaDevice::getMediaId, EptMediaDevice::getFwVersion, EptMediaDevice::getResolutionId)
                    .eq(EptMediaDevice::getMediaId, t);
            return iEptMediaDeviceService.getOne(wrapper);
        }).filter(Objects::nonNull).collect(Collectors.groupingBy(t -> "" + t.getResolutionId()));

        // 提取尺寸名
        final Pattern pattern = Pattern.compile("[\\d.]+\\d");
        int count = 0;
        StringBuilder message = new StringBuilder();
        // 指定的固件
        EptUpgradeFw fw = eptUpgrade.getFirmware();
        // 对比升级版本
        for (Map.Entry<String, List<EptMediaDevice>> entry : mMap.entrySet()) {
            EptFirmware firmware;
            if (fw != null && entry.getKey().equals(fw.getResolutionId())) {
                // 指定的固件版本
                firmware = iEptFirmwareService.lambdaQuery().select(EptFirmware::getFwFile, EptFirmware::getFwVersion).eq(EptFirmware::getResolutionId, entry.getKey()).eq(EptFirmware::getFwVersion, fw.getVersion()).one();
            } else {
                //   最新固件版本
                firmware = iEptFirmwareService.lambdaQuery().select(EptFirmware::getFwFile, EptFirmware::getFwVersion).eq(EptFirmware::getResolutionId, entry.getKey()).last("ORDER BY INET_ATON(CONCAT('1.0',fw_version)) DESC LIMIT 1").one();
            }
            EptResolution one = iEptResolutionService.lambdaQuery().select(EptResolution::getWidth, EptResolution::getHeight, EptResolution::getCode, EptResolution::getDescription).eq(EptResolution::getResolutionId, entry.getKey()).one();
            if (one == null) continue;
            String desc = one.getDescription() == null ? "[Not Description]" : one.getDescription();
            // 没有对应的尺寸固件
            if (firmware == null) {
                message.append(MessageUtils.message("firmware.file.not.found", desc)).append(";");
                continue;
            }
            List<EptMediaDevice> value = entry.getValue();
            List<String> strings = value.stream().map(EptMediaDevice::getMediaId).collect(Collectors.toList());
            LambdaUpdateWrapper<EptMediaDevice> wrapper = new LambdaUpdateWrapper<>();
            wrapper.set(EptMediaDevice::getFwTarget, firmware.getFwVersion())
                    .eq(strings.size() == 1, EptMediaDevice::getMediaId, strings.get(0))
                    .in(strings.size() > 1, EptMediaDevice::getMediaId, strings);
            if (iEptMediaDeviceService.update(wrapper)) {
                count += value.size();
            }
        }
        String msg;
        int i = message.lastIndexOf(";");
        if (i != -1) msg = message.substring(0, i);
        else msg = message.toString();

        return "TOTAL: " + tags.size() + " UPGRADING/DOWNGRADING: " + count + (msg.isEmpty() ? "" : " [" + msg + "]");
    }

    @ApiOperation("固件升级")
    @SuccessHandle(false)
    @PostMapping("/upgrade")
    public Object fwUpgrade(@NotNull @RequestBody @Validated EptUpgrade<Long> eptUpgrade) {
        SysUser sysUser = tokenService.getLoginUser(ServletUtils.getRequest()).getUser();
        Set<Long> tags = eptUpgrade.getTags();
        // 所有待处理的价签,按尺寸分组
        Map<String, List<EptPriceTag>> mMap = tags.stream().map(t -> {
                    LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
                    wrapper.select(EptPriceTag::getTagId, EptPriceTag::getTagCode, EptPriceTag::getResolutionId, EptPriceTag::getStationId, EptPriceTag::getFwVersion, EptPriceTag::getDeptId)
                            .eq(EptPriceTag::getTagId, t)
                            .ne(EptPriceTag::getStationId, 0);
                    return iEptPriceTagService.getOne(wrapper);
                }).filter(Objects::nonNull)
                .collect(Collectors.groupingBy(eptPriceTag -> eptPriceTag.getStationId() + "_" + eptPriceTag.getResolutionId()));
        // 提取尺寸名
        final Pattern pattern = Pattern.compile("[\\d.]+\\d");
        int count = 0;
        StringBuilder message = new StringBuilder();
        // 指定的固件
        EptUpgradeFw fw = eptUpgrade.getFirmware();
        // 对比升级版本
        for (Map.Entry<String, List<EptPriceTag>> entry : mMap.entrySet()) {
            // 对应尺寸的所有版本
            String key = entry.getKey();
            String[] strings = key.split("_");
            EptFirmware firmware;
            if (fw != null && strings[1].equals(fw.getResolutionId())) {
                // 指定的固件版本
                firmware = iEptFirmwareService.lambdaQuery().select(EptFirmware::getFwFile, EptFirmware::getFwVersion).eq(EptFirmware::getResolutionId, strings[1]).eq(EptFirmware::getFwVersion, fw.getVersion()).one();
            } else {
                //   最新固件版本
                firmware = iEptFirmwareService.lambdaQuery().select(EptFirmware::getFwFile, EptFirmware::getFwVersion).eq(EptFirmware::getResolutionId, strings[1]).last("ORDER BY INET_ATON(CONCAT('1.0',fw_version)) DESC LIMIT 1").one();
            }

            EptResolution one = iEptResolutionService.lambdaQuery().select(EptResolution::getWidth, EptResolution::getHeight, EptResolution::getCode, EptResolution::getDescription).eq(EptResolution::getResolutionId, strings[1]).one();
            if (one == null) continue;

            String desc = one.getDescription() == null ? "[Not Description]" : one.getDescription();
            // 没有对应的尺寸固件
            if (firmware == null) {
                message.append(MessageUtils.message("firmware.file.not.found", desc)).append(";");
                continue;
            }
            // 查询基站
            EptStation station = iEptStationService.lambdaQuery().select(EptStation::getStationNum).eq(EptStation::getStationId, strings[0]).one();
            String num = Optional.ofNullable(station).map(EptStation::getStationNum).orElse(null);
            if (StringUtils.isBlank(num)) {
                message.append(MessageUtils.message("firmware.gateway.not.found", strings[0]));
                continue;
            }

            TagUpgrade upgrade = new TagUpgrade();
            if (StrUtils.isInteger(one.getCode())) {
                byte parsed = Byte.parseByte(one.getCode());
                upgrade.setPixelCode(parsed);
            }

            String fwVersion = firmware.getFwVersion();
            upgrade.setStationNum(num);
            upgrade.setFwCode(fwVersion);
            upgrade.setPacketSn(StrUtils.shortId());
            upgrade.setBinUrl(firmware.getFwFile());
            Matcher matcher = pattern.matcher(desc);
            if (!matcher.find()) {
                upgrade.setEptScreenSize("0.0");
            } else {
                String str = Optional.of(one).map(t -> "-" + t.getWidth() + "x" + t.getHeight()).orElse("");
                upgrade.setEptScreenSize(matcher.group() + str);
            }
            List<EptPriceTag> upgradeList = new ArrayList<>();
            // 固件版本号
            Long FWV = StrUtils.version2integer(firmware.getFwVersion());
            for (EptPriceTag tag : entry.getValue()) {
                // 首次升级固件
                if (tag.getFwVersion() == null) {
                    EptPriceTag t = new EptPriceTag();
                    t.setTagId(tag.getTagId());
                    t.setTagCode(tag.getTagCode());
                    t.setFwVersion(tag.getFwVersion());
                    t.setFwTarget(fwVersion);
                    t.setRef(tag.getRef());
                    t.setDeptId(tag.getDeptId());
                    upgradeList.add(t);
                    continue;
                }
                Long TV = StrUtils.version2integer(tag.getFwVersion());
                // 当前版本与固件版本不一致
                if (!FWV.equals(TV)) {

                    EptPriceTag t = new EptPriceTag();
                    t.setTagId(tag.getTagId());
                    t.setTagCode(tag.getTagCode());
                    t.setFwVersion(tag.getFwVersion());
                    t.setFwTarget(fwVersion);
                    t.setRef(tag.getRef());
                    t.setDeptId(tag.getDeptId());
                    upgradeList.add(t);
                }
            }

            if (!upgradeList.isEmpty()) {
                List<EptQueueUpgrade> upgrades = upgradeList.stream().map(t -> {
                    EptQueueUpgrade queueUpgrade = new EptQueueUpgrade();
                    queueUpgrade.setQueueId(StrUtils.snowId());
                    queueUpgrade.setTagCode(t.getTagCode());
                    queueUpgrade.setStationNum(num);
                    queueUpgrade.setSendTime(new Date());
                    queueUpgrade.setRetryTimes(0);
                    queueUpgrade.setFwVersion(t.getFwVersion());
                    queueUpgrade.setFwTarget(fwVersion);
                    queueUpgrade.setStatus(QueueStatus.READY);
                    queueUpgrade.setUsername(sysUser.getUserName());
                    queueUpgrade.setOperator(sysUser.getNickName());
                    queueUpgrade.setDeptId(t.getDeptId());
                    return queueUpgrade;
                }).collect(Collectors.toList());
                // 升级记录
                iEptQueueUpgradeService.saveBatch(upgrades);

                List<PriceTagPacket> packets = upgrades.stream().map(t -> {
                    String tagCode = t.getTagCode();
                    int packetSn = StrUtils.uByteNumber(RedisKey.PRICE_TAG_SN_INCREMENT, tagCode);
                    PriceTagPacket packet = new PriceTagPacket(tagCode, packetSn);
                    packet.setQueueId("" + t.getQueueId());
                    return packet;
                }).collect(Collectors.toList());

                upgrade.setTags(packets);

                // 新协议基站推送白名单
                if (iEptStationService.isNewProto(num)) {
                    redisCacheService.publish(num, RedisKey.GROUP_SEND_UPGRADE, upgrade);
                    count += upgradeList.size();
                    continue;
                }

                log.info("主题：{}  内容:{}", upgrade.sendAddr(), JSON.toJSONString(upgrade, JSONWriter.Feature.NotWriteDefaultValue));
                if (mqttService.send(upgrade.sendAddr(), JSON.toJSONBytes(upgrade, JSONWriter.Feature.NotWriteDefaultValue))) {
                    iEptPriceTagService.updateBatchById(upgradeList);
                    count += upgradeList.size();
                }
            }
        }
        String msg;
        int i = message.lastIndexOf(";");
        if (i != -1) msg = message.substring(0, i);
        else msg = message.toString();

        return "TOTAL: " + tags.size() + " UPGRADING/DOWNGRADING: " + count + (msg.isEmpty() ? "" : " [" + msg + "]");
    }
}