package com.vanvov.modules.store.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vanvov.common.annotation.Log;
import com.vanvov.common.enums.BusinessType;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.poi.ExcelUtil;
import com.vanvov.modules.store.bo.EptStoreQuery;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.service.IEptStoreService;
import com.vanvov.modules.store.vo.EptStoreVo;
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

/**
 * storeController
 *
 * @author 吴文龙
 * @date 2022-12-12
 */
@Api(value = "store控制器" , tags = {"store管理" })
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/store/store")
public class EptStoreController {

    private final IEptStoreService iEptStoreService;

    /**
     * 查询store
     */
    @ApiOperation("查询store")
    @PreAuthorize("@ss.hasPermi('store:store:list')")
    @GetMapping("/list")
    public Object list(@Validated EptStoreQuery param) {

        IPage<EptStoreVo> iPage = new Page<>();
        iPage.setCurrent(param.getPageNum() == null ? 1 : param.getPageNum());
        iPage.setSize(param.getPageSize() == null ? 1000 : param.getPageSize());

        return iEptStoreService.listPage(iPage, param);
    }

    /**
     * 导出store
     */
    @ApiOperation("导出store")
    @PreAuthorize("@ss.hasPermi('store:store:export')")
    @GetMapping("/export")
    public Object export(@Validated EptStoreQuery param) {

        IPage<EptStoreVo> page = iEptStoreService.listPage(new Page<>(), param);

        ExcelUtil<EptStoreVo> util = new ExcelUtil<>(EptStoreVo.class);
        // fixme
        return util.exportExcel(page.getRecords(), "store").getMsg();
    }

    /**
     * 获取store详细信息
     */
    @ApiOperation("获取store详细信息")
    @PreAuthorize("@ss.hasPermi('store:store:query')")
    @GetMapping("/{id}")
    public Object getInfo(@NotNull(message = "主键不能为空") @PathVariable("id") Long id) {

        EptStore obj = iEptStoreService.getById(id);

        if (obj == null) {
            throw new CustomException("没有查询到与[" + id + "]相关的store");
        }
        return BeanUtil.toBean(obj, EptStoreVo.class);
    }

    /**
     * 新增store
     */
    @ApiOperation("新增store")
    @PreAuthorize("@ss.hasPermi('store:store:add')")
    @Log(title = "store" , businessType = BusinessType.INSERT)
    @PostMapping
    public Object add(@Validated @RequestBody EptStoreVo obj) {

        EptStore target = BeanUtil.toBean(obj, EptStore.class);

        if (!iEptStoreService.save(target)) {
            throw new CustomException("store添加失败");
        }

        return target;
    }

    /**
     * 修改store
     */
    @ApiOperation("修改store")
    @PreAuthorize("@ss.hasPermi('store:store:edit')")
    @Log(title = "store" , businessType = BusinessType.UPDATE)
    @PutMapping
    public Object edit(@Validated @RequestBody EptStoreVo obj) {

        EptStore target = BeanUtil.toBean(obj, EptStore.class);

        if (!iEptStoreService.updateById(target)) {
            throw new CustomException("store修改失败");
        }

        return target;
    }

    /**
     * 删除store
     */
    @ApiOperation("删除store")
    @PreAuthorize("@ss.hasPermi('store:store:remove')")
    @Log(title = "store" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public Object remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] ids) {
        if (!iEptStoreService.removeByIds(Arrays.asList(ids))) {
            throw new CustomException("store删除失败");
        }
        return "store删除成功" ;
    }
}