package com.vanvov.modules.template.controller;

import cn.hutool.core.img.ImgUtil;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.google.zxing.WriterException;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.SecurityUtils;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.paint.ImageUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.Disable;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.annotation.ResourceURL;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.common.domain.EptAttribute;
import com.vanvov.modules.common.domain.EptTemplateSubs;
import com.vanvov.modules.common.service.IModuleService;
import com.vanvov.modules.common.service.RedisCacheManage;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.common.utils.EasyExcelUtils;
import com.vanvov.modules.common.utils.RefUtils;
import com.vanvov.modules.common.utils.ReflectExcelUtils;
import com.vanvov.modules.device.domain.EptMediaDevice;
import com.vanvov.modules.device.service.IEptMediaDeviceService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.modules.template.vo.EptTemplateCopyVo;
import com.vanvov.modules.template.vo.EptTemplateVo;
import com.vanvov.modules.theme.service.IEptThemeComponentService;
import com.vanvov.modules.theme.vo.EptThemeComponentVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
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
    private final IEptResolutionService iEptResolutionService;
    private final IEptTemplateService iEptTemplateService;
    private final IEptThemeComponentService iEptThemeComponentService;
    private final IEptPriceTagService iEptPriceTagService;
    private final IEptMediaDeviceService iEptMediaDeviceService;
    private final RedisCacheService redisCacheService;
    private final ScheduledExecutorService executorService;
    private final TokenService tokenService;
    private final IModuleService iModuleService;

    /**
     * 查询模版
     */
    @Disable
    @PreAuthorize("hasPermission(#baseReq,'template:template:list,template:template:query')")
    @GetMapping("/query")
    public Object query(EptTemplateVo param) {
        if ("0".equals(param.getParams().get("queryType"))) {
            Map<Long, List<EptTemplate>> mTemplate = iEptTemplateService.lambdaQuery()
                    .select(EptTemplate::getTemplateId, EptTemplate::getTemplateName, EptTemplate::getResolutionId)
                    .eq(EptTemplate::getDeptId, SecurityUtils.getDeptId())
                    .list().stream()
                    .collect(Collectors.groupingBy(EptTemplate::getResolutionId));

            return iEptResolutionService.lambdaQuery().select(EptResolution::getResolutionId, EptResolution::getWidth, EptResolution::getHeight, EptResolution::getDescription).list().stream().map(t -> {
                Map<String, Object> map = new HashMap<>();
                map.put("resolutionId", t.getResolutionId());
                map.put("desc", String.format("%s（%d*%d）", t.getDescription().strip(), t.getWidth(), t.getHeight()));
                List<EptTemplate> template = mTemplate.get(t.getResolutionId());
                if (template == null || template.isEmpty()) {
                    map.put("options", null);
                } else {
                    map.put("options", template.stream().map(t1 -> {
                        Map<String, Object> tMap = new HashMap<>();
                        tMap.put("label", t1.getTemplateName());
                        tMap.put("value", t1.getTemplateId());
                        return tMap;
                    }).collect(Collectors.toList()));
                }
                return map;
            }).collect(Collectors.toList());
        }
        return iEptTemplateService.mList(param);
    }

    /**
     * 查询模版
     */
    @Disable
    @ApiOperation("查询模版")
    @ResourceURL
    @PreAuthorize("hasPermission(#baseReq,'template:template:list,template:template:query')")
    @GetMapping("/list")
    public Object list(EptTemplateVo param) {
        return iEptTemplateService.mListPage(param);
    }

    @ApiOperation("模版市场")
    @ResourceURL
    @PreAuthorize("hasPermission(#baseReq,'template:template:list,template:template:query')")
    @GetMapping("/market")
    public Object market(EptTemplateVo param) {
        return iEptTemplateService.templateMarket(param);
    }


    /**
     * 导出模版
     */
    @ApiOperation("导出模版")
    @PreAuthorize("hasAuthority('template:template:export')")
    @GetMapping("/export")
    public void export(HttpServletResponse resp, EptTemplateVo param) {
        // 仅本门店数据
        param.setScope("-");

        List<EptTemplateVo> list = iEptTemplateService.mList(param);
        try (OutputStream out = resp.getOutputStream()) {
            Class<EptTemplateVo> tClass = ReflectExcelUtils.reflectField(EptTemplateVo.class);
            ReflectExcelUtils.makeFieldValue(tClass, list);

            final Locale locale = tokenService.getBrowseLocale();
            String name = MessageUtils.message("filename.template.export", locale);

            byte[] bytes = EasyExcelUtils.exportExcel(list, tClass, "Sheet", null);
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
     * 获取模版详细信息
     */
    @ApiOperation("获取模版详细信息")
    @PreAuthorize("hasAuthority('template:template:query')")
    @GetMapping("/{templateId}")
    public Object getInfo(@NotNull(message = "form.input.key.empty") @PathVariable("templateId") Long id) {
        EptTemplate obj = iEptTemplateService.getById(id);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", id);
        }
        // TODO
        String data = obj.getTemplateData();
        obj.setTemplateData(data.replace("templateResolution", "resolutionId"));

        // 异步缓存
        executorService.schedule(() -> {
            RedisCacheManage<EptTemplate> cacheManage = new RedisCacheManage<>(RedisKey.JSON_REF_TEMPLATE_DATA, redisCacheService);
            cacheManage.writeHashCache(id, obj.getTemplateData());
        }, 500, TimeUnit.MILLISECONDS);
        return obj;
    }

    /**
     * 新增模版
     */
    @ResourceURL
    @GenParamValue
    @ApiOperation("新增模版")
    @PreAuthorize("hasAuthority('template:template:add')")
    @PostMapping
    public Object add(@RequestBody EptTemplateVo vo) {
        if (!iEptTemplateService.addVo(vo, EptTemplate.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 修改模版
     */
    @ResourceURL
    @ApiOperation("修改模版")
    @PreAuthorize("hasAuthority('template:template:edit')")
    @PutMapping
    public Object edit(@RequestBody EptTemplateVo vo) {
        iEptTemplateService.permission(tokenService.getLoginUser(ServletUtils.getRequest()), vo.getTemplateId());
        if (!iEptTemplateService.editVo(vo, EptTemplate.class)) {
            throw new CustomI18nException();
        }

        return vo;
    }

    /**
     * 删除模版
     */
    @ApiOperation("删除模版")
    @PreAuthorize("hasAuthority('template:template:remove')")
    @DeleteMapping("/{templateIds}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable Long[] templateIds) {
        iEptTemplateService.permissions(tokenService.getLoginUser(ServletUtils.getRequest()), templateIds);
        iEptTemplateService.relations(templateIds);
        if (!iEptTemplateService.removeByIds(Arrays.asList(templateIds))) {
            throw new CustomI18nException();
        }
        RedisCacheManage<EptTemplate> cacheManage = new RedisCacheManage<>(RedisKey.JSON_REF_TEMPLATE_DATA, redisCacheService);
        System.out.println("delete redis cache size: " + cacheManage.deleteHashCache(templateIds));
        // 解绑模版
        RefUtils.refObject(iEptPriceTagService, EptPriceTag::getTemplateId, templateIds);
        RefUtils.refObject(iEptMediaDeviceService, EptMediaDevice::getTemplateId, templateIds);
        return "SUCCESS";
    }

    /**
     * 模板效果预览
     *
     * @param object 模板JSON数据
     */
    @SuccessHandle
    @ApiOperation("模板预览")
    @PreAuthorize("hasAuthority('template:template:add')")
    @PostMapping(value = {"preview", "/previewTpl"})
    public Object previewTemplate(@RequestBody JSONObject object) {
        EptTemplateSubs subs = object.getObject("stage", EptTemplateSubs.class);

        Map<String, Long> map = iModuleService.refScreenGoods(object.getJSONObject("stage"), true);

        return iModuleService.multi(subs, map, t -> ImgUtil.toBase64DataUri(t, ImgUtil.IMAGE_TYPE_PNG));
    }

    /**
     * 统计模板下绑定价签个数
     *
     * @param id 模板ID
     */
    @SuccessHandle
    @ApiOperation("模版-统计已绑定价签数量")
    @PreAuthorize("hasAuthority('priceTag:priceTag:bind')")
    @GetMapping("/getBoundCount")
    public Object getBoundCount(@NotNull(message = "form.input.key.empty") @RequestParam("templateId") Long id) {
        LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<EptPriceTag>().eq(EptPriceTag::getTemplateId, id);
        LambdaQueryWrapper<EptMediaDevice> queryWrapper = new LambdaQueryWrapper<EptMediaDevice>().eq(EptMediaDevice::getTemplateId, id);
        return iEptPriceTagService.count(wrapper) + iEptMediaDeviceService.count(queryWrapper);
    }

    /**
     * 拖拽，生成、预览
     */
    @SuccessHandle
    @ApiOperation("拖拽，生成、条形码")
    @PreAuthorize("hasAuthority('template:template:add')")
    @PostMapping("/previewBarCode")
    public Object previewBarCode(@NotEmpty(message = "barcode data not be null") @RequestBody EptAttribute attribute) {
        BufferedImage bufferedImage;
        try {
            bufferedImage = ImageUtils.drawBarCode(attribute);
        } catch (WriterException e) {
            throw new CustomI18nException("template.draw.barcode.invalid", e);
        }
        return bufferedImage == null ? "#" : ImgUtil.toBase64DataUri(bufferedImage, ImgUtil.IMAGE_TYPE_PNG);
    }

    /**
     * 拖拽，生成、二维码
     */
    @SuccessHandle
    @ApiOperation("拖拽，生成、预览二维码")
    @PreAuthorize("hasAuthority('template:template:add')")
    @PostMapping("/previewQrCode")
    public Object previewQrCode(@NotEmpty(message = "qrcode data not be null") @RequestBody EptAttribute attribute) {
        BufferedImage bufferedImage;
        try {
            bufferedImage = ImageUtils.drawQRCode(attribute);
        } catch (WriterException e) {
            throw new CustomI18nException("template.draw.qrcode.invalid", e);
        }
        return bufferedImage == null ? "#" : ImgUtil.toBase64DataUri(bufferedImage, ImgUtil.IMAGE_TYPE_PNG);
    }

    /**
     * 保存或更新模板
     */
    @SuccessHandle
    @ApiOperation("保存模板")
    @PreAuthorize("hasAuthority('template:template:add')")
    @PostMapping("/saveTpl")
    public Object saveTemplate(@RequestParam(required = false, defaultValue = "false") Boolean immediately,
                               @NotEmpty(message = "template not be empty!") @RequestBody JSONObject jo) {
        if (jo.getJSONObject("stage").getBooleanValue("lcd", false)) {
            return iEptThemeComponentService.saveTemplate(new EptThemeComponentVo(), jo, immediately);
        }
        return iEptTemplateService.saveTemplate(new EptTemplateVo(), jo, immediately);
    }

    @SuccessHandle
    @ApiOperation("同尺寸次级模版")
    @PreAuthorize("hasAuthority('template:template:add')")
    @GetMapping("refOptions")
    public Object refTemplateList(EptTemplateVo param) {
        LambdaQueryWrapper<EptTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptTemplate::getResolutionId, EptTemplate::getDeptId, EptTemplate::getSplit, EptTemplate::getAlias).eq(EptTemplate::getTemplateId, param.getTemplateId());
        EptTemplate template = iEptTemplateService.getOne(wrapper);
        if (template == null) {
            return new ArrayList<>();
        }

        EptTemplateVo vo = new EptTemplateVo();
        vo.setResolutionId(template.getResolutionId());
        vo.setDeptId(template.getDeptId());
        vo.setMajor("1");
        vo.setSplit(StringUtils.isBlank(template.getSplit()) ? "0" : template.getSplit());
        vo.setAlias(StringUtils.isBlank(template.getAlias()) ? "a" : template.getAlias());

        return iEptTemplateService.mList(vo).stream().map(t -> {
            Map<String, Object> tMap = new HashMap<>();
            tMap.put("label", t.getTemplateName());
            tMap.put("value", t.getTemplateId());
            return tMap;
        }).collect(Collectors.toList());
    }

    @SuccessHandle
    @ApiOperation("复制模版")
    @PreAuthorize("hasAuthority('template:template:edit')")
    @PostMapping("copy")
    public Object copyTemplate(@RequestBody EptTemplateCopyVo vo) {
        return iEptTemplateService.copyTemplate(vo);
    }
}