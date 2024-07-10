package com.vanvov.modules.goods.field.controller;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.Disable;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.common.utils.GoodsUtils;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.goods.field.vo.EptGoodsFieldVo;
import com.vanvov.system.domain.SysUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
    private final TokenService tokenService;

    private final IEptGoodsFieldService iEptGoodsFieldService;

    private final IEptGoodsExpandService iEptGoodsExpandService;

    private final GoodsUtils goodsUtils;

    /**
     * 查询所有字段
     */
    @Disable
    @ApiOperation("查询商品字段")
    @PreAuthorize("hasAuthority('goods:field:query')")
    @GetMapping("/query")
    public Object query(EptGoodsFieldVo param) {
        return iEptGoodsFieldService.mList(param);
    }

    /**
     * 查询商品字段
     */
    @Disable
    @ApiOperation("查询商品字段")
    @PreAuthorize("hasAuthority('goods:field:list')")
    @GetMapping("/list")
    public Object list(EptGoodsFieldVo param) {
        return iEptGoodsFieldService.mListPage(param);
    }


    /**
     * 获取商品字段详细信息
     */
    @ApiOperation("获取商品字段详细信息")
    @PreAuthorize("hasAuthority('goods:field:query')")
    @GetMapping("/{fieldId}")
    public Object getInfo(@NotNull(message = "form.input.key.empty") @PathVariable("fieldId") Long fieldId) {
        EptGoodsField obj = iEptGoodsFieldService.getById(fieldId);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", fieldId);
        }
        return obj;
    }

    /**
     * 新增商品字段
     */
    @GenParamValue
    @ApiOperation("新增商品字段")
    @PreAuthorize("hasAuthority('goods:field:add')")
    @PostMapping
    public Object add(@RequestBody @Valid EptGoodsFieldVo vo) {
        if (StringUtils.isBlank(vo.getFieldCode())) {
            String string = iEptGoodsFieldService.genFieldCode(vo.getDeptId());
            vo.setFieldCode(string);
        }
        if (!iEptGoodsFieldService.addVo(vo, EptGoodsField.class)) {
            throw new CustomI18nException();
        }
        // 重置商品扩展属性
        goodsUtils.upgradeFields(vo.getDeptId());
        return vo;
    }

    /**
     * 修改商品字段
     */
    @ApiOperation("修改商品字段")
    @PreAuthorize("hasAuthority('goods:field:edit')")
    @PutMapping
    public Object edit(@RequestBody @Valid EptGoodsFieldVo vo) {
        if (!iEptGoodsFieldService.editVo(vo, EptGoodsField.class)) {
            throw new CustomI18nException();
        }
        // 重置商品扩展属性
        goodsUtils.upgradeFields(vo.getDeptId());
        return vo;
    }

    /**
     * 删除商品字段
     */
    @ApiOperation("删除商品字段")
    @PreAuthorize("hasAuthority('goods:field:remove')")
    @DeleteMapping("/{fieldIds}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable Long[] fieldIds) {
        // 查询相关联的字段
        List<EptGoodsField> fields = iEptGoodsFieldService.lambdaQuery().select(EptGoodsField::getFieldId).eq(EptGoodsField::getIsDel, "Y").eq(fieldIds.length == 1, EptGoodsField::getFieldId, fieldIds[0]).in(fieldIds.length > 1, EptGoodsField::getFieldId, Arrays.stream(fieldIds).collect(Collectors.toSet())).list();
        if (!fields.isEmpty()) {
            if (!iEptGoodsFieldService.removeByIds(fields.stream().map(EptGoodsField::getFieldId).collect(Collectors.toSet()))) {
                throw new CustomI18nException();
            }
            // 删除关联的数据
            iEptGoodsExpandService.remove(new LambdaQueryWrapper<EptGoodsExpand>().in(EptGoodsExpand::getFieldId, Arrays.asList(fieldIds)));
            return MessageUtils.message("delete.num.of.data", fields.size());
        }
        return "SUCCESS";
    }

    /**
     * 修改商品字段状态
     */
    @SuccessHandle
    @ApiOperation("修改商品字段状态")
    @PreAuthorize("hasAuthority('goods:field:edit')")
    @PutMapping("/changeStatus")
    public Object changeStatus(@Validated @RequestBody EptGoodsField obj) {
        return iEptGoodsFieldService.lambdaUpdate().set(EptGoodsField::getStatus, obj.getStatus()).eq(EptGoodsField::getFieldId, obj.getFieldId()).update();
    }

    /**
     * 验证输入的字段名称是否存在
     *
     * @param vo 字段信息
     */
    @Deprecated
    @GenParamValue
    @ApiOperation("验证字段代码唯一")
    @PreAuthorize("hasAuthority('goods:field:edit')")
    @GetMapping("/verifyFieldCode")
    public Object exist(@Validated EptGoodsFieldVo vo) {
        return iEptGoodsFieldService.lambdaQuery().ne(vo.getFieldId() != null, EptGoodsField::getFieldId, vo.getFieldId()).eq(EptGoodsField::getDeptId, vo.getDeptId()).eq(EptGoodsField::getFieldCode, vo.getFieldCode()).count() > 0;
    }

    /**
     * 批量操作字段
     *
     * @param jsonObjects 字段数据
     */
    @PostMapping("batchPost")
    public Object batchPost(HttpServletRequest request, @RequestBody List<JSONObject> jsonObjects) {
        SysUser sysUser = tokenService.getLoginUser(request).getUser();
        JSONObject resp = new JSONObject();
        resp.put("msg", "SUCCESS");
        resp.put("code", 200);

        resp.put("data", iEptGoodsFieldService.goodsFieldList(sysUser.getDeptId(), jsonObjects, (string, list) -> {
            JSONObject object = new JSONObject();
            object.put("ERROR", string);
            object.put("SUC", list.stream().map(t -> {
                Map<String, String> map = new HashMap<>();
                map.put("id", t.getId());
                map.put("name", t.getName());
                return map;
            }).collect(Collectors.toList()));
            return object;
        }));
        return resp;
    }
}