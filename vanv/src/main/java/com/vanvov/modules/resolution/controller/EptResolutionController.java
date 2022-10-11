package com.vanvov.modules.resolution.controller;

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
import com.vanvov.modules.resolution.vo.EptResolutionVo;
import com.vanvov.modules.resolution.bo.EptResolutionQueryBo;
import com.vanvov.modules.resolution.bo.EptResolutionAddBo;
import com.vanvov.modules.resolution.bo.EptResolutionEditBo;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.common.utils.poi.ExcelUtil;
import cn.hutool.core.bean.BeanUtil;
import com.vanvov.common.core.page.TableDataInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * resolutionController
 *
 * @author 文龙
 * @date 2022-10-11
 */
@Api(value = "resolution控制器", tags = {"resolution管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/resolution/resolution")
public class EptResolutionController extends BaseController {

    private final IEptResolutionService iEptResolutionService;

    /**
     * 查询resolution列表
     */
    @ApiOperation("查询resolution列表")
    @PreAuthorize("@ss.hasPermi('resolution:resolution:list')")
    @GetMapping("/list")
    public TableDataInfo<EptResolutionVo> list(@Validated EptResolutionQueryBo bo) {
        return iEptResolutionService.queryPageList(bo);
    }

    /**
     * 导出resolution列表
     */
    @ApiOperation("导出resolution列表")
    @PreAuthorize("@ss.hasPermi('resolution:resolution:export')")
    @Log(title = "resolution", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult<EptResolutionVo> export(@Validated EptResolutionQueryBo bo) {
        List<EptResolutionVo> list = iEptResolutionService.queryList(bo);
        ExcelUtil<EptResolutionVo> util = new ExcelUtil<EptResolutionVo>(EptResolutionVo.class);
        return util.exportExcel(list, "resolution");
    }

    /**
     * 获取resolution详细信息
     */
    @ApiOperation("获取resolution详细信息")
    @PreAuthorize("@ss.hasPermi('resolution:resolution:query')")
    @GetMapping("/{resolutionId}")
    public AjaxResult<EptResolutionVo> getInfo(@NotNull(message = "主键不能为空")
                                                  @PathVariable("resolutionId") Long resolutionId) {
        EptResolution info = iEptResolutionService.getById(resolutionId);
        return AjaxResult.success(BeanUtil.toBean(info, EptResolutionVo.class));
    }

    /**
     * 新增resolution
     */
    @ApiOperation("新增resolution")
    @PreAuthorize("@ss.hasPermi('resolution:resolution:add')")
    @Log(title = "resolution", businessType = BusinessType.INSERT)
    @PostMapping()
    public AjaxResult<Void> add(@Validated @RequestBody EptResolutionAddBo bo) {
        EptResolution add = BeanUtil.toBean(bo, EptResolution.class);
        return toAjax(iEptResolutionService.save(add));
    }

    /**
     * 修改resolution
     */
    @ApiOperation("修改resolution")
    @PreAuthorize("@ss.hasPermi('resolution:resolution:edit')")
    @Log(title = "resolution", businessType = BusinessType.UPDATE)
    @PutMapping()
    public AjaxResult<Void> edit(@Validated @RequestBody EptResolutionEditBo bo) {
        EptResolution update = BeanUtil.toBean(bo, EptResolution.class);
        return toAjax(iEptResolutionService.updateById(update));
    }

    /**
     * 删除resolution
     */
    @ApiOperation("删除resolution")
    @PreAuthorize("@ss.hasPermi('resolution:resolution:remove')")
    @Log(title = "resolution" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{resolutionIds}")
    public AjaxResult<Void> remove(@NotEmpty(message = "主键不能为空")
                                       @PathVariable Long[] resolutionIds) {
        return toAjax(iEptResolutionService.removeByIds(Arrays.asList(resolutionIds)));
    }
}
