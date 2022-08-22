package com.vanvov.modules.goods.expand.controller;

import java.util.List;
import java.util.Arrays;

import lombok.RequiredArgsConstructor;
import javax.validation.constraints.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import com.vanvov.common.annotation.Log;
import com.vanvov.common.core.controller.BaseController;
import com.vanvov.common.core.domain.AjaxResult;
import com.vanvov.common.enums.BusinessType;
import com.vanvov.modules.goods.expand.vo.EptGoodsExpandVo;
import com.vanvov.modules.goods.expand.bo.EptGoodsExpandQueryBo;
import com.vanvov.modules.goods.expand.bo.EptGoodsExpandAddBo;
import com.vanvov.modules.goods.expand.bo.EptGoodsExpandEditBo;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.common.utils.poi.ExcelUtil;
import cn.hutool.core.bean.BeanUtil;
import com.vanvov.common.core.page.TableDataInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * 商品扩展信息Controller
 *
 * @author vanv
 * @date 2021-10-18
 */
@Api(value = "商品扩展信息控制器", tags = {"商品扩展信息管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/goods/expand")
public class EptGoodsExpandController extends BaseController {

    private final IEptGoodsExpandService iEptGoodsExpandService;

    /**
     * 查询商品扩展信息列表
     */
    @ApiOperation("查询商品扩展信息列表")
    @PreAuthorize("@ss.hasPermi('goods:expand:list')")
    @GetMapping("/list")
    public TableDataInfo<EptGoodsExpandVo> list(@Validated EptGoodsExpandQueryBo bo) {
        return iEptGoodsExpandService.queryPageList(bo);
    }

    /**
     * 导出商品扩展信息列表
     */
    @ApiOperation("导出商品扩展信息列表")
    @PreAuthorize("@ss.hasPermi('goods:expand:export')")
    @Log(title = "商品扩展信息", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult<EptGoodsExpandVo> export(@Validated EptGoodsExpandQueryBo bo) {
        List<EptGoodsExpandVo> list = iEptGoodsExpandService.queryList(bo);
        ExcelUtil<EptGoodsExpandVo> util = new ExcelUtil<EptGoodsExpandVo>(EptGoodsExpandVo.class);
        return util.exportExcel(list, "商品扩展信息");
    }

    /**
     * 获取商品扩展信息详细信息
     */
    @ApiOperation("获取商品扩展信息详细信息")
    @PreAuthorize("@ss.hasPermi('goods:expand:query')")
    @GetMapping("/{expandId}")
    public AjaxResult<EptGoodsExpandVo> getInfo(@NotNull(message = "主键不能为空")
                                                  @PathVariable("expandId") Long expandId) {
        EptGoodsExpand info = iEptGoodsExpandService.getById(expandId);
        return AjaxResult.success(BeanUtil.toBean(info, EptGoodsExpandVo.class));
    }

    /**
     * 新增商品扩展信息
     */
    @ApiOperation("新增商品扩展信息")
    @PreAuthorize("@ss.hasPermi('goods:expand:add')")
    @Log(title = "商品扩展信息", businessType = BusinessType.INSERT)
    @PostMapping()
    public AjaxResult<Void> add(@Validated @RequestBody EptGoodsExpandAddBo bo) {
        EptGoodsExpand add = BeanUtil.toBean(bo, EptGoodsExpand.class);
        return toAjax(iEptGoodsExpandService.save(add));
    }

    /**
     * 修改商品扩展信息
     */
    @ApiOperation("修改商品扩展信息")
    @PreAuthorize("@ss.hasPermi('goods:expand:edit')")
    @Log(title = "商品扩展信息", businessType = BusinessType.UPDATE)
    @PutMapping()
    public AjaxResult<Void> edit(@Validated @RequestBody EptGoodsExpandEditBo bo) {
        EptGoodsExpand update = BeanUtil.toBean(bo, EptGoodsExpand.class);
        return toAjax(iEptGoodsExpandService.updateById(update));
    }

    /**
     * 删除商品扩展信息
     */
    @ApiOperation("删除商品扩展信息")
    @PreAuthorize("@ss.hasPermi('goods:expand:remove')")
    @Log(title = "商品扩展信息" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{expandIds}")
    public AjaxResult<Void> remove(@NotEmpty(message = "主键不能为空")
                                       @PathVariable Long[] expandIds) {
        return toAjax(iEptGoodsExpandService.removeByIds(Arrays.asList(expandIds)));
    }
}
