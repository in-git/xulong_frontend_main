package com.vanvov.modules.template.controller;

import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.google.zxing.WriterException;
import com.vanvov.common.annotation.Log;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.enums.BusinessType;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.file.ImageDrawUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.json.EptBarCode;
import com.vanvov.modules.template.json.EptCanvas;
import com.vanvov.modules.template.json.EptQrCode;
import com.vanvov.modules.template.json.EptTemplateJson;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.modules.template.vo.EptTemplateVo;
import com.vanvov.modules.v2.common.annotation.SuccessHandle;
import com.vanvov.modules.v2.common.mqtt.service.SendService;
import com.vanvov.modules.v2.common.utils.EasyExcelUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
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
import java.util.UUID;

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
            String name = "/" + UUID.randomUUID() + "_模版.xlsx";
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
        } catch (IOException e) {
            throw new CustomException("仓库数据导出失败");
        }
    }

    /**
     * 获取模版详细信息
     */
    @ApiOperation("获取模版详细信息")
    @PreAuthorize("@ss.hasPermi('template:template:query')")
    @GetMapping("/{templateId}")
    public Object getInfo(@NotNull(message = "主键不能为空") @PathVariable("templateId") Long templateId) {
        EptTemplate obj = iEptTemplateService.getById(templateId);
        if (obj == null) {
            throw new CustomException("没有查询到与[" + templateId + "]相关的模版");
        }
        return obj;
    }

    /**
     * 新增模版
     */
    @ApiOperation("新增模版")
    @PreAuthorize("@ss.hasPermi('template:template:add')")
    @PostMapping
    public Object add(@RequestBody EptTemplateVo vo) {
        EptTemplate target = new EptTemplate();
        BeanUtils.copyProperties(vo, target);
        if (!iEptTemplateService.save(target)) {
            throw new CustomException("模版添加失败");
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
        EptTemplate target = new EptTemplate();
        BeanUtils.copyProperties(vo, target);
        if (!iEptTemplateService.updateById(target)) {
            throw new CustomException("模版修改失败");
        }
        return vo;
    }

    /**
     * 删除模版
     */
    @ApiOperation("删除模版")
    @PreAuthorize("@ss.hasPermi('template:template:remove')")
    @Log(title = "模版", businessType = BusinessType.DELETE)
    @DeleteMapping("/{templateIds}")
    public Object remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] templateIds) {
        if (!iEptTemplateService.removeByIds(Arrays.asList(templateIds))) {
            throw new CustomException("模版删除失败");
        }
        return "模版删除成功";
    }

    /**
     * 模板效果预览
     */
    @SuccessHandle
    @ApiOperation("模板预览")
    @PreAuthorize("@ss.hasPermi('template:template:add')")
    @Log(title = "模板管理", businessType = BusinessType.INSERT)
    @PostMapping("/previewTpl")
    public Object previewTpl(@NotEmpty(message = "模板定义数据不能为空") @RequestBody JSONObject json) {
        BufferedImage image;
        try {
            image = ImageDrawUtils.json2image(json, true);
        } catch (Exception e) {
            throw new CustomException("图像绘制失败", e);
        }
        return ImgUtil.toBase64DataUri(image, ImgUtil.IMAGE_TYPE_PNG);
    }

    /**
     * 拖拽，生成、预览
     */
    @SuccessHandle
    @ApiOperation("拖拽，生成、条形码")
    @PreAuthorize("@ss.hasPermi('template:template:add')")
    @Log(title = "模板管理", businessType = BusinessType.OTHER)
    @PostMapping("/previewBarCode")
    public Object previewBarCode(@NotEmpty(message = "条形码定义数据不能为空") @RequestBody EptBarCode json) {
        BufferedImage bufferedImage;
        try {
            bufferedImage = ImageDrawUtils.drawBarCode(json);
        } catch (WriterException e) {
            throw new CustomException("条形码绘制失败", e);
        }
        return ImgUtil.toBase64DataUri(bufferedImage, ImgUtil.IMAGE_TYPE_PNG);
    }

    /**
     * 拖拽，生成、二维码
     */
    @SuccessHandle
    @ApiOperation("拖拽，生成、预览二维码")
    @PreAuthorize("@ss.hasPermi('template:template:add')")
    @Log(title = "模板管理", businessType = BusinessType.OTHER)
    @PostMapping("/previewQrCode")
    public Object previewQrCode(@NotEmpty(message = "二维码定义数据不能为空") @RequestBody EptQrCode json) {
        BufferedImage bufferedImage;
        try {
            bufferedImage = ImageDrawUtils.drawQRCode(json);
        } catch (WriterException e) {
            throw new CustomException("二维码绘制失败", e);
        }
        return ImgUtil.toBase64DataUri(bufferedImage, ImgUtil.IMAGE_TYPE_PNG);
    }

    /**
     * 绘制模板保存或更新
     */
    @SuccessHandle
    @ApiOperation("保存模板")
    @PreAuthorize("@ss.hasPermi('template:template:add')")
    @PostMapping("/saveTpl")
    public Object saveTemplate(@NotEmpty(message = "模板定义数据不能为空") @RequestBody JSONObject data) throws IOException, NoSuchFieldException, WriterException, IllegalAccessException {
        EptTemplateJson value = JSON.parseObject(data.toJSONString(), EptTemplateJson.class);
        EptCanvas stage = value.getStage();
        if (stage == null) {
            throw new CustomException("缺少画布数据");
        }
        if (StringUtils.isBlank(stage.getName())) {
            throw new CustomException("请输入模板名称");
        }
        if (stage.getResolutionId() == null || stage.getResolutionId().length() == 0) {
            throw new CustomException("请选择模板尺寸");
        }
        if (StringUtils.isBlank(stage.getTemplateColor())) {
            throw new CustomException("请选择模板颜色");
        }
        if (StringUtils.isBlank(stage.getSrc())) {
            throw new CustomException("预览数据为NULL");
        }
        // 模板ID,用于判断更新还是新增
        Long id = stage.getId();
        // 模板名称，判断是否已存在
        int count = iEptTemplateService.count(new LambdaQueryWrapper<EptTemplate>().eq(EptTemplate::getTemplateName, stage.getName()));
        // 模板名称已存在
        if (count > 0 && id == null) {
            throw new CustomException("模板名称已存在[" + stage.getName() + "]");
        }
        // 更新或生成ID
        id = id == null ? IdUtil.getSnowflake(1, 1).nextId() : id;
        // 生成预览图
        BufferedImage image = ImageDrawUtils.json2image(data, true);

        EptTemplate template = new EptTemplate();

        template.setTemplateId(id);
        template.setTemplateName(stage.getName());
        template.setTemplateResolution(Long.valueOf(stage.getResolutionId()));
        template.setTemplateColor(stage.getDeviceColor());
        template.setScale(stage.getScale());
        if (count == 0) {
            template.setTemplateStatus("0");
        }
        template.setTemplateData(data.toJSONString());

        template.setPreview(ImgUtil.toBase64DataUri(image, ImageDrawUtils.IMAGE_FORMAT));

        if (!iEptTemplateService.saveOrUpdate(template)) {
            throw new CustomException("模板添加/更新失败");
        }
        return template;
    }

    /**
     * 批量更新
     */
    @SuccessHandle
    @ApiOperation("修改模板-批量更新")
    @PreAuthorize("@ss.hasPermi('template:template:edit')")
    @PutMapping("/batchUpdateByTpl")
    public Object batchUpdateByTpl(@NotEmpty(message = "模板定义数据不能为空") @RequestBody JSONObject data) {
        // todo 待迁移
        SpringUtils.getBean(SendService.class).templateBachUpdate(data);
        return "SUCCESS";
    }
}
