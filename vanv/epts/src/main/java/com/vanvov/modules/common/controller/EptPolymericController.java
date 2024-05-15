package com.vanvov.modules.common.controller;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.device.domain.EptMediaDevice;
import com.vanvov.modules.device.service.IEptMediaDeviceService;
import com.vanvov.modules.device.vo.EptMediaDeviceVo;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.priceTag.vo.EptPriceTagVo;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotNull;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/5/14
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/groups/tag/api")
public class EptPolymericController {
    private final TokenService tokenService;

    private final IEptPriceTagService iEptPriceTagService;

    private final IEptMediaDeviceService iEptMediaDeviceService;

    private final IEptResolutionService iEptResolutionService;

    /**
     * 设备型号识别
     *
     * @param string 设备编号
     */
    private String deviceModelIdentify(String string) {
        if (StrUtils.isNewCodeRule(string)) {
            return string.substring(3, 6);
        }
        LambdaQueryWrapper<EptMediaDevice> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptMediaDevice::getMediaId).eq(EptMediaDevice::getMediaId, string);
        if (iEptMediaDeviceService.count(wrapper) > 0) return "101";

        LambdaQueryWrapper<EptPriceTag> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(EptPriceTag::getResolutionId).eq(EptPriceTag::getTagCode, string);
        EptPriceTag one = iEptPriceTagService.getOne(queryWrapper);
        if (one == null) {
            throw new CustomI18nException("data.queue.empty", string);
        }
        LambdaQueryWrapper<EptResolution> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.select(EptResolution::getCode).eq(EptResolution::getResolutionId, one.getResolutionId());
        EptResolution resolution = iEptResolutionService.getOne(lambdaQueryWrapper);
        if (resolution == null) {
            throw new CustomI18nException("tag.parse.mode.failed", string);
        }
        return resolution.getCode();
    }

    /**
     * 根据价签编码获取价签管理详细信息
     *
     * @param tagCode 价签编码
     */
    @SuccessHandle
    @ApiOperation("价签详细")
    @PreAuthorize("hasPermission(#baseReq,'priceTag:priceTag:query,media:device:query')")
    @GetMapping("/getTagInfoByCode")
    public Object getTagInfoByCode(HttpServletRequest request, @NotNull(message = "tag.code.empty") String tagCode) {
        // 型号提取
        String string = deviceModelIdentify(tagCode);
        // LCD
        if ("101".equals(string)) {
            return iEptMediaDeviceService.getInfoByCode(request, tagCode);
        }
        return iEptPriceTagService.getInfoByCode(request, tagCode);
    }

    @SuccessHandle(false)
    @PostMapping("unbound")
    public Object unbound(@RequestBody JSONObject jo) {
        String tagCode = jo.getString("tagCode");
        // 型号提取
        String string = deviceModelIdentify(tagCode);
        // LCD
        if ("101".equals(string)) {
            EptMediaDeviceVo vo = new EptMediaDeviceVo();
            vo.setMediaId(tagCode);
            iEptMediaDeviceService.unbound(vo);
        } else {
            EptPriceTagVo vo = new EptPriceTagVo();
            vo.setTagCode(tagCode);
            iEptPriceTagService.unbound(vo);
        }
        return "SUCCESS";
    }

    @SuccessHandle(false)
    @ApiOperation("保存与下发")
    @PutMapping("bound")
    public Object bound(HttpServletRequest request, @RequestBody JSONObject jo) {
        String tagCode = jo.getString("tagCode");
        String string = deviceModelIdentify(tagCode);
        // LCD
        if ("101".equals(string)) {
            EptMediaDeviceVo vo = new EptMediaDeviceVo();
            vo.setMediaId(tagCode);
            vo.setTemplateId(jo.getLong("templateId"));
            vo.setRef(jo.getJSONArray("goodsList"));
            iEptMediaDeviceService.permission(tokenService.getLoginUser(request), tagCode);
            iEptMediaDeviceService.bound(vo);
        } else {
            LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(EptPriceTag::getTagId).eq(EptPriceTag::getTagCode, tagCode);
            EptPriceTag priceTag = iEptPriceTagService.getOne(wrapper);
            if (priceTag == null) {
                throw new CustomI18nException("data.queue.empty", tagCode);
            }
            EptPriceTagVo vo = new EptPriceTagVo();
            vo.setTagId(priceTag.getTagId());
            vo.setTemplateId(jo.getLong("templateId"));
            vo.setRef(jo.getJSONArray("goodsList"));
            vo.setStationId(jo.getLong("stationId"));
            iEptPriceTagService.permission(tokenService.getLoginUser(request), vo.getTagId());
            iEptPriceTagService.bound(vo);
        }
        return "SUCCESS";
    }
}
