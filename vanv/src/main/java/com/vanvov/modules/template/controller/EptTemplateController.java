package com.vanvov.modules.template.controller;

import cn.hutool.core.img.ImgUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.zxing.WriterException;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.paint.ImageUtils;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.common.domain.EptAttribute;
import com.vanvov.modules.common.domain.EptTemplateJson;
import com.vanvov.modules.common.service.IModuleService;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.common.utils.EasyExcelUtils;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.modules.template.vo.EptTemplateVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.awt.image.BufferedImage;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 模版控制器
 * @date 2022-12-23
 */

@Api(value = "模版控制器", tags = {"模版管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/template/template")
public class EptTemplateController {
    private final IEptTemplateService iEptTemplateService;
    private final IEptPriceTagService iEptPriceTagService;
    private final RedisCacheService redisCacheService;
    private final ScheduledExecutorService executorService;
    private final IModuleService iModuleService;

    /**
     * 查询模版
     */
    @ApiOperation("查询模版")
    @PreAuthorize("@ss.hasPermi('template:template:list')")
    @GetMapping("/list")
    public Object list(EptTemplateVo param) {
        return iEptTemplateService.mListPage(param);
    }

    /**
     * 导出模版
     */
    @ApiOperation("导出模版")
    @PreAuthorize("@ss.hasPermi('template:template:export')")
    @GetMapping("/export")
    public Object export(EptTemplateVo param) {
        List<EptTemplateVo> list = iEptTemplateService.mList(param);
        try {
            byte[] bytes = EasyExcelUtils.exportExcel(list, EptTemplateVo.class, "模版", null);
            String name = UUID.randomUUID() + "_模版.xlsx";
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
        } catch (IOException e) {
            throw new CustomException("template data export failed");
        }
    }

    /**
     * 获取模版详细信息
     */
    @ApiOperation("获取模版详细信息")
    @PreAuthorize("@ss.hasPermi('template:template:query')")
    @GetMapping("/{templateId}")
    public Object getInfo(@NotNull(message = "id not be null") @PathVariable("templateId") Long id) {
        EptTemplate obj = iEptTemplateService.getById(id);
        if (obj == null) {
            throw new CustomI18nException("notfound.data.with", id);
        }
        // 异步缓存
        executorService.schedule(() -> redisCacheService.setObjectCache(RedisKey.TEMPLATE_CACHE + id, JSON.parseObject(obj.getTemplateData())), 500, TimeUnit.MILLISECONDS);
        return obj;
    }

    /**
     * 新增模版
     */
    @GenParamValue(scope = true)
    @ApiOperation("新增模版")
    @PreAuthorize("@ss.hasPermi('template:template:add')")
    @PostMapping
    public Object add(@RequestBody EptTemplateVo vo) {
        if (!iEptTemplateService.addVo(vo, EptTemplate.class)) {
            throw new CustomException("template add failed");
        }
        return vo;
    }

    /**
     * 修改模版
     */
    @ApiOperation("修改模版")
    @PreAuthorize("@ss.hasPermi('template:template:edit')")
    @PutMapping
    public Object edit(@RequestBody EptTemplateVo vo) {
        if (!iEptTemplateService.editVo(vo, EptTemplate.class)) {
            throw new CustomException("template update failed");
        }
        return vo;
    }

    /**
     * 删除模版
     */
    @ApiOperation("删除模版")
    @PreAuthorize("@ss.hasPermi('template:template:remove')")
    @DeleteMapping("/{templateIds}")
    public Object remove(@NotEmpty(message = "template id not be null") @PathVariable Long[] templateIds) {
        if (!iEptTemplateService.removeByIds(Arrays.asList(templateIds))) {
            throw new CustomException("template delete failed");
        }
        Set<String> strings = Arrays.stream(templateIds).map(t -> RedisKey.TEMPLATE_CACHE + t).collect(Collectors.toSet());
        System.out.println("delete redis cache size: " + redisCacheService.deleteObject(strings));
        // 解绑
        iEptPriceTagService.refObject(EptPriceTag::getTemplateId, templateIds);
        return "template deleted";
    }

    /**
     * 模板效果预览
     *
     * @param json 模板原始数据
     */
    @SuccessHandle
    @ApiOperation("模板预览")
    @PreAuthorize("@ss.hasPermi('template:template:add')")
    @PostMapping("/previewTpl")
    public Object previewTemplate(@RequestBody EptTemplateJson json) {
        return iModuleService.render(json, t -> ImgUtil.toBase64DataUri(t, ImgUtil.IMAGE_TYPE_PNG));
    }

    /**
     * 拖拽，生成、预览
     */
    @SuccessHandle
    @ApiOperation("拖拽，生成、条形码")
    @PreAuthorize("@ss.hasPermi('template:template:add')")
    @PostMapping("/previewBarCode")
    public Object previewBarCode(@NotEmpty(message = "barcode data not be null") @RequestBody EptAttribute attribute) {
        BufferedImage bufferedImage;
        try {
            bufferedImage = ImageUtils.drawBarCode(attribute);
        } catch (WriterException e) {
            throw new CustomI18nException("template.draw.barcode.err", e);
        }
        return ImgUtil.toBase64DataUri(bufferedImage, ImgUtil.IMAGE_TYPE_PNG);
    }

    /**
     * 拖拽，生成、二维码
     */
    @SuccessHandle
    @ApiOperation("拖拽，生成、预览二维码")
    @PreAuthorize("@ss.hasPermi('template:template:add')")
    @PostMapping("/previewQrCode")
    public Object previewQrCode(@NotEmpty(message = "qrcode data not be null") @RequestBody EptAttribute attribute) {
        BufferedImage bufferedImage;
        try {
            bufferedImage = ImageUtils.drawQRCode(attribute);
        } catch (WriterException e) {
            throw new CustomI18nException("template.draw.qrcode.err", e);
        }
        return ImgUtil.toBase64DataUri(bufferedImage, ImgUtil.IMAGE_TYPE_PNG);
    }

    /**
     * 保存或更新模板
     */
    @SuccessHandle
    @ApiOperation("保存模板")
    @PreAuthorize("@ss.hasPermi('template:template:add')")
    @PostMapping("/saveTpl")
    public Object saveTemplate(@NotEmpty(message = "template not be empty!") @RequestBody JSONObject jo) {
        return iEptTemplateService.saveTemplate(new EptTemplateVo(), jo);
    }

    /**
     * 更新模板
     */
    @SuccessHandle
    @ApiOperation("修改模板-批量更新")
    @PreAuthorize("@ss.hasPermi('template:template:edit')")
    @PutMapping("/batchUpdateByTpl")
    public Object updateTemplate(@NotEmpty(message = "template not be empty!") @RequestBody JSONObject jo) {
        return iEptTemplateService.saveTemplate(new EptTemplateVo(), jo);
    }

    @GenParamValue
    @SuccessHandle
    @ApiOperation("复制列表")
    @PreAuthorize("@ss.hasPermi('template:template:list')")
    @GetMapping("copyList")
    public Object cTemplateList(EptTemplateVo param) {
        return iEptTemplateService.copyTemplateList(param);
    }

    @SuccessHandle
    @ApiOperation("复制模版")
    @PreAuthorize("@ss.hasPermi('template:template:edit')")
    @PostMapping("copy")
    public Object copyTemplate(@RequestBody List<String> templateIds) {
        return iEptTemplateService.copyTemplate(new EptTemplateVo(), templateIds.toArray(String[]::new));
    }
}