package com.vanvov.modules.resolution.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.common.utils.EasyExcelUtils;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.modules.resolution.vo.EptResolutionVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 尺寸控制器
 * @date 2022-12-29
 */

@Api(value = "尺寸控制器", tags = {"尺寸管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/resolution/resolution")
public class EptResolutionController {
    private final IEptResolutionService iEptResolutionService;
    // 提取尺寸名
    final Pattern pattern = Pattern.compile("[\\d.]+\\d");

    /**
     * 查询所有尺寸
     */
    @ApiOperation("查询所有尺寸")
    @PreAuthorize("hasAuthority('resolution:resolution:query')")
    @GetMapping("/query")
    public Object query(EptResolutionVo param) {
        return iEptResolutionService.mList(param).stream().sorted((o1, o2) -> {
            Matcher m1 = pattern.matcher(o1.getDescription());
            Matcher m2 = pattern.matcher(o2.getDescription());
            if (!(m1.find() && m2.find())) return 0;
            return new BigDecimal(m1.group()).compareTo(new BigDecimal(m2.group()));
        }).collect(Collectors.toList());
    }

    /**
     * 查询尺寸
     */
    @ApiOperation("查询尺寸")
    @PreAuthorize("hasPermission(#baseReq,'resolution:resolution:list,resolution:resolution:query')")
    @GetMapping("/list")
    public Object list(EptResolutionVo param) {
        IPage<EptResolutionVo> iPage = iEptResolutionService.mListPage(param);
        iPage.setRecords(iPage.getRecords().stream().sorted((o1, o2) -> {
            Matcher m1 = pattern.matcher(o1.getDescription());
            Matcher m2 = pattern.matcher(o2.getDescription());
            if (!(m1.find() && m2.find())) return 0;
            return new BigDecimal(m1.group()).compareTo(new BigDecimal(m2.group()));
        }).collect(Collectors.toList()));
        return iPage;
    }

    /**
     * 导出尺寸
     */
    @ApiOperation("导出尺寸")
    @PreAuthorize("hasAuthority('resolution:resolution:export')")
    @GetMapping("/export")
    public Object export(EptResolutionVo param) {
        List<EptResolutionVo> list = iEptResolutionService.mList(param);
        try {
            byte[] bytes = EasyExcelUtils.exportExcel(list, EptResolutionVo.class, "尺寸", null);
            String name = UUID.randomUUID() + "_尺寸.xlsx";
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
        } catch (IOException e) {
            throw new CustomI18nException("data.output.error");
        }
    }

    /**
     * 获取尺寸详细信息
     */
    @ApiOperation("获取尺寸详细信息")
    @PreAuthorize("hasAuthority('resolution:resolution:query')")
    @GetMapping("/{resolutionId}")
    public Object getInfo(@NotNull(message = "form.input.key.empty") @PathVariable("resolutionId") Long resolutionId) {
        EptResolution obj = iEptResolutionService.getById(resolutionId);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", resolutionId);
        }
        return obj;
    }

    /**
     * 新增尺寸
     */
    @ApiOperation("新增尺寸")
    @PreAuthorize("hasAuthority('resolution:resolution:add')")
    @PostMapping
    public Object add(@RequestBody @Valid EptResolutionVo vo) {
        if (!iEptResolutionService.addVo(vo, EptResolution.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 修改尺寸
     */
    @ApiOperation("修改尺寸")
    @PreAuthorize("hasAuthority('resolution:resolution:edit')")
    @PutMapping
    public Object edit(@RequestBody @Valid EptResolutionVo vo) {
        if (!iEptResolutionService.editVo(vo, EptResolution.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 删除尺寸
     */
    @ApiOperation("删除尺寸")
    @PreAuthorize("hasAuthority('resolution:resolution:remove')")
    @DeleteMapping("/{resolutionIds}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable Long[] resolutionIds) {
        if (!iEptResolutionService.removeByIds(Arrays.asList(resolutionIds))) {
            throw new CustomI18nException();
        }
        return "SUCCESS";
    }
}
