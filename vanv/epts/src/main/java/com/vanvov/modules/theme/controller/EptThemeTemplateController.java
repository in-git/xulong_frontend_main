package com.vanvov.modules.theme.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.common.service.IMediaService;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.device.domain.EptMediaDevice;
import com.vanvov.modules.device.service.IEptMediaDeviceService;
import com.vanvov.modules.theme.domain.EptThemeTemplate;
import com.vanvov.modules.theme.service.IEptThemeTemplateService;
import com.vanvov.modules.theme.vo.EptThemeTemplateVo;
import io.swagger.annotations.Api;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;

/**
 * @author vanv
 * @version 1.0
 * @description 主题模板控制器
 * @date 2024-05-30
 */

@Api(value = "主题模板控制器", tags = {"主题模板管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/theme/template")
public class EptThemeTemplateController {
    private final IMediaService iMediaService;
    private final IEptMediaDeviceService iEptMediaDeviceService;
    private final IEptThemeTemplateService iEptThemeTemplateService;

    /**
     * 查询主题模板
     */
    @PreAuthorize("hasPermission(#baseReq,'theme:template:list,theme:template:query')")
    @GetMapping("/list")
    public Object list(EptThemeTemplateVo param) {
        return iEptThemeTemplateService.mListPage(param);
    }

    /**
     * 获取主题模板详细信息
     */
    @PreAuthorize("hasAuthority('theme:template:query')")
    @GetMapping("/{themeId}")
    public Object getInfo(@NotNull(message = "form.input.key.empty") @PathVariable("themeId") Long themeId) {
        EptThemeTemplate obj = iEptThemeTemplateService.getById(themeId);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", themeId);
        }
        return obj;
    }

    /**
     * 新增主题模板
     */
    @GenParamValue
    @PreAuthorize("hasAuthority('theme:template:add')")
    @PostMapping
    public Object add(@RequestBody EptThemeTemplateVo vo) {
        vo.setThemeId(StrUtils.snowId());
        vo.setImgSrc(iEptMediaDeviceService.render(CglibBeanCopierUtils.copyProperties(vo, EptThemeTemplate.class)));
        if (!iEptThemeTemplateService.addVo(vo, EptThemeTemplate.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 修改主题模板
     */
    @PreAuthorize("hasAuthority('theme:template:edit')")
    @PutMapping
    public Object edit(@RequestBody EptThemeTemplateVo vo) {
        vo.setImgSrc(iEptMediaDeviceService.render(CglibBeanCopierUtils.copyProperties(vo, EptThemeTemplate.class)));
        if (!iEptThemeTemplateService.editVo(vo, EptThemeTemplate.class)) {
            throw new CustomI18nException();
        }
        // 关联下发
        EptThemeTemplate theme = CglibBeanCopierUtils.copyProperties(vo, EptThemeTemplate.class);
        iMediaService.issued(theme);
        return vo;
    }

    /**
     * 删除主题模板
     */
    @PreAuthorize("hasAuthority('theme:template:remove')")
    @DeleteMapping("/{themeIds}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable Long[] themeIds) {
        iEptThemeTemplateService.relations(themeIds);
        if (!iEptThemeTemplateService.removeByIds(Arrays.asList(themeIds))) {
            throw new CustomI18nException();
        }
        return "SUCCESS";
    }

    /**
     * 主题关联设备个数
     *
     * @param id 主题ID
     */
    @SuccessHandle
    @PreAuthorize("hasAuthority('priceTag:priceTag:bind')")
    @GetMapping("/getBoundCount")
    public Object getBoundCount(@NotNull(message = "form.input.key.empty") @RequestParam("themeId") Long id) {
        LambdaQueryWrapper<EptMediaDevice> wrapper = new LambdaQueryWrapper<EptMediaDevice>().eq(EptMediaDevice::getTemplateId, id);
        return iEptMediaDeviceService.count(wrapper);
    }
}