package com.vanvov.modules.priceTag.controller;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.google.zxing.WriterException;
import com.vanvov.common.annotation.Log;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.enums.BusinessType;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.exception.file.InvalidExtensionException;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.file.FileUploadUtils;
import com.vanvov.common.utils.file.ImageDrawUtils;
import com.vanvov.common.utils.file.MimeTypeUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.config.ServerConfig;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.priceTag.vo.EptPriceTagVo;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.modules.v2.common.annotation.SuccessHandle;
import com.vanvov.modules.v2.common.mqtt.service.SendService;
import com.vanvov.modules.v2.common.service.ExcelCommonService;
import com.vanvov.modules.v2.common.utils.EasyExcelUtils;
import com.vanvov.modules.v2.common.utils.GoodsUtils;
import com.vanvov.modules.v2.excel.LambdaExecute;
import com.vanvov.modules.v2.excel.vo.EptPriceTagBindVo;
import com.vanvov.modules.v2.excel.vo.EptPriceTagInsertVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.awt.image.BufferedImage;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 价签控制器
 * @date 2022-12-25
 */

@Api(value = "价签控制器", tags = {"价签管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/priceTag/priceTag")
public class EptPriceTagController {
    private final IEptPriceTagService iEptPriceTagService;
    private final IEptStationService iEptStationService;
    private final IEptResolutionService iEptResolutionService;
    private final IEptTemplateService templateService;

    private final IEptGoodsService goodsService;
    private final ExcelCommonService excelCommonService;
    private final SendService sendService;
    private final ServerConfig serverConfig;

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
            String name = "/" + UUID.randomUUID() + "_价签.xlsx";
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
        } catch (IOException e) {
            throw new CustomException("仓库数据导出失败");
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
            throw new CustomException("没有查询到与[" + tagId + "]相关的价签");
        }
        return obj;
    }

    /**
     * 新增价签
     */
    @ApiOperation("新增价签")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:add')")
    @PostMapping
    public Object add(@RequestBody EptPriceTagVo vo) {
        EptPriceTag target = new EptPriceTag();
        BeanUtils.copyProperties(vo, target);
        if (!iEptPriceTagService.save(target)) {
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
        EptPriceTag target = new EptPriceTag();
        BeanUtils.copyProperties(vo, target);
        if (!iEptPriceTagService.updateById(target)) {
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
     * @return
     */
    @SuccessHandle
    @ApiOperation("获取价签管理详细信息（根据价签编码）")
    @GetMapping("/getTagInfoByCode")
    public Object getTagInfoByCode(@NotNull(message = "价签编码不能为空") String tagCode) {

        EptPriceTag tag = iEptPriceTagService.lambdaQuery().eq(EptPriceTag::getTagCode, tagCode).one();
        if (tag == null) {
            throw new CustomException("没用查询到与[" + tagCode + "]相关的价签");
        }

        EptPriceTagVo vo = new EptPriceTagVo();
        BeanUtils.copyProperties(tag, vo);
        if (vo.getGoodsId() != null) {
            goodsService.lambdaQuery().select(EptGoods::getGoodsName).eq(EptGoods::getGoodsId, vo.getGoodsId()).oneOpt().ifPresent(t -> vo.setGoodsName(t.getGoodsName()));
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
    public Object tplGoodsEPTTie(@NotNull(message = "模板标识参数必需") @RequestParam("templateId") Long tplId, @NotNull(message = "商品标识参数必需") @RequestParam("goodsId") Long goodsId) throws IOException, NoSuchFieldException, WriterException, IllegalAccessException {
        EptTemplate template = templateService.getById(tplId);
        String data = template.getTemplateData();
        if (data == null || !data.startsWith("{")) {
            throw new CustomException("无效的模板数据");
        }
        JSONObject object = JSONObject.parseObject(data);

        EptGoods goods = goodsService.getById(goodsId);
        if (goods == null) throw new CustomException("请先选定绑定商品后再执行操作");

        Map<String, Object> obj = SpringUtils.getBean(GoodsUtils.class).goodsExpands(goods);

        // 渲染静态模板
        BufferedImage image = ImageDrawUtils.json2image(object, false);
        // 绘制动态属性
        ImageDrawUtils.json2image(ImageDrawUtils.json2templates(object), obj, image);

        String strPreviewImageURL = ImageDrawUtils.imageToUrl(image);
        if (strPreviewImageURL != null) {
            strPreviewImageURL = serverConfig.getUrlInIP() + strPreviewImageURL;

            return strPreviewImageURL; //绑定成功，返回字符串（价签图片url）
        }
        throw new CustomException(String.format("%d-%d绑定失败（指定的模板和/或商品可能无效）！", tplId, goodsId));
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
        if ("bind".equals(type)) {
            return LambdaExecute.download(() -> {
                String[] objects = templateService.list().stream().map(EptTemplate::getTemplateName).toArray(String[]::new);

                Map<Integer, String[]> map = new HashMap<>();
                map.put(0, objects);

                return excelCommonService.exportExcelData(null, EptPriceTagBindVo.class, "价签批量绑定模板", map);
            });
        }

        if ("import".equals(type)) {
            return LambdaExecute.download(() -> {
                String[] station = iEptStationService.list().stream().map(EptStation::getStationNum).toArray(String[]::new);

                String[] resolution = iEptResolutionService.list().stream().map(t -> String.format("%s(%d*%d)", t.getDescription(), t.getWidth(), t.getHeight())).toArray(String[]::new);

                String[] color = new String[]{"黑白红", "黑白黄", "黑白"};

                Map<Integer, String[]> map = new HashMap<>();
                map.put(0, station);
                map.put(2, resolution);
                map.put(3, color);

                return excelCommonService.exportExcelData(null, EptPriceTagInsertVo.class, "价签批量新增模板", map);
            });
        }

        throw new CustomException("未定义的操作[" + type + "]");
    }

    /**
     * @param file 文件
     * @param type 价签聚合接口 firmware:固件 bing:价签批量绑定、import:价签批量导入
     * @author HuangYongLang
     */
    @ApiOperation("硬件升级、价签批量绑定、价签批量导入")
    @SuccessHandle
    @PreAuthorize("@ss.hasAnyPermi('priceTag:priceTag:import')")
    @PostMapping("/upload")
    public Object uploadFile(@NotNull MultipartFile file, @NotNull String type) throws IOException {
        if ("firmware".equals(type)) {
            String baseDir = VanvConfig.getProfile();
            String filename = LocalDateTimeUtil.format(LocalDate.now(), "yyyyMMdd") + ".bin";
            try {
                return serverConfig.getUrl() + FileUploadUtils.upload(baseDir, file, MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION, "upgrade", filename);
            } catch (IOException | InvalidExtensionException e) {
                throw new CustomException("升级文件上传错误");
            }
        }

        if ("import".equals(type)) {
            LambdaExecute.parse(bytes -> {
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
                        BeanUtils.copyProperties(mPriceTag.get(t.getTagCode()), target);
                    }
                    // 基站
                    target.setStationId(mStation.get(t.getStationNum()));
                    // 尺寸
                    target.setTagResolution(mResolution.get(t.getResolution()));
                    // 颜色
                    target.setTagColor(t.getColor());

                    return target;
                }).collect(Collectors.toList());

                if (tagList.size() == 0) return true;

                if (!iEptPriceTagService.saveOrUpdateBatch(tagList)) {
                    throw new CustomException(MessageUtils.message("poi.export.price.parse.error"));
                }
                return true;

            }, file.getBytes());

            return "数据已全部导入成功";
        }

        if ("bind".equals(type)) {
            sendService.bachBindExcel(file.getBytes());
            return "批量绑定任务已下发";
        }

        throw new CustomException("未定义的操作[" + type + "]");
    }

    @ApiOperation("价签保存与下发")
    @PreAuthorize("@ss.hasPermi('priceTag:priceTag:bind')")
    @PutMapping("/saveAndSend")
    public Object saveAndSend(@RequestBody EptPriceTag obj) {
        // todo
        SpringUtils.getBean(SendService.class).tagPriceUpdate(obj);

        return "SUCCESS";

    }
}
