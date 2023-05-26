package com.vanvov.system.controller;

import com.vanvov.common.constant.UserConstants;
import com.vanvov.common.core.controller.BaseController;
import com.vanvov.common.core.domain.AjaxResult;
import com.vanvov.common.core.domain.entity.SysDictType;
import com.vanvov.common.exception.CustomTipsException;
import com.vanvov.common.utils.SecurityUtils;
import com.vanvov.common.utils.poi.ExcelUtil;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.system.service.ISysDictTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数据字典信息
 *
 * @author vanv
 */
@Deprecated
@RestController
@RequestMapping("/system/dict/type")
public class SysDictTypeController extends BaseController {
    @Autowired
    private ISysDictTypeService dictTypeService;

    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:dict:list')")
    @GetMapping("/list")
    public Object list(SysDictType dictType) {
        return dictTypeService.selectPageDictTypeList(dictType);
    }

    @PreAuthorize("@ss.hasPermi('system:dict:export')")
    @GetMapping("/export")
    public AjaxResult export(SysDictType dictType) {
        List<SysDictType> list = dictTypeService.selectDictTypeList(dictType);
        ExcelUtil<SysDictType> util = new ExcelUtil<SysDictType>(SysDictType.class);
        return util.exportExcel(list, "字典类型");
    }

    /**
     * 查询字典类型详细
     */
    @SuccessHandle(1)
    @PreAuthorize("@ss.hasPermi('system:dict:query')")
    @GetMapping(value = "/{dictId}")
    public Object getInfo(@PathVariable Long dictId) {
        return dictTypeService.selectDictTypeById(dictId);
    }

    /**
     * 新增字典类型
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:dict:add')")
    @PostMapping
    public Object add(@Validated @RequestBody SysDictType dict) {
        if (UserConstants.NOT_UNIQUE.equals(dictTypeService.checkDictTypeUnique(dict))) {
            throw new CustomTipsException("新增字典'" + dict.getDictName() + "'失败，字典类型已存在");
        }
        dict.setCreateBy(SecurityUtils.getUsername());
        return dictTypeService.insertDictType(dict);
    }

    /**
     * 修改字典类型
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('system:dict:edit')")
    @PutMapping
    public Object edit(@Validated @RequestBody SysDictType dict) {
        if (UserConstants.NOT_UNIQUE.equals(dictTypeService.checkDictTypeUnique(dict))) {
            throw new CustomTipsException("修改字典'" + dict.getDictName() + "'失败，字典类型已存在");
        }

        dict.setUpdateBy(SecurityUtils.getUsername());
        return dictTypeService.updateDictType(dict);
    }

    /**
     * 删除字典类型
     */
    @SuccessHandle(1)
    @PreAuthorize("@ss.hasPermi('system:dict:remove')")
    @DeleteMapping("/{dictIds}")
    public Object remove(@PathVariable Long[] dictIds) {
        dictTypeService.deleteDictTypeByIds(dictIds);
        return "SUCCESS";
    }

    /**
     * 刷新字典缓存
     */
    @SuccessHandle(1)
    @PreAuthorize("@ss.hasPermi('system:dict:remove')")
    @DeleteMapping("/refreshCache")
    public Object refreshCache() {
        return "SUCCESS[@Deprecated]";
    }

    /**
     * 获取字典选择框列表
     */
    @SuccessHandle
    @GetMapping("/optionselect")
    public Object optionSelect() {
        return dictTypeService.selectDictTypeAll();
    }
}