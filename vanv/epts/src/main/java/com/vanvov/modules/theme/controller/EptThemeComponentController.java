package com.vanvov.modules.theme.controller;

import cn.hutool.core.img.ImgUtil;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.modules.common.annotation.ResourceURL;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.common.domain.EptTemplateSubs;
import com.vanvov.modules.common.service.IMediaService;
import com.vanvov.modules.common.service.IModuleService;
import com.vanvov.modules.common.service.RedisCacheManage;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.theme.domain.EptThemeComponent;
import com.vanvov.modules.theme.mapper.EptThemeComponentMapper;
import com.vanvov.modules.theme.service.IEptThemeComponentService;
import com.vanvov.modules.theme.vo.EptThemeComponentVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 主题组件控制器
 * @date 2024-05-30
 */

@Api(value = "主题组件控制器", tags = {"主题组件管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/theme/component")
public class EptThemeComponentController {
    private final IEptThemeComponentService iEptThemeComponentService;
    private final EptThemeComponentMapper componentMapper;
    private final RedisCacheService redisCacheService;
    private final IModuleService iModuleService;
    private final IMediaService iMediaService;

    /**
     * 查询主题组件
     */
    @ResourceURL
    @ApiOperation("查询主题组件")
    @PreAuthorize("hasPermission(#baseReq,'theme:component:list,theme:component:query,theme:template:list,theme:template:query')")
    @GetMapping("/list")
    public Object list(EptThemeComponentVo param, @RequestParam(required = false, name = "templateName") String templateName) {
        param.setComponentName(templateName);
        return iEptThemeComponentService.mListPage(param);
    }

    /**
     * 获取主题组件详细信息
     */
    @ApiOperation("获取主题组件详细信息")
    @PreAuthorize("hasPermission(#baseReq,'theme:component:query,theme:template:query')")
    @GetMapping("/{componentId}")
    public Object getInfo(@NotNull(message = "form.input.key.empty") @PathVariable("componentId") Long componentId) {
        EptThemeComponent obj = iEptThemeComponentService.getById(componentId);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", componentId);
        }
        return CglibBeanCopierUtils.copyProperties(obj, EptThemeComponentVo.class);
    }

    /**
     * 新增主题组件
     */
    @ApiOperation("新增主题组件")
    @PreAuthorize("hasPermission(#baseReq,'theme:component:add,theme:template:add')")
    @PostMapping
    public Object add(@RequestBody EptThemeComponentVo vo) {
        if (!iEptThemeComponentService.addVo(vo, EptThemeComponent.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 修改主题组件
     */
    @ApiOperation("修改主题组件")
    @PreAuthorize("hasPermission(#baseReq,'theme:component:edit,theme:template:edit')")
    @PutMapping
    public Object edit(@RequestBody EptThemeComponentVo vo) {
        if (!iEptThemeComponentService.editVo(vo, EptThemeComponent.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 删除主题组件
     */
    @ApiOperation("删除主题组件")
    @PreAuthorize("hasPermission(#baseReq,'theme:component:remove,theme:template:remove')")
    @DeleteMapping("/{componentIds}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable Long[] componentIds) {
        // 判断是否有模板引用
        iMediaService.relations(componentIds);
        if (!iEptThemeComponentService.removeByIds(Arrays.asList(componentIds))) {
            throw new CustomI18nException();
        }
        return "SUCCESS";
    }

    /**
     * 组件效果预览
     */
    @SuccessHandle
    @ApiOperation("组件预览")
    @PreAuthorize("hasPermission(#baseReq,'theme:component:add,theme:template:add')")
    @GetMapping("preview")
    public Object preview(@RequestParam("componentId") Long componentId, @RequestParam(required = false, name = "goodsId") String goodsId) {
        RedisCacheManage<EptThemeComponent> manage = new RedisCacheManage<>(RedisKey.JSON_REF_COMPONENT_DATA, redisCacheService);
        JSONObject object = manage.readCache(componentId, componentMapper, EptThemeComponent::getComponents, t -> t);
        EptTemplateSubs subs = object.getObject("stage", EptTemplateSubs.class);

        return iModuleService.component(subs, StrUtils.isInteger(goodsId) ? Long.parseLong(goodsId) : null, true, t -> ImgUtil.toBase64DataUri(t, ImgUtil.IMAGE_TYPE_PNG), null);
    }

    @SuccessHandle
    @ApiOperation("同尺寸次级模版")
    @PreAuthorize("hasAuthority('template:template:add')")
    @GetMapping("refOptions")
    public Object refTemplateList(Long componentId) {
        LambdaQueryWrapper<EptThemeComponent> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptThemeComponent::getWidth, EptThemeComponent::getHeight).eq(EptThemeComponent::getComponentId, componentId);
        EptThemeComponent component = iEptThemeComponentService.getOne(wrapper);
        if (component == null) {
            return new ArrayList<>();
        }
        component.setMajor("1");

        return iEptThemeComponentService.mList(CglibBeanCopierUtils.copyProperties(component, EptThemeComponentVo.class)).stream().map(t -> {
            Map<String, Object> tMap = new HashMap<>();
            tMap.put("label", t.getComponentName());
            tMap.put("value", t.getComponentId());
            return tMap;
        }).collect(Collectors.toList());
    }
}
