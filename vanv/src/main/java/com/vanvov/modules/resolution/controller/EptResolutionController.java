package com.vanvov.modules.resolution.controller;

import com.vanvov.common.annotation.Log;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.enums.BusinessType;
import com.vanvov.common.exception.CustomException;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.modules.resolution.vo.EptResolutionVo;
import com.vanvov.modules.v2.common.utils.EasyExcelUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * @author vanv
 * @version 1.0
 * @description 尺寸控制器
 * @date 2022-12-23
 */

@Api(value = "尺寸控制器", tags = {"尺寸管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/resolution/resolution")
public class EptResolutionController {
    private final IEptResolutionService iEptResolutionService;

    /**
     * 查询尺寸
     */
    @ApiOperation("查询尺寸")
    @PreAuthorize("@ss.hasPermi('resolution:resolution:list')")
    @GetMapping("/list")
    public Object list(EptResolutionVo param) {
        return iEptResolutionService.mListPage(param);
    }

    /**
     * 导出尺寸
     */
    @ApiOperation("导出尺寸")
    @PreAuthorize("@ss.hasPermi('resolution:resolution:export')")
    @GetMapping("/export")
    public Object export(EptResolutionVo param) {
        List<EptResolutionVo> list = iEptResolutionService.mList(param);
        try {
            byte[] bytes = EasyExcelUtils.exportExcel(list, EptResolutionVo.class, "尺寸", null);
            String name = "/" + UUID.randomUUID() + "_尺寸.xlsx";
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
        } catch (IOException e) {
            throw new CustomException("仓库数据导出失败");
        }
    }

    /**
     * 获取尺寸详细信息
     */
    @ApiOperation("获取尺寸详细信息")
    @PreAuthorize("@ss.hasPermi('resolution:resolution:query')")
    @GetMapping("/{resolutionId}")
    public Object getInfo(@NotNull(message = "主键不能为空") @PathVariable("resolutionId") Long resolutionId) {
        EptResolution obj = iEptResolutionService.getById(resolutionId);
        if (obj == null) {
            throw new CustomException("没有查询到与[" + resolutionId + "]相关的尺寸");
        }
        return obj;
    }

    /**
     * 新增尺寸
     */
    @ApiOperation("新增尺寸")
    @PreAuthorize("@ss.hasPermi('resolution:resolution:add')")
    @PostMapping
    public Object add(@RequestBody EptResolutionVo vo) {
        EptResolution target = new EptResolution();
        BeanUtils.copyProperties(vo, target);
        if (!iEptResolutionService.save(target)) {
            throw new CustomException("尺寸添加失败");
        }
        return vo;
    }

    /**
     * 修改尺寸
     */
    @ApiOperation("修改尺寸")
    @PreAuthorize("@ss.hasPermi('resolution:resolution:edit')")
    @PutMapping
    public Object edit(@RequestBody EptResolutionVo vo) {
        EptResolution target = new EptResolution();
        BeanUtils.copyProperties(vo, target);
        if (!iEptResolutionService.updateById(target)) {
            throw new CustomException("尺寸修改失败");
        }
        return vo;
    }

    /**
     * 删除尺寸
     */
    @ApiOperation("删除尺寸")
    @PreAuthorize("@ss.hasPermi('resolution:resolution:remove')")
    @Log(title = "尺寸", businessType = BusinessType.DELETE)
    @DeleteMapping("/{resolutionIds}")
    public Object remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] resolutionIds) {
        if (!iEptResolutionService.removeByIds(Arrays.asList(resolutionIds))) {
            throw new CustomException("尺寸删除失败");
        }
        return "尺寸删除成功";
    }
}
