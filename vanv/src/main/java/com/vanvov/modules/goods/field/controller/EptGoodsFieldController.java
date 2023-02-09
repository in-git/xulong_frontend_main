package com.vanvov.modules.goods.field.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.annotation.Log;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.enums.BusinessType;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.goods.field.vo.EptGoodsFieldVo;
import com.vanvov.modules.v2.common.annotation.SuccessHandle;
import com.vanvov.modules.v2.common.utils.EasyExcelUtils;
import com.vanvov.modules.v2.common.utils.GoodsUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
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
 * @description 商品字段业务层处理
 * @date 2022-12-23
 */

@Api(value = "商品字段控制器", tags = {"商品字段管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/goods/field")
public class EptGoodsFieldController {
    private final IEptGoodsFieldService iEptGoodsFieldService;

    private final IEptGoodsExpandService iEptGoodsExpandService;

    private final GoodsUtils goodsUtils;

    /**
     * 查询商品字段
     */
    @ApiOperation("查询商品字段")
    @PreAuthorize("@ss.hasPermi('goods:field:list')")
    @GetMapping("/list")
    public Object list(EptGoodsFieldVo param) {
        return iEptGoodsFieldService.mListPage(param);
    }

    /**
     * 导出商品字段
     */
    @ApiOperation("导出商品字段")
    @PreAuthorize("@ss.hasPermi('goods:field:export')")
    @GetMapping("/export")
    public Object export(EptGoodsFieldVo param) {
        List<EptGoodsFieldVo> list = iEptGoodsFieldService.mList(param);
        try {
            byte[] bytes = EasyExcelUtils.exportExcel(list, EptGoodsFieldVo.class, "商品字段", null);
            String name = UUID.randomUUID() + "_商品字段.xlsx";
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
        } catch (IOException e) {
            throw new CustomException("商品字段数据导出失败");
        }
    }

    /**
     * 获取商品字段详细信息
     */
    @ApiOperation("获取商品字段详细信息")
    @PreAuthorize("@ss.hasPermi('goods:field:query')")
    @GetMapping("/{fieldId}")
    public Object getInfo(@NotNull(message = "主键不能为空") @PathVariable("fieldId") Long fieldId) {
        EptGoodsField obj = iEptGoodsFieldService.getById(fieldId);
        if (obj == null) {
            throw new CustomI18nException("notfound.data.with", fieldId);
        }
        return obj;
    }

    /**
     * 新增商品字段
     */
    @ApiOperation("新增商品字段")
    @PreAuthorize("@ss.hasPermi('goods:field:add')")
    @PostMapping
    public Object add(@RequestBody @Valid EptGoodsFieldVo vo) {
        if (!iEptGoodsFieldService.addVo(vo, EptGoodsField.class)) {
            throw new CustomException("商品字段添加失败");
        }
        // 重置商品扩展属性
        goodsUtils.upgradeFields();
        return vo;
    }

    /**
     * 修改商品字段
     */
    @ApiOperation("修改商品字段")
    @PreAuthorize("@ss.hasPermi('goods:field:edit')")
    @PutMapping
    public Object edit(@RequestBody @Valid EptGoodsFieldVo vo) {
        if (!iEptGoodsFieldService.editVo(vo, EptGoodsField.class)) {
            throw new CustomException("商品字段修改失败");
        }
        // 重置商品扩展属性
        goodsUtils.upgradeFields();
        return vo;
    }

    /**
     * 删除商品字段
     */
    @ApiOperation("删除商品字段")
    @PreAuthorize("@ss.hasPermi('goods:field:remove')")
    @Log(title = "商品字段", businessType = BusinessType.DELETE)
    @DeleteMapping("/{fieldIds}")
    public Object remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] fieldIds) {
        if (!iEptGoodsFieldService.removeByIds(Arrays.asList(fieldIds))) {
            throw new CustomException("商品字段删除失败");
        }
        return "商品字段删除成功";
    }

    /**
     * 修改商品字段状态
     */
    @SuccessHandle
    @ApiOperation("修改商品字段状态")
    @PreAuthorize("@ss.hasPermi('goods:field:edit')")
    @Log(title = "商品字段", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public Object changeStatus(@Validated @RequestBody EptGoodsField obj) {
        //当停用时删除所有使用此字段的商品扩展字段
        if ("1".equals(obj.getStatus())) {
            LambdaQueryWrapper<EptGoodsExpand> wrapper = new LambdaQueryWrapper<EptGoodsExpand>().eq(EptGoodsExpand::getFieldId, obj.getFieldId());
            iEptGoodsExpandService.remove(wrapper);
        }
        return iEptGoodsFieldService.updateById(obj);
    }

    /**
     * 验证输入的字段名称是否存在
     *
     * @param vo 字段信息
     */
    @ApiOperation("验证字段代码唯一")
    @PreAuthorize("@ss.hasPermi('goods:field:edit')")
    @GetMapping("/verifyFieldCode")
    public Object exist(@Validated EptGoodsFieldVo vo) {
        LambdaQueryWrapper<EptGoodsField> wrapper = new LambdaQueryWrapper<EptGoodsField>().ne(vo.getFieldId() != null, EptGoodsField::getFieldId, vo.getFieldId()).eq(EptGoodsField::getFieldCode, vo.getFieldCode());
        return iEptGoodsFieldService.count(wrapper) > 0;
    }
}
