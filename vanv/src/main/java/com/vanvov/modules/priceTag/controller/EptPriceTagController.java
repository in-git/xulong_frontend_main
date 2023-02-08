package com.vanvov.modules.priceTag.controller;

import cn.hutool.core.img.ImgUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.google.zxing.WriterException;
import com.vanvov.common.annotation.Log;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.core.domain.entity.SysUser;
import com.vanvov.common.enums.BusinessType;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.file.FileUploadUtils;
import com.vanvov.common.utils.file.MimeTypeUtils;
import com.vanvov.common.utils.paint.ImageDrawUtils;
import com.vanvov.common.utils.paint.ImageUtils;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.firmware.domain.EptFirmware;
import com.vanvov.modules.firmware.service.IEptFirmwareService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.priceTag.vo.EptPriceTagBindVo;
import com.vanvov.modules.priceTag.vo.EptPriceTagInsertVo;
import com.vanvov.modules.priceTag.vo.EptPriceTagVo;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.json.EptCanvas;
import com.vanvov.modules.template.json.EptTemplateBytes;
import com.vanvov.modules.template.json.EptTemplateJson;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.modules.v2.common.annotation.GenParamValue;
import com.vanvov.modules.v2.common.annotation.SuccessHandle;
import com.vanvov.modules.v2.common.mqtt.service.SendService;
import com.vanvov.modules.v2.common.mqtt.topic.FlashLight;
import com.vanvov.modules.v2.common.mqtt.topic.TagUpgrade;
import com.vanvov.modules.v2.common.service.ExcelCommonService;
import com.vanvov.modules.v2.common.utils.EasyExcelUtils;
import com.vanvov.modules.v2.common.utils.FileUtils;
import com.vanvov.modules.v2.common.utils.GoodsUtils;
import com.vanvov.modules.v2.common.utils.StrUtils;
import com.vanvov.mqtt.client.MqttService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.awt.image.BufferedImage;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.*;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 价签控制器
 * @date 2022-12-25
 */
@Slf4j
@Api(value = "价签控制器", tags = {"价签管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/priceTag/priceTag")
public class EptPriceTagController {
    private final IEptPriceTagService iEptPriceTagService;

    private final IEptStationService iEptStationService;

    private final IEptResolutionService iEptResolutionService;

    private final IEptTemplateService iEptTemplateService;

    private final IEptGoodsService iEptGoodsService;

    private final IEptFirmwareService iEptFirmwareService;

    private final SendService sendService;

    private final GoodsUtils goodsUtils;

    private final TokenService tokenService;

    private final ExcelCommonService excelCommonService;

    private final MqttService mqttService;

    /**
     * 查询价签
     */
    @ApiOperation("查询价签")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:list')")
    @GetMapping("/list")
    public Object list(EptPriceTagVo param) {
        return iEptPriceTagService.mListPage(param);
    }

    /**
     * 导出价签
     */
    @ApiOperation("导出价签")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:export')")
    @GetMapping("/export")
    public Object export(EptPriceTagVo param) {
        List<EptPriceTagVo> list = iEptPriceTagService.mList(param);
        try {
            byte[] bytes = EasyExcelUtils.exportExcel(list, EptPriceTagVo.class, "价签", null);
            String name = UUID.randomUUID() + "_价签.xlsx";
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
        } catch (IOException e) {
            throw new CustomException("价签数据导出失败");
        }
    }

    /**
     * 获取价签详细信息
     */
    @ApiOperation("获取价签详细信息")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:query')")
    @GetMapping("/{tagId}")
    public Object getInfo(@NotNull(message = "主键不能为空") @PathVariable("tagId") Long tagId) {
        EptPriceTag obj = iEptPriceTagService.getById(tagId);
        if (obj == null) {
            throw new CustomI18nException("notfound.data.with", tagId);
        }
        return obj;
    }

    /**
     * 新增价签
     */
    @GenParamValue(scope = true)
    @ApiOperation("新增价签")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:add')")
    @PostMapping
    public Object add(@RequestBody EptPriceTagVo vo) {
        if (!iEptPriceTagService.addVo(vo, EptPriceTag.class)) {
            throw new CustomException("价签添加失败");
        }
        return vo;
    }

    /**
     * 修改价签
     */
    @ApiOperation("修改价签")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:edit')")
    @PutMapping
    public Object edit(@RequestBody EptPriceTagVo vo) {
        if (!iEptPriceTagService.editVo(vo, EptPriceTag.class)) {
            throw new CustomException("价签修改失败");
        }
        return vo;
    }

    /**
     * 删除价签
     */
    @ApiOperation("删除价签")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:remove')")
    @Log(title = "价签", businessType = BusinessType.DELETE)
    @DeleteMapping("/{tagIds}")
    public Object remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] tagIds) {
        if (!iEptPriceTagService.removeByIds(Arrays.asList(tagIds))) {
            throw new CustomException("价签删除失败");
        }
        return "价签删除成功";
    }

    /**
     * 检测价签code是否重复
     *
     * @param tag 价签数据
     */
    @PostMapping("/exist")
    public Object exist(@RequestBody EptPriceTag tag) {
        Integer count = iEptPriceTagService.lambdaQuery().eq(EptPriceTag::getTagCode, tag.getTagCode()).ne(tag.getTagId() != null, EptPriceTag::getTagId, tag.getTagId()).count();
        return count > 0;
    }

    /**
     * 统计模板下绑定价签个数
     *
     * @param id 模板ID
     */
    @SuccessHandle
    @ApiOperation("设备管理-价签-统计已绑定价签数量")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:bind')")
    @GetMapping("/countEPTsUnderTpl")
    public Object countTemplateBind(@NotNull(message = "模板标识不可或缺") @RequestParam("templateId") Long id) {
        LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<EptPriceTag>().eq(EptPriceTag::getTemplateId, id);
        return iEptPriceTagService.count(wrapper);
    }

    /**
     * 根据价签编码获取价签管理详细信息
     *
     * @param tagCode 价签编码
     */
    @SuccessHandle
    @ApiOperation("获取价签管理详细信息（根据价签编码）")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:query')")
    @GetMapping("/getTagInfoByCode")
    public Object getTagInfoByCode(@NotNull(message = "价签编码不能为空") String tagCode) {

        EptPriceTag tag = iEptPriceTagService.lambdaQuery().eq(EptPriceTag::getTagCode, tagCode).one();
        if (tag == null) {
            throw new CustomI18nException("notfound.data.with", tagCode);
        }

        EptPriceTagVo vo = CglibBeanCopierUtils.copyProperties(tag, EptPriceTagVo.class);
        if (vo.getGoodsId() != null) {
            iEptGoodsService.lambdaQuery().select(EptGoods::getGoodsName).eq(EptGoods::getGoodsId, vo.getGoodsId()).oneOpt().ifPresent(t -> vo.setGoodsName(t.getGoodsName()));
        }
        return vo;
    }

    /**
     * 价签绑定效果预览
     *
     * @return 预览URL
     */
    @ApiOperation("设备管理-价签-绑定模板、商品")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:bind')")
    @SuccessHandle
    @GetMapping("/clickTplPreviewWithGoods")
    public Object tplGoodsEPTTie(@NotNull(message = "模板标识参数必需") @RequestParam("templateId") Long tplId, @NotNull(message = "商品标识参数必需") @RequestParam("goodsId") Long goodsId) {
        EptTemplateJson json = sendService.readCacheTemplate(tplId);
        if (json == null) {
            throw new CustomI18nException("request.param.invalid");
        }
        EptGoods eptGoods = iEptGoodsService.getById(goodsId);
        if (eptGoods == null) throw new CustomI18nException("other.tag.goods.unbind");

        Map<String, Object> obj = goodsUtils.goodsExpands(eptGoods);

        EptCanvas canvas = json.getStage();
        // 绘制画板
        BufferedImage image = ImageUtils.createWhiteBufferImage(canvas.getWidth(), canvas.getHeight());
        // 渲染静态模板
        List<EptTemplateBytes> templateBytes = ImageDrawUtils.shareShape(json.getTemplateList());
        // 绘制动态属性
        try {
            templateBytes.addAll(ImageDrawUtils.dynamicShape(json.getTemplateList(), obj));
            ImageDrawUtils.drawBytesToCanvas(canvas, image, templateBytes);
            return ImgUtil.toBase64DataUri(image, "png");
        } catch (WriterException e) {
            throw new CustomI18nException("other.template.render.err", e);
        } finally {
            System.gc();
        }
    }

    /**
     * @param type 价签模板下载聚合接口 bing:批量绑定模板、import:价签批量导入模板
     * @author HuangYongLang
     */
    @ApiOperation("商品价签批量导入与批量绑定模板下载")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:import')")
    @SuccessHandle(value = 1)
    @GetMapping("/template")
    public Object template(@NotNull String type) {
        SysUser sysUser = tokenService.getLoginUser(ServletUtils.getRequest()).getUser();

        if ("bind".equals(type)) {
            String[] objects = iEptTemplateService.list(new LambdaQueryWrapper<EptTemplate>().eq(EptTemplate::getDeptId, sysUser.getDeptId())).stream().map(EptTemplate::getTemplateName).toArray(String[]::new);

            Map<Integer, String[]> map = new HashMap<>();
            map.put(0, objects);
            return excelCommonService.exportExcelData(null, EptPriceTagBindVo.class, "价签批量绑定模板", map);
        }

        if ("import".equals(type)) {
            String[] station = iEptStationService.list(new LambdaQueryWrapper<EptStation>().eq(EptStation::getDeptId, sysUser.getDeptId())).stream().map(EptStation::getStationNum).toArray(String[]::new);

            String[] resolution = iEptResolutionService.list().stream().map(t -> String.format("%s(%d*%d)", t.getDescription(), t.getWidth(), t.getHeight())).toArray(String[]::new);

            String[] color = new String[]{"黑白红", "黑白黄", "黑白"};

            Map<Integer, String[]> map = new HashMap<>();
            map.put(0, station);
            map.put(2, resolution);
            map.put(3, color);
            return excelCommonService.exportExcelData(null, EptPriceTagInsertVo.class, "价签批量新增模板", map);
        }

        throw new CustomI18nException("other.undef.opera", type);
    }

    /**
     * @param file 文件
     * @param type 价签聚合接口 bing:价签批量绑定、import:价签批量导入
     * @author HuangYongLang
     */
    @SneakyThrows
    @ApiOperation("价签批量绑定、价签批量导入")
    @SuccessHandle(1)
    @PreAuthorize("@ss.hasAnyPermi('priceTag:priceTag:import')")
    @PostMapping("/upload")
    public Object uploadFile(@NotNull MultipartFile file, @NotNull String type) {
        // todo 新版本将废弃，交由下方upgrade处理升级逻辑
        if ("firmware".equals(type)) {
            FileUploadUtils.assertAllowed(file, MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION);
            return upgrade(file, null, null);
        }
        if ("import".equals(type)) {
            SysUser sysUser = tokenService.getLoginUser(ServletUtils.getRequest()).getUser();

            ((Function<byte[], Boolean>) bytes -> {
                List<EptPriceTagInsertVo> list = excelCommonService.parseExcelData(bytes, EptPriceTagInsertVo.class, "价签批量新增");
                if (list.size() == 0) return true;
                // 已有价签
                Map<String, EptPriceTag> mPriceTag = iEptPriceTagService.list().stream().collect(Collectors.toMap(EptPriceTag::getTagCode, t -> t, (v1, v2) -> v1));
                // 基站
                Map<String, Long> mStation = iEptStationService.list().stream().collect(Collectors.toMap(EptStation::getStationNum, EptStation::getStationId, (v1, v2) -> v1));
                // 尺寸
                Map<String, Long> mResolution = iEptResolutionService.list().stream().collect(Collectors.toMap(t -> String.format("%s(%d*%d)", t.getDescription(), t.getWidth(), t.getHeight()), EptResolution::getResolutionId, (v1, v2) -> v2));

                // 过滤掉无效的数据,留下待新增的价签
                List<EptPriceTag> tagList = list.stream().filter(t -> StringUtils.isNotEmpty(t.getColor())).filter(t -> StringUtils.isNotEmpty(t.getTagCode())).filter(t -> mStation.containsKey(t.getStationNum())).filter(t -> mResolution.containsKey(t.getResolution())).map(t -> {
                    EptPriceTag target = new EptPriceTag();
                    target.setTagCode(t.getTagCode());
                    if (mPriceTag.containsKey(t.getTagCode())) {
                        CglibBeanCopierUtils.copyProperties(mPriceTag.get(t.getTagCode()), target);
                    }
                    // 基站
                    target.setStationId(mStation.get(t.getStationNum()));
                    // 尺寸
                    target.setTagResolution(mResolution.get(t.getResolution()));
                    // 颜色
                    target.setTagColor(t.getColor());
                    // 设置所属店铺
                    target.setDeptId(sysUser.getDeptId());

                    return target;
                }).collect(Collectors.toList());

                if (tagList.size() == 0) return true;

                if (!iEptPriceTagService.saveOrUpdateBatch(tagList)) {
                    throw new CustomException(MessageUtils.message("poi.read.batch.parse.err"));
                }
                return true;
            }).apply(file.getBytes());

            return "数据已全部导入成功";
        }

        if ("bind".equals(type)) {
            iEptPriceTagService.bachBindPush(file.getBytes());
            return "批量绑定任务已下发";
        }
        throw new CustomI18nException("other.undef.opera", type);
    }


    /**
     * @param file    固件升级
     * @param id      尺寸ID
     * @param version 固件版本号
     */
    @SneakyThrows
    @ApiOperation("固件升级")
    @SuccessHandle(1)
    @PreAuthorize("@ss.hasAnyPermi('priceTag:priceTag:import')")
    //@PostMapping("/upgrade")
    public Object upgrade(@NotNull MultipartFile file, @NotNull Long id, @NotNull String version) {
        String filename = file.getOriginalFilename();
        if (StringUtils.isBlank(filename)) {
            throw new CustomException("not found upgrade file name!");
        }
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
        // 查询尺寸对应的价签
        String string = strings[0];
        String endstring = string.substring(1);
        String size = string.charAt(0) + (endstring.length() > 0 ? (".") : "") + endstring;
        id = -1L;
        regex = "^" + size + "\\D+";
        pattern = Pattern.compile(regex);
        for (EptResolution t : iEptResolutionService.list()) {
            matcher = pattern.matcher(t.getDescription());
            if (matcher.matches()) {
                id = t.getResolutionId();
                break;
            }
        }
        if (id == -1) {
            throw new CustomException("not found which resolution of file!");
        }
        final String fwVersion = strings[1];
        String rename = "ESL" + group;
        // 存储文件
        String format = Optional.ofNullable(FileUtils.suffixName(filename)).orElse("bin");
        String fileName = rename + "." + format;
        EptFirmware firmware = iEptFirmwareService.lambdaQuery().eq(EptFirmware::getFileName, fileName).oneOpt().orElse(new EptFirmware());
        firmware.setFileName(fileName);
        firmware.setFwVersion(fwVersion);
        firmware.setResolutionId(id);
        // fixme deptId
        FileUtils.writeFile(VanvConfig.getUpgradePath(), rename, format, file.getBytes());
        if (!iEptFirmwareService.saveOrUpdate(firmware)) {
            throw new CustomException("can't not save upgrade file version message to database!");
        }
        List<EptPriceTag> list = iEptPriceTagService.lambdaQuery().eq(EptPriceTag::getTagResolution, id).list();
        Map<Long, List<EptPriceTag>> mMap = list.stream().filter(t -> StringUtils.isNotBlank(t.getTagCode()) && !fileName.equals(t.getFwVersion())).collect(Collectors.groupingBy(EptPriceTag::getStationId));
        List<EptPriceTag> tags = new ArrayList<>();
        int sum = 0;
        // 文件下载地址
        String download = VanvConfig.getHttpPreURL() + Constants.RESOURCE_PREFIX + FileUtils.relativePath(VanvConfig.getUpgradePath(), VanvConfig.getProfile()) + "/" + firmware.getFileName();
        for (Map.Entry<Long, List<EptPriceTag>> entry : mMap.entrySet()) {
            String num = Optional.ofNullable(iEptStationService.getById(entry.getKey())).map(EptStation::getStationNum).orElse(null);
            if (StringUtils.isBlank(num)) continue;
            TagUpgrade upgrade = new TagUpgrade();
            upgrade.setStationNum(num);
            upgrade.setBinUrl(download);
            upgrade.setEptScreenSize(size);
            upgrade.setFwCode(fwVersion);
            List<EptPriceTag> value = entry.getValue();
            sum += value.size();
            upgrade.setTags(value.stream().map(t -> new TagUpgrade.TagsCode(t.getTagCode())).collect(Collectors.toList()));
            log.info("主题：{}  内容:{}", upgrade.sendAddr(), JSON.toJSONString(upgrade, SerializerFeature.NotWriteDefaultValue));
            if (mqttService.send(upgrade.sendAddr(), JSON.toJSONBytes(upgrade, SerializerFeature.NotWriteDefaultValue))) {
                tags.addAll(value.stream().peek(t -> t.setFwVersion(fwVersion)).collect(Collectors.toList()));
            }
        }
        // 更新版本
        iEptPriceTagService.updateBatchById(tags);
        return "TOTAL:" + sum + " UPGRADE:" + tags.size();
    }

    @SuccessHandle(1)
    @ApiOperation("价签保存与下发")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:bind')")
    @PutMapping("/saveAndSend")
    public Object saveAndSend(@RequestBody EptPriceTagVo vo) {
        iEptPriceTagService.bindPush(vo);
        return "SUCCESS";
    }

    @SuccessHandle(1)
    @ApiOperation("价签闪灯")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:query')")
    @GetMapping("/light")
    public Object tagLight(int color, int times, String tagCode) {
        EptPriceTag tag = iEptPriceTagService.lambdaQuery().eq(EptPriceTag::getTagCode, tagCode).one();
        if (tag == null) {
            throw new CustomI18nException("notfound.data.with", tagCode);
        }
        EptStation station = iEptStationService.getById(tag.getStationId());
        if (station == null) {
            throw new CustomI18nException("tag.notfound.station", tagCode);
        }

        FlashLight light = new FlashLight(tag.getTagCode());
        light.setStationNum(station.getStationNum());
        light.setQueueId("" + StrUtils.snowId());
        light.setColorLight(color);
        light.setFlashTimes(times);
        light.setPacketSn(StrUtils.shortId());
        log.info("主题：{}  内容:{}", light.sendAddr(), JSON.toJSONString(light, SerializerFeature.NotWriteDefaultValue));
        mqttService.send(light.sendAddr(), JSON.toJSONBytes(light));

        return "SUCCESS";
    }
}