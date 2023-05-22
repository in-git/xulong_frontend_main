package com.vanvov.modules.goods.expand.controller;

import com.vanvov.common.exception.CustomException;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.expand.vo.EptGoodsExpandVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;

/**
 * @author vanv
 * @version 1.0
 * @description 商品扩展属性业务层处理
 * @date 2022-12-23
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
     * 获取商品扩展属性详细信息
     */
    @ApiOperation("获取商品扩展属性详细信息")
    @PreAuthorize("@ss.hasPermi('goods:expand:query')")
    @GetMapping("/{expandId}")
    public Object getInfo(@NotNull(message = "Primary key cannot be empty") @PathVariable("expandId") Long expandId) {
        EptGoodsExpand obj = iEptGoodsExpandService.getById(expandId);
        if (obj == null) {
            throw new CustomI18nException("notfound.data.with", expandId);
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
        if (!iEptGoodsExpandService.addVo(vo, EptGoodsExpand.class)) {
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
        if (!iEptGoodsExpandService.editVo(vo, EptGoodsExpand.class)) {
            throw new CustomException("商品扩展属性修改失败");
        }
        return vo;
    }

    /**
     * 删除商品扩展属性
     */
    @ApiOperation("删除商品扩展属性")
    @PreAuthorize("@ss.hasPermi('goods:expand:remove')")
    @DeleteMapping("/{expandIds}")
    public Object remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] expandIds) {
        if (!iEptGoodsExpandService.removeByIds(Arrays.asList(expandIds))) {
            throw new CustomException("商品扩展属性删除失败");
        }
        return "商品扩展属性删除成功";
    }
}
