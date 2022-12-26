package com.vanvov.modules.goods.expand.controller;

import java.util.List;
import java.util.Arrays;
import java.io.FileOutputStream;

import com.vanvov.common.config.VanvConfig;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.BeanUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.vanvov.common.annotation.Log;
import com.vanvov.common.enums.BusinessType;
import com.vanvov.modules.goods.expand.vo.EptGoodsExpandVo;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.common.exception.CustomException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import com.vanvov.modules.v2.common.utils.EasyExcelUtils;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.util.UUID;

/**
 * @description 商品扩展属性业务层处理
 * @author vanv
 * @date 2022-12-23
 * @version 1.0
 */

@Api(value = "商品扩展属性控制器", tags = {"商品扩展属性管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/goods/expand")
public class EptGoodsExpandController {
    private final IEptGoodsExpandService iEptGoodsExpandService;

    /**
     * 查询商品扩展属性
     */
    @ApiOperation("查询商品扩展属性")
    @PreAuthorize("@ss.hasPermi('goods:expand:list')")
    @GetMapping("/list")
    public Object list(EptGoodsExpandVo param) {
        return iEptGoodsExpandService.mListPage(param);
    }

    /**
     * 导出商品扩展属性
     */
    @ApiOperation("导出商品扩展属性")
    @PreAuthorize("@ss.hasPermi('goods:expand:export')")
    @GetMapping("/export")
    public Object export(EptGoodsExpandVo param) {
        List<EptGoodsExpandVo> list = iEptGoodsExpandService.mList(param);
        try {
            byte[] bytes = EasyExcelUtils.exportExcel(list, EptGoodsExpandVo.class, "商品扩展属性", null);
            String name = "/" + UUID.randomUUID() + "_商品扩展属性.xlsx" ;
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
        } catch (IOException e) {
            throw new CustomException("仓库数据导出失败");
        }
    }

    /**
     * 获取商品扩展属性详细信息
     */
    @ApiOperation("获取商品扩展属性详细信息")
    @PreAuthorize("@ss.hasPermi('goods:expand:query')")
    @GetMapping("/{expandId}")
    public Object getInfo(@NotNull(message = "主键不能为空") @PathVariable("expandId") Long expandId) {
        EptGoodsExpand obj = iEptGoodsExpandService.getById(expandId);
        if (obj == null) {
            throw new CustomException("没有查询到与[" + expandId +"]相关的商品扩展属性");
        }
        return obj;
    }

    /**
     * 新增商品扩展属性
     */
    @ApiOperation("新增商品扩展属性")
    @PreAuthorize("@ss.hasPermi('goods:expand:add')")
    @PostMapping
    public Object add(@RequestBody EptGoodsExpandVo vo) {
        EptGoodsExpand target = new EptGoodsExpand();
        BeanUtils.copyProperties(vo, target);
        if (!iEptGoodsExpandService.save(target)) {
            throw new CustomException("商品扩展属性添加失败");
        }
        return vo;
    }

    /**
     * 修改商品扩展属性
     */
    @ApiOperation("修改商品扩展属性")
    @PreAuthorize("@ss.hasPermi('goods:expand:edit')")
    @PutMapping
    public Object edit(@RequestBody EptGoodsExpandVo vo) {
        EptGoodsExpand target = new EptGoodsExpand();
        BeanUtils.copyProperties(vo, target);
        if (!iEptGoodsExpandService.updateById(target)) {
            throw new CustomException("商品扩展属性修改失败");
        }
        return vo;
    }

    /**
     * 删除商品扩展属性
     */
    @ApiOperation("删除商品扩展属性")
    @PreAuthorize("@ss.hasPermi('goods:expand:remove')")
    @Log(title = "商品扩展属性", businessType = BusinessType.DELETE)
    @DeleteMapping("/{expandIds}")
    public Object remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] expandIds) {
        if (!iEptGoodsExpandService.removeByIds(Arrays.asList(expandIds))) {
            throw new CustomException("商品扩展属性删除失败");
        }
        return "商品扩展属性删除成功" ;
    }
}
