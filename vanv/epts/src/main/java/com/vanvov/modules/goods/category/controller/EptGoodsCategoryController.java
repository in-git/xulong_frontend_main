package com.vanvov.modules.goods.category.controller;

import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.Disable;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.goods.category.domain.EptGoodsCategory;
import com.vanvov.modules.goods.category.service.IEptGoodsCategoryService;
import com.vanvov.modules.goods.category.vo.EptGoodsCategoryVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 商品类别业务层处理
 * @date 2023-10-09
 */

@Api(value = "商品类别控制器", tags = {"商品类别管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/goods/category")
public class EptGoodsCategoryController {
    private final TokenService tokenService;
    private final IEptGoodsCategoryService iEptGoodsCategoryService;

    /**
     * 查询所有字段
     */
    @Disable
    @ApiOperation("查询商品类别")
    @GetMapping("/query")
    public Object query(EptGoodsCategoryVo param) {
        List<EptGoodsCategoryVo> list = iEptGoodsCategoryService.mList(param);
        return list.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(EptGoodsCategoryVo::getCategoryName))), ArrayList::new));
    }

    /**
     * 查询商品类别
     */
    @Disable
    @ApiOperation("查询商品类别")
    @GetMapping("/list")
    public Object list(EptGoodsCategoryVo param) {
        return iEptGoodsCategoryService.mListPage(param);
    }


    /**
     * 获取商品类别详细信息
     */
    @ApiOperation("获取商品类别详细信息")
    @GetMapping("/{categoryId}")
    public Object getInfo(@NotNull(message = "form.input.key.empty") @PathVariable("categoryId") Long categoryId) {
        EptGoodsCategory obj = iEptGoodsCategoryService.getById(categoryId);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", categoryId);
        }
        return obj;
    }

    /**
     * 新增商品类别
     */
    @GenParamValue
    @ApiOperation("新增商品类别")
    @PostMapping
    public Object add(@RequestBody @Valid EptGoodsCategoryVo vo) {
        if (iEptGoodsCategoryService.lambdaQuery().eq(EptGoodsCategory::getDeptId, vo.getDeptId()).eq(EptGoodsCategory::getCategoryName, vo.getCategoryName()).count() > 0) {
            throw new CustomI18nException("form.input.exists", vo.getCategoryName());
        }
        if (!iEptGoodsCategoryService.addVo(vo, EptGoodsCategory.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 修改商品类别
     */
    @ApiOperation("修改商品类别")
    @PutMapping
    public Object edit(@RequestBody @Valid EptGoodsCategoryVo vo) {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        iEptGoodsCategoryService.permission(loginUser, vo.getCategoryId());

        if (iEptGoodsCategoryService.lambdaQuery().eq(EptGoodsCategory::getDeptId, vo.getDeptId()).eq(EptGoodsCategory::getCategoryName, vo.getCategoryName()).count() > 0) {
            throw new CustomI18nException("form.input.exists", vo.getCategoryName());
        }
        if (!iEptGoodsCategoryService.editVo(vo, EptGoodsCategory.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 删除商品类别
     */
    @ApiOperation("删除商品类别")
    @DeleteMapping("/{categoryIds}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable Long[] categoryIds) {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        iEptGoodsCategoryService.permissions(loginUser, categoryIds);

        // 查询相关联的字段
        List<EptGoodsCategory> categoryList = iEptGoodsCategoryService.lambdaQuery().select(EptGoodsCategory::getCategoryId).eq(categoryIds.length == 1, EptGoodsCategory::getCategoryId, categoryIds[0]).in(categoryIds.length > 1, EptGoodsCategory::getCategoryId, Arrays.stream(categoryIds).collect(Collectors.toSet())).list();
        if (!categoryList.isEmpty()) {
            if (!iEptGoodsCategoryService.removeByIds(categoryList.stream().map(EptGoodsCategory::getCategoryId).collect(Collectors.toSet()))) {
                throw new CustomI18nException();
            }
            return MessageUtils.message("delete.num.of.data", categoryList.size());
        }
        return "SUCCESS";
    }

    @SuccessHandle
    @PreAuthorize("hasPermission(#baseReq,'system:data:list,system:data:query')")
    @GetMapping("kv")
    public Object kv(EptGoodsCategoryVo vo) {
        List<EptGoodsCategoryVo> list = iEptGoodsCategoryService.mList(vo);
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        return list.stream().map(t -> {
            Map<String, String> map = new HashMap<>();
            map.put("label", t.getCategoryName());
            map.put("value", t.getCategoryName());
            return map;
        }).collect(Collectors.toList());
    }
}