package com.vanvov.modules.template.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vanvov.common.annotation.Log;
import com.vanvov.common.core.controller.BaseController;
import com.vanvov.common.core.domain.AjaxResult;
import com.vanvov.common.core.page.TableDataInfo;
import com.vanvov.common.enums.BusinessType;
import com.vanvov.common.utils.poi.ExcelUtil;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.goods.goods.vo.EptGoodsVo;
import com.vanvov.modules.template.bo.EptTemplateAddBo;
import com.vanvov.modules.template.bo.EptTemplateEditBo;
import com.vanvov.modules.template.bo.EptTemplateQueryBo;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.modules.template.vo.EptTemplateVo;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;

/**
 * 模板管理Controller
 *
 * @author vanv
 * @date 2022-03-11
 */
@Api(value = "模板管理控制器", tags = {"模板管理管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/template/template")
public class EptTemplateController extends BaseController {

    private final IEptTemplateService iEptTemplateService;
    private final IEptGoodsService iEptGoodsService;
    
    /**
     * 查询模板管理列表
     */
    @ApiOperation("查询模板管理列表")
    @PreAuthorize("@ss.hasPermi('template:template:list')")
    @GetMapping("/list")
    public TableDataInfo<EptTemplateVo> list(@Validated EptTemplateQueryBo bo) {
        return iEptTemplateService.queryPageList(bo);
    }

    /**
     * 导出模板管理列表
     */
    @ApiOperation("导出模板管理列表")
    @PreAuthorize("@ss.hasPermi('template:template:export')")
    @Log(title = "模板管理", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult<EptTemplateVo> export(@Validated EptTemplateQueryBo bo) {
        List<EptTemplateVo> list = iEptTemplateService.queryList(bo);
        ExcelUtil<EptTemplateVo> util = new ExcelUtil<EptTemplateVo>(EptTemplateVo.class);
        return util.exportExcel(list, "模板管理");
    }

    /**
     * 获取模板管理详细信息
     */
    @ApiOperation("获取模板管理详细信息")
    @PreAuthorize("@ss.hasPermi('template:template:query')")
    @GetMapping("/{id}")
    public AjaxResult<EptTemplateVo> getInfo(@NotNull(message = "主键不能为空")
                                                  @PathVariable("id") Long id) {
        EptTemplate info = iEptTemplateService.getById(id);
        EptTemplateVo vo = null;
        if(Objects.nonNull(info)) {
        	 if(StrUtil.equals(info.getTemplateData(), "{}")) {
     			//当TemplateData为""或null时数据库会报错
             	info.setTemplateData(null);
             }
             List<EptGoodsVo> goodsVos = iEptGoodsService.findGoodsByTemplateId(info.getTemplateId());
             vo = BeanUtil.toBean(info, EptTemplateVo.class);
             vo.setGoodsVos(goodsVos);
        }
        return AjaxResult.success(vo);
    }

    /**
     * 新增模板管理
     */
    @ApiOperation("新增模板管理")
    @PreAuthorize("@ss.hasPermi('template:template:add')")
    @Log(title = "模板管理", businessType = BusinessType.INSERT)
    @PostMapping()
    public AjaxResult<Void> add(@Validated @RequestBody EptTemplateAddBo bo) {
        EptTemplate add = BeanUtil.toBean(bo, EptTemplate.class);
        return toAjax(iEptTemplateService.saveTemplate(add));
    }

    /**
     * 修改模板管理
     */
    @ApiOperation("修改模板管理")
    @PreAuthorize("@ss.hasPermi('template:template:edit')")
    @Log(title = "模板管理", businessType = BusinessType.UPDATE)
    @PutMapping()
    public AjaxResult<Void> edit(@Validated @RequestBody EptTemplateEditBo bo) {
        return toAjax(iEptTemplateService.updateTemplate(bo));
    }

    /**
     * 删除模板管理
     */
    @ApiOperation("删除模板管理")
    @PreAuthorize("@ss.hasPermi('template:template:remove')")
    @Log(title = "模板管理" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult<Void> remove(@NotEmpty(message = "主键不能为空")
                                       @PathVariable Long[] ids) {
        return toAjax(iEptTemplateService.removeByIds(Arrays.asList(ids)));
    }
}
