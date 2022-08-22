package com.vanvov.modules.goods.field.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.annotation.Log;
import com.vanvov.common.core.controller.BaseController;
import com.vanvov.common.core.domain.AjaxResult;
import com.vanvov.common.core.page.TableDataInfo;
import com.vanvov.common.enums.BusinessType;
import com.vanvov.common.utils.poi.ExcelUtil;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.field.bo.EptGoodsFieldAddBo;
import com.vanvov.modules.goods.field.bo.EptGoodsFieldEditBo;
import com.vanvov.modules.goods.field.bo.EptGoodsFieldQueryBo;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.goods.field.vo.EptGoodsFieldVo;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 商品字段Controller
 *
 * @author vanv
 * @date 2021-10-09
 */
@Api(value = "商品字段控制器", tags = {"商品字段管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/goods/field")
public class EptGoodsFieldController extends BaseController {

    private final IEptGoodsFieldService iEptGoodsFieldService;
    private final IEptGoodsExpandService iEptGoodsExpandService;

    /**
     * 查询商品字段列表
     */
    @ApiOperation("查询商品字段列表")
    @PreAuthorize("@ss.hasPermi('goods:field:list')")
    @GetMapping("/list")
    public TableDataInfo<EptGoodsFieldVo> list(@Validated EptGoodsFieldQueryBo bo) {
        return iEptGoodsFieldService.queryPageList(bo);
    }

    /**
     * 导出商品字段列表
     */
    @ApiOperation("导出商品字段列表")
    @PreAuthorize("@ss.hasPermi('goods:field:export')")
    @Log(title = "商品字段", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult<EptGoodsFieldVo> export(@Validated EptGoodsFieldQueryBo bo) {
        List<EptGoodsFieldVo> list = iEptGoodsFieldService.queryList(bo);
        ExcelUtil<EptGoodsFieldVo> util = new ExcelUtil<EptGoodsFieldVo>(EptGoodsFieldVo.class);
        return util.exportExcel(list, "商品字段");
    }

    /**
     * 获取商品字段详细信息
     */
    @ApiOperation("获取商品字段详细信息")
    @PreAuthorize("@ss.hasPermi('goods:field:query')")
    @GetMapping("/{fieldId}")
    public AjaxResult<EptGoodsFieldVo> getInfo(@NotNull(message = "主键不能为空")
                                                  @PathVariable("fieldId") Long fieldId) {
        EptGoodsField info = iEptGoodsFieldService.getById(fieldId);
        return AjaxResult.success(BeanUtil.toBean(info, EptGoodsFieldVo.class));
    }

    /**
     * 新增商品字段
     */
    @ApiOperation("新增商品字段")
    @PreAuthorize("@ss.hasPermi('goods:field:add')")
    @Log(title = "商品字段", businessType = BusinessType.INSERT)
    @PostMapping()
    public AjaxResult<Void> add(@Validated @RequestBody EptGoodsFieldAddBo bo) {
        EptGoodsField add = BeanUtil.toBean(bo, EptGoodsField.class);
        return toAjax(iEptGoodsFieldService.save(add));
    }

    /**
     * 修改商品字段
     */
    @ApiOperation("修改商品字段")
    @PreAuthorize("@ss.hasPermi('goods:field:edit')")
    @Log(title = "商品字段", businessType = BusinessType.UPDATE)
    @PutMapping()
    public AjaxResult<Void> edit(@Validated @RequestBody EptGoodsFieldEditBo bo) {
        EptGoodsField update = BeanUtil.toBean(bo, EptGoodsField.class);
        return toAjax(iEptGoodsFieldService.updateById(update));
    }

    /**
     * 删除商品字段
     */
    @ApiOperation("删除商品字段")
    @PreAuthorize("@ss.hasPermi('goods:field:remove')")
    @Log(title = "商品字段" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{fieldIds}")
    public AjaxResult<Void> remove(@NotEmpty(message = "主键不能为空")@PathVariable Long[] fieldIds) {
        List<Long> listIds = Arrays.asList(fieldIds);
        //删除
        LambdaQueryWrapper<EptGoodsExpand> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(EptGoodsExpand::getFieldId, listIds);
        iEptGoodsExpandService.remove(wrapper);
        return toAjax(iEptGoodsFieldService.removeByIds(listIds));
    }

    /**
     * 修改商品字段
     */
    @ApiOperation("修改商品字段状态")
    @PreAuthorize("@ss.hasPermi('goods:field:edit')")
    @Log(title = "商品字段", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public AjaxResult<Void> changeStatus(@Validated @RequestBody EptGoodsField update) {
        //当停用时删除所有使用此字段的商品扩展字段
        if(StrUtil.equals("1",  update.getStatus())){
            LambdaQueryWrapper<EptGoodsExpand> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(EptGoodsExpand::getFieldId, update.getFieldId());
            iEptGoodsExpandService.remove(wrapper);
        }
        return toAjax(iEptGoodsFieldService.updateById(update));
    }

    /**
     * 验证字段代码唯一
     */
    @ApiOperation("验证字段代码唯一")
    @PreAuthorize("@ss.hasPermi('goods:field:edit')")
    @Log(title = "商品字段", businessType = BusinessType.OTHER)
    @GetMapping("/verifyFieldCode")
    public AjaxResult<Boolean> verifyFieldCode(@Validated EptGoodsFieldEditBo bo) {
        return AjaxResult.success(iEptGoodsFieldService.verifyFieldCode(bo.getFieldId(), bo.getFieldCode()));
    }
}
