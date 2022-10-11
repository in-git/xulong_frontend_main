package com.vanvov.modules.area.controller;

import cn.hutool.core.bean.BeanUtil;
import com.vanvov.common.annotation.Log;
import com.vanvov.common.core.controller.BaseController;
import com.vanvov.common.core.domain.AjaxResult;
import com.vanvov.common.core.page.TableDataInfo;
import com.vanvov.common.enums.BusinessType;
import com.vanvov.common.utils.poi.ExcelUtil;
import com.vanvov.modules.area.bo.EptAreaAddBo;
import com.vanvov.modules.area.bo.EptAreaEditBo;
import com.vanvov.modules.area.bo.EptAreaQueryBo;
import com.vanvov.modules.area.domain.EptArea;
import com.vanvov.modules.area.service.IEptAreaService;
import com.vanvov.modules.area.vo.EptAreaVo;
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
 * areaController
 *
 * @author 吴文龙
 * @date 2022-10-11
 */
@Api(value = "area控制器", tags = {"area管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/area/area")
public class EptAreaController extends BaseController {

    private final IEptAreaService iEptAreaService;

    /**
     * 查询area列表
     */
    @ApiOperation("查询area列表")
    @PreAuthorize("@ss.hasPermi('area:area:list')")
    @GetMapping("/list")
    public TableDataInfo<EptAreaVo> list(@Validated EptAreaQueryBo bo) {
        return iEptAreaService.queryPageList(bo);
    }

    /**
     * 导出area列表
     */
    @ApiOperation("导出area列表")
    @PreAuthorize("@ss.hasPermi('area:area:export')")
    @Log(title = "area", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult<EptAreaVo> export(@Validated EptAreaQueryBo bo) {
        List<EptAreaVo> list = iEptAreaService.queryList(bo);
        ExcelUtil<EptAreaVo> util = new ExcelUtil<EptAreaVo>(EptAreaVo.class);
        return util.exportExcel(list, "area");
    }

    /**
     * 获取area详细信息
     */
    @ApiOperation("获取area详细信息")
    @PreAuthorize("@ss.hasPermi('area:area:query')")
    @GetMapping("/{id}")
    public AjaxResult<EptAreaVo> getInfo(@NotNull(message = "主键不能为空")
                                                  @PathVariable("id") Long id) {
        EptArea info = iEptAreaService.getById(id);
        return AjaxResult.success(BeanUtil.toBean(info, EptAreaVo.class));
    }

    /**
     * 新增area
     */
    @ApiOperation("新增area")
    @PreAuthorize("@ss.hasPermi('area:area:add')")
    @Log(title = "area", businessType = BusinessType.INSERT)
    @PostMapping()
    public AjaxResult<Void> add(@Validated @RequestBody EptAreaAddBo bo) {
        EptArea add = BeanUtil.toBean(bo, EptArea.class);
        return toAjax(iEptAreaService.save(add));
    }

    /**
     * 修改area
     */
    @ApiOperation("修改area")
    @PreAuthorize("@ss.hasPermi('area:area:edit')")
    @Log(title = "area", businessType = BusinessType.UPDATE)
    @PutMapping()
    public AjaxResult<Void> edit(@Validated @RequestBody EptAreaEditBo bo) {
        EptArea update = BeanUtil.toBean(bo, EptArea.class);
        return toAjax(iEptAreaService.updateById(update));
    }

    /**
     * 删除area
     */
    @ApiOperation("删除area")
    @PreAuthorize("@ss.hasPermi('area:area:remove')")
    @Log(title = "area" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult<Void> remove(@NotEmpty(message = "主键不能为空")
                                       @PathVariable Long[] ids) {
        return toAjax(iEptAreaService.removeByIds(Arrays.asList(ids)));
    }
}
