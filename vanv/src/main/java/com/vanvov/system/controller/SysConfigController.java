package com.vanvov.system.controller;

import com.vanvov.common.annotation.RepeatSubmit;
import com.vanvov.common.constant.UserConstants;
import com.vanvov.common.core.controller.BaseController;
import com.vanvov.common.core.domain.AjaxResult;
import com.vanvov.common.exception.CustomTipsException;
import com.vanvov.common.utils.SecurityUtils;
import com.vanvov.common.utils.poi.ExcelUtil;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.system.domain.SysConfig;
import com.vanvov.system.service.ISysConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 参数配置 信息操作处理
 *
 * @author vanv
 */
@RestController
@RequestMapping("/system/config")
public class SysConfigController extends BaseController {
    @Autowired
    private ISysConfigService configService;

    /**
     * 获取参数配置列表
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:config:list')")
    @GetMapping("/list")
    public Object list(SysConfig config) {
        return configService.selectPageConfigList(config);
    }

    @PreAuthorize("@ss.hasPermi('system:config:export')")
    @GetMapping("/export")
    public AjaxResult export(SysConfig config) {
        List<SysConfig> list = configService.selectConfigList(config);
        ExcelUtil<SysConfig> util = new ExcelUtil<SysConfig>(SysConfig.class);
        return util.exportExcel(list, "参数数据");
    }

    /**
     * 根据参数编号获取详细信息
     */
    @SuccessHandle(1)
    @PreAuthorize("@ss.hasPermi('system:config:query')")
    @GetMapping(value = "/{configId}")
    public Object getInfo(@PathVariable Long configId) {
        return configService.selectConfigById(configId);
    }

    /**
     * 根据参数键名查询参数值
     */
    @SuccessHandle(1)
    @GetMapping(value = "/configKey/{configKey}")
    public Object getConfigKey(@PathVariable String configKey) {
        return configService.selectConfigByKey(configKey);
    }

    /**
     * 新增参数配置
     */
    @SuccessHandle(1)
    @PreAuthorize("@ss.hasPermi('system:config:add')")
    @PostMapping
    @RepeatSubmit
    public Object add(@Validated @RequestBody SysConfig config) {
        if (UserConstants.NOT_UNIQUE.equals(configService.checkConfigKeyUnique(config))) {
            throw new CustomTipsException("新增参数'" + config.getConfigName() + "'失败，参数键名已存在");
        }

        config.setCreateBy(SecurityUtils.getUsername());
        return configService.insertConfig(config);
    }

    /**
     * 修改参数配置
     */
    @SuccessHandle(1)
    @PreAuthorize("@ss.hasPermi('system:config:edit')")
    @PutMapping
    public Object edit(@Validated @RequestBody SysConfig config) {
        if (UserConstants.NOT_UNIQUE.equals(configService.checkConfigKeyUnique(config))) {
            throw new CustomTipsException("修改参数'" + config.getConfigName() + "'失败，参数键名已存在");
        }

        config.setUpdateBy(SecurityUtils.getUsername());
        return configService.updateConfig(config);
    }

    /**
     * 删除参数配置
     */
    @SuccessHandle(1)
    @PreAuthorize("@ss.hasPermi('system:config:remove')")
    @DeleteMapping("/{configIds}")
    public Object remove(@PathVariable Long[] configIds) {
        configService.deleteConfigByIds(configIds);
        return "SUCCESS";
    }

    /**
     * 刷新缓存
     */
    @SuccessHandle(1)
    @PreAuthorize("@ss.hasPermi('system:config:remove')")
    @DeleteMapping("/refreshCache")
    public Object refreshCache() {
        return "SUCCESS[@Deprecated]";
    }
}
