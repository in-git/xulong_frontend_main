package com.vanvov.modules.lang.controller;

import java.util.List;
import java.util.Arrays;

import lombok.RequiredArgsConstructor;

import javax.validation.constraints.*;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import com.vanvov.common.annotation.Log;
import com.vanvov.common.enums.BusinessType;
import com.vanvov.modules.lang.vo.EptLangVo;
import com.vanvov.modules.lang.bo.EptLangQuery;
import com.vanvov.modules.lang.domain.EptLang;
import com.vanvov.modules.lang.service.IEptLangService;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.poi.ExcelUtil;
import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * langController
 *
 * @author in
 * @date 2022-12-13
 */
@Api(value = "lang控制器" , tags = {"lang管理" })
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/lang/lang")
public class EptLangController {

    private final IEptLangService iEptLangService;

    /**
     * 查询lang
     */
    @ApiOperation("查询lang")
    @PreAuthorize("@ss.hasPermi('lang:lang:list')")
    @GetMapping("/list")
    public Object list(@Validated EptLangQuery param) {

        IPage<EptLangVo> iPage = new Page<>();
        iPage.setCurrent(param.getPageNum() == null ? 1 : param.getPageNum());
        iPage.setSize(param.getPageSize() == null ? 1000 : param.getPageSize());

        return iEptLangService.listPage(iPage, param);
    }

    /**
     * 导出lang
     */
    @ApiOperation("导出lang")
    @PreAuthorize("@ss.hasPermi('lang:lang:export')")
    @GetMapping("/export")
    public Object export(@Validated EptLangQuery param) {

        IPage<EptLangVo> page = iEptLangService.listPage(new Page<>(), param);

        ExcelUtil<EptLangVo> util = new ExcelUtil<>(EptLangVo.class);

        return util.exportExcel(page.getRecords(), "lang");
    }

    /**
     * 获取lang详细信息
     */
    @ApiOperation("获取lang详细信息")
    @PreAuthorize("@ss.hasPermi('lang:lang:query')")
    @GetMapping("/{id}")
    public Object getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {

        EptLang obj = iEptLangService.getById(id);

        if (obj == null) {
            throw new CustomException("没有查询到与[" + id +"]相关的lang");
        }
        return BeanUtil.toBean(obj, EptLangVo.class);
    }

    /**
     * 新增lang
     */
    @ApiOperation("新增lang")
    @PreAuthorize("@ss.hasPermi('lang:lang:add')")
    @Log(title = "lang" , businessType = BusinessType.INSERT)
    @PostMapping
    public Object add(@Validated @RequestBody EptLangVo obj) {

        EptLang target = BeanUtil.toBean(obj, EptLang. class);

        if (!iEptLangService.save(target)) {
            throw new CustomException("lang添加失败");
        }

        return target;
    }

    /**
     * 修改lang
     */
    @ApiOperation("修改lang")
    @PreAuthorize("@ss.hasPermi('lang:lang:edit')")
    @Log(title = "lang" , businessType = BusinessType.UPDATE)
    @PutMapping
    public Object edit(@Validated @RequestBody EptLangVo obj) {

        EptLang target = BeanUtil.toBean(obj, EptLang. class);

        if (!iEptLangService.updateById(target)) {
            throw new CustomException("lang修改失败");
        }

        return target;
    }

    /**
     * 删除lang
     */
    @ApiOperation("删除lang")
    @PreAuthorize("@ss.hasPermi('lang:lang:remove')")
    @Log(title = "lang" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public Object remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {

        if (!iEptLangService.removeByIds(Arrays.asList(ids))) {
            throw new CustomException("lang删除失败");
        }
        return "lang删除成功" ;
    }
}