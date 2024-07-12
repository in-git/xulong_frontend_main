package com.vanvov.modules.goods.goods.controller;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.enums.TriggerType;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.*;
import com.vanvov.modules.common.domain.ModuleConfigure;
import com.vanvov.modules.common.service.IMediaService;
import com.vanvov.modules.common.service.IModuleService;
import com.vanvov.modules.common.utils.EasyExcelUtils;
import com.vanvov.modules.common.utils.RefUtils;
import com.vanvov.modules.common.utils.ReflectExcelUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.device.service.IEptMediaDeviceService;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.goods.goods.vo.EptGoodsVo;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.system.domain.SysUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author vanv
 * @version 1.0
 * @description 商品控制器
 * @date 2022-12-23
 */

@Api(value = "商品控制器", tags = {"商品管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/goods/goods")
public class EptGoodsController {
    private final IEptGoodsService iEptGoodsService;
    private final IEptGoodsFieldService iEptGoodsFieldService;
    private final IEptGoodsExpandService iEptGoodsExpandService;
    private final IEptPriceTagService iEptPriceTagService;
    private final IEptMediaDeviceService iEptMediaDeviceService;
    private final TokenService tokenService;
    private final IModuleService iModuleService;
    private final IMediaService iMediaService;

    /**
     * 查询所有商品
     */
    @Disable
    @ApiOperation("查询商品字段")
    @PreAuthorize("hasAuthority('goods:goods:query')")
    @GetMapping("/query")
    public Object query(EptGoodsVo param, @RequestParam(name = "modify_time", required = false) String timestamp) {
        if (timestamp != null) {
            param.getParams().put("modify_time", new Date(Long.parseLong(timestamp)));
        }
        return iEptGoodsService.mList(param);
    }

    /**
     * 查询商品
     */
    @Disable
    @ApiOperation("查询商品")
    @ResourceURL
    @PreAuthorize("hasPermission(#baseReq,'goods:goods:list,goods:goods:query')")
    @GetMapping("/list")
    public Object list(EptGoodsVo param) {
        return iEptGoodsService.mListPage(param);
    }

    /**
     * 导出商品
     */
    @ApiOperation("导出商品")
    @PreAuthorize("hasAuthority('goods:goods:export')")
    @GetMapping("/export")
    public void export(HttpServletResponse resp, EptGoodsVo param) {
        // 仅本门店数据
        param.setScope("-");

        List<EptGoodsVo> list = iEptGoodsService.mList(param);
        try (OutputStream out = resp.getOutputStream()) {
            Class<EptGoodsVo> tClass = ReflectExcelUtils.reflectField(EptGoodsVo.class);
            ReflectExcelUtils.makeFieldValue(tClass, list);

            final Locale locale = tokenService.getBrowseLocale();
            String name = MessageUtils.message("filename.goods.export", locale);

            byte[] bytes = EasyExcelUtils.exportExcel(list, tClass, "Sheet", null);
            resp.setContentType("application/octet-stream;charset=utf-8");
            resp.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(name + "_" + RandomStringUtils.randomNumeric(5) + ".xlsx", StandardCharsets.UTF_8));
            resp.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
            out.write(bytes);
            out.flush();
        } catch (IOException e) {
            throw new CustomI18nException("data.output.error");
        }
    }

    /**
     * 导出商品清单
     */
    @ApiOperation("商品清单导出")
    @PreAuthorize("hasAuthority('priceTag:priceTag:export')")
    @GetMapping("/manifest")
    public void manifest(HttpServletResponse resp, EptGoodsVo param) {
        // 仅本门店数据
        param.setScope("-");

        Locale locale = tokenService.getBrowseLocale();
        // 表头
        List<List<String>> heads = RefUtils.refColumnsList(EptGoodsVo.class, Manifest.class, locale);
        // 自定义字段
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());

        List<EptGoodsField> fields = iEptGoodsFieldService.fieldsList(loginUser.getUser().getDeptId(), "Y");
        final LinkedHashMap<Long, String> linked = new LinkedHashMap<>(fields.stream().collect(Collectors.toMap(EptGoodsField::getFieldId, EptGoodsField::getFieldName)));
        // 扩展表头
        heads.addAll(linked.values().stream().map(List::of).collect(Collectors.toList()));

        // 数据项
        List<EptGoodsVo> list = iEptGoodsService.mList(param);
        Class<EptGoodsVo> tClass = ReflectExcelUtils.reflectField(EptGoodsVo.class);
        ReflectExcelUtils.makeFieldValue(tClass, list);

        Set<Long> goodsId = list.stream().map(EptGoodsVo::getGoodsId).collect(Collectors.toSet());
        Map<Long, Map<Long, String>> mExpands = iEptGoodsExpandService.lambdaQuery().in(EptGoodsExpand::getGoodsId, goodsId).list().stream().collect(Collectors.groupingBy(EptGoodsExpand::getGoodsId)).entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, t -> {
            if (t.getValue() == null) return new HashMap<>();
            return t.getValue().stream().filter(t1 -> t1.getValue() != null).collect(Collectors.toMap(EptGoodsExpand::getFieldId, EptGoodsExpand::getValue));
        }, (v1, v2) -> v1));


        List<List<String>> values = RefUtils.refAnnotData(EptGoodsVo.class, Manifest.class, field -> field.getAnnotation(Manifest.class).value(), list, t -> {
            if (!mExpands.containsKey(t.getGoodsId())) return new ArrayList<>();
            // 扩展项
            List<String> tValue = new ArrayList<>();
            Map<Long, String> mValue = mExpands.get(t.getGoodsId());
            for (Map.Entry<Long, String> entry : linked.entrySet()) {
                String value = mValue.get(entry.getKey());
                tValue.add(value);
            }
            return tValue;
        });

        try (OutputStream out = resp.getOutputStream()) {
            String name = MessageUtils.message("filename.goods.manifest", locale);

            byte[] bytes = EasyExcelUtils.exportExcel(heads, values);
            resp.setContentType("application/octet-stream;charset=utf-8");
            resp.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(name + "_" + RandomStringUtils.randomNumeric(5) + ".xlsx", StandardCharsets.UTF_8));
            resp.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
            out.write(bytes);
            out.flush();
        } catch (IOException e) {
            throw new CustomI18nException("data.output.error");
        }
    }

    /**
     * 获取商品详细信息
     */
    @ApiOperation("获取商品详细信息")
    @PreAuthorize("hasAuthority('goods:goods:query')")
    @GetMapping("/{goodsId}")
    public Object getInfo(@NotNull(message = "form.input.key.empty") @PathVariable("goodsId") Long goodsId) {
        EptGoods obj = iEptGoodsService.getById(goodsId);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", goodsId);
        }
        return iEptGoodsService.getGoods(obj);
    }

    /**
     * 新增商品
     */
    @ResourceURL
    @GenParamValue
    @Transactional(rollbackFor = Exception.class)
    @ApiOperation("新增商品")
    @PreAuthorize("hasAuthority('goods:goods:add')")
    @PostMapping
    public Object add(@RequestBody @Valid EptGoodsVo vo) {
        if (!iEptGoodsService.addVo(vo, EptGoods.class)) {
            throw new CustomI18nException();
        }
        if (vo.getExpands() != null) {
            Stream<EptGoodsExpand> stream = vo.getExpands().stream().map(t -> {
                t.setGoodsId(vo.getGoodsId());
                EptGoodsExpand expand = new EptGoodsExpand();
                CglibBeanCopierUtils.copyProperties(t, expand);
                return expand;
            });
            List<EptGoodsExpand> expands = iEptGoodsService.mExpands(stream);
            iEptGoodsExpandService.saveBatch(expands);
        }
        return vo;
    }

    /**
     * 修改商品
     */
    @ResourceURL
    @Transactional(rollbackFor = Exception.class)
    @ApiOperation("修改商品")
    @PreAuthorize("hasAuthority('goods:goods:edit')")
    @PutMapping
    public Object edit(@RequestBody @Valid EptGoodsVo vo) {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        iEptGoodsService.permission(loginUser, vo.getGoodsId());
        // 原始数据
        EptGoodsVo rawData = iEptGoodsService.rawData(vo.getGoodsId());

        if (!iEptGoodsService.editVo(vo, EptGoods.class)) {
            throw new CustomI18nException();
        }
        iEptGoodsExpandService.remove(new LambdaQueryWrapper<EptGoodsExpand>().eq(EptGoodsExpand::getGoodsId, vo.getGoodsId()));
        if (vo.getExpands() != null) {
            Stream<EptGoodsExpand> stream = vo.getExpands().stream().map(t -> {
                t.setGoodsId(vo.getGoodsId());
                EptGoodsExpand expand = new EptGoodsExpand();
                CglibBeanCopierUtils.copyProperties(t, expand);
                return expand;
            });
            List<EptGoodsExpand> expands = iEptGoodsService.mExpands(stream);
            iEptGoodsExpandService.saveBatch(expands);
        }
        // 存储变更记录
        iEptGoodsService.recordData(loginUser.getUsername(), loginUser.getUser().getNickName(), "SUNLUX", rawData);
        // 下发关联的价签
        ModuleConfigure configure = new ModuleConfigure(TriggerType.GOODS_UPDATE, StrUtils.snowId());
        iModuleService.renderBachBySearch(configure, EptPriceTag::getGoodsId, vo.getGoodsId());
        iMediaService.branch(configure, null, vo.getGoodsId());
        return vo;
    }

    /**
     * 删除商品
     */
    @Transactional(rollbackFor = Exception.class)
    @ApiOperation("删除商品")
    @PreAuthorize("hasAuthority('goods:goods:remove')")
    @DeleteMapping("/{goodsIds}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable Long[] goodsIds) {
        iEptGoodsService.permissions(tokenService.getLoginUser(ServletUtils.getRequest()), goodsIds);

        if (!iEptGoodsService.removeByIds(Arrays.asList(goodsIds))) {
            throw new CustomI18nException();
        }
        // 删除其他属性值
        iEptGoodsExpandService.remove(new LambdaQueryWrapper<EptGoodsExpand>().in(EptGoodsExpand::getGoodsId, Arrays.asList(goodsIds)));
        // 解绑商品
        RefUtils.refObject(iEptPriceTagService, EptPriceTag::getGoodsId, goodsIds);
        return "SUCCESS";
    }

    /**
     * 获取商品拓展字段
     */
    @SuccessHandle
    @ApiOperation("获取商品扩展字段信息")
    @GetMapping("/findGoodsExpandFields")
    public Object findGoodsExpandFields(@RequestParam(name = "loadAll", required = false) Boolean load) {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        Long deptId = loginUser.getUser().getDeptId();
        // 不指定则加载公共字段
        LambdaQueryWrapper<EptGoodsField> wrapper = new LambdaQueryWrapper<EptGoodsField>().eq(load == null || Boolean.FALSE.equals(load), EptGoodsField::getIsDel, "Y").eq(EptGoodsField::getStatus, "0").and(wr -> wr.eq(EptGoodsField::getDeptId, deptId).or().isNull(EptGoodsField::getDeptId));
        List<EptGoodsField> list = iEptGoodsFieldService.list(wrapper);
        return list == null ? new ArrayList<>() : list;
    }

    /**
     * 验证条形码唯一
     */
    @GenParamValue
    @ApiOperation("验证条形码唯一")
    @PreAuthorize("hasAuthority('goods:goods:edit')")
    @GetMapping("/verifyBarCode")
    public Object exist(EptGoods obj) {
        LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<EptGoods>().ne(obj.getGoodsId() != null, EptGoods::getGoodsId, obj.getGoodsId()).eq(EptGoods::getDeptId, obj.getDeptId()).eq(EptGoods::getBarCode, obj.getBarCode());
        return iEptGoodsService.count(wrapper) > 0;
    }

    @SuccessHandle
    @ApiOperation("根据商品条码查询商品信息")
    @PreAuthorize("hasAuthority('goods:goods:query')")
    @GetMapping("/findGoodsByBarcode")
    public Object findGoodsByBarcode(HttpServletRequest request, @NotNull(message = "goods.input.barcode.empty") String barCode) {
        SysUser sysUser = tokenService.getLoginUser(request).getUser();
        EptGoods goods = iEptGoodsService.getOne(new LambdaQueryWrapper<EptGoods>().eq(EptGoods::getBarCode, barCode).eq(EptGoods::getDeptId, sysUser.getDeptId()));
        if (goods == null) {
            throw new CustomI18nException("data.queue.empty", barCode);
        }
        return iEptGoodsService.getGoods(goods);
    }

    /**
     * @param type 0批量商品 1批量改价
     */
    @ApiOperation("商品模板下载")
    @GetMapping("xlsx")
    public void downloadTemplate(HttpServletRequest request, HttpServletResponse resp, String type) {
        SysUser sysUser = tokenService.getLoginUser(request).getUser();
        try (OutputStream out = resp.getOutputStream()) {
            final Locale locale = tokenService.getBrowseLocale();
            String name = MessageUtils.message("filename.goods.batch", locale);
            byte[] bytes;
            // 商品模版
            if ("0".equals(type)) {
                // 表头
                List<List<String>> heads = RefUtils.refColumnsList(EptGoodsVo.class, Manifest.class, locale);
                // 自定义字段
                LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());

                List<EptGoodsField> fields = iEptGoodsFieldService.fieldsList(loginUser.getUser().getDeptId(), "Y");
                final LinkedHashMap<Long, String> linked = new LinkedHashMap<>(fields.stream().collect(Collectors.toMap(EptGoodsField::getFieldId, EptGoodsField::getFieldName)));
                // 扩展表头
                heads.addAll(linked.values().stream().map(List::of).collect(Collectors.toList()));

                bytes = EasyExcelUtils.exportExcel(name, heads, null);
            } else {
                name = MessageUtils.message("filename.goods.price.batch", locale);
                List<List<String>> strings = RefUtils.refColumnsList(EptGoodsVo.class, GoodsPriceXls.class, locale);
                bytes = EasyExcelUtils.exportExcel(name, strings, null);
            }
            resp.setContentType("application/octet-stream;charset=utf-8");
            resp.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(name + "_" + RandomStringUtils.randomNumeric(5) + ".xlsx", StandardCharsets.UTF_8));
            resp.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
            out.write(bytes);
            out.flush();
        } catch (IOException e) {
            throw new CustomI18nException("0".equals(type) ? "goods.batch.price.template" : "goods.batch.template", e);
        }
    }

    /**
     * @param file 文件
     * @param type 0批量商品 1批量改价
     */
    @SuccessHandle(false)
    @PostMapping("xlsx")
    public Object parseTemplate(@NotNull MultipartFile file, String type) throws Exception {
        SysUser sysUser = tokenService.getLoginUser(ServletUtils.getRequest()).getUser();
        if ("0".equals(type)) {
            return iEptGoodsService.goodsUpdate(sysUser, file.getBytes());
        } else {
            return iEptGoodsService.priceUpdate(sysUser, file.getBytes());
        }
    }

    @ApiOperation("一键共享/取消共享")
    @SuccessHandle
    @GetMapping(value = {"touchGenre/{type}", "touchShare/{type}"})
    public Object touchShare(@PathVariable("type") String type) {
        return iEptGoodsService.ounTouchShare(tokenService.getLoginUser(ServletUtils.getRequest()), type);
    }

    @ApiOperation("选中商品共享/取消共享")
    @SuccessHandle
    @PostMapping("share/{type}")
    public Object share(@RequestBody Long[] goodsIds, @PathVariable("type") String type) {
        return iEptGoodsService.selectShare(goodsIds, type);
    }

    @ApiOperation("商品数据批量新增")
    @SuccessHandle
    @PreAuthorize("hasAuthority('goods:goods:add')")
    @PostMapping("batch")
    public Object saasBatch(@RequestBody List<EptGoodsVo> list) {
        return iEptGoodsService.saasGoodsList(new EptGoodsVo(), list);
    }

    @SuccessHandle
    @PostMapping("batch/edit")
    public Object batchEdit(HttpServletRequest request, @RequestBody List<JSONObject> objects) {
        SysUser sysUser = tokenService.getLoginUser(request).getUser();
        return iEptGoodsService.batchGoods(sysUser.getDeptId(), objects, (msg, list) -> {
            Map<String, Object> resp = new HashMap<>();
            resp.put("msg", msg);
            resp.put("suc", list);
            return resp;
        });
    }

    @ApiOperation("商品数据批量改价")
    @SuccessHandle
    @PreAuthorize("hasAuthority('goods:goods:edit')")
    @PostMapping("batchPrice")
    public Object saasBatchPrice(@RequestBody List<EptGoodsVo> list) {
        return iEptGoodsService.saasGoodsPriceList(new EptGoodsVo(), list);
    }

    @ApiOperation("商品数据批量删除")
    @SuccessHandle
    @PreAuthorize("hasAuthority('goods:goods:remove')")
    @PostMapping("removeList")
    public Object saasBatchRemove(@RequestBody List<String> goodsIds) {
        if (goodsIds == null) return new ArrayList<>();
        if (!iEptGoodsService.removeByIds(goodsIds)) {
            return new ArrayList<>();
        }
        // 删除其他属性值
        iEptGoodsExpandService.remove(new LambdaQueryWrapper<EptGoodsExpand>().in(EptGoodsExpand::getGoodsId, goodsIds));
        // 解绑商品
        RefUtils.refObject(iEptPriceTagService, EptPriceTag::getGoodsId, goodsIds.toArray(Serializable[]::new));
        return goodsIds;
    }

    /**
     * 自动匹配素材
     */
    @GenParamValue
    @SuccessHandle
    @PreAuthorize("hasAuthority('goods:goods:edit')")
    @GetMapping("autoMatch")
    public Object autoMatch(EptGoods obj) {
        return iEptGoodsService.similarResource(obj.getDeptId());
    }

    @SuccessHandle
    @GetMapping("removeUrl/{goodsId}")
    public Object resetResource(@NotNull(message = "form.input.key.empty") @PathVariable("goodsId") Long goodsId) {
        iEptGoodsService.permission(tokenService.getLoginUser(ServletUtils.getRequest()), goodsId);
        return iEptGoodsService.clearResource(goodsId);
    }

}