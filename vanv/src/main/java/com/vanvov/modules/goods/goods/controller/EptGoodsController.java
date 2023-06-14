package com.vanvov.modules.goods.goods.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.core.domain.entity.SysUser;
import com.vanvov.common.core.domain.model.LoginUser;
import com.vanvov.common.enums.TriggerType;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.poi.ExcelUtil;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.common.service.IModuleService;
import com.vanvov.modules.common.utils.EasyExcelUtils;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.goods.goods.vo.EptGoodsImportTemplateVo;
import com.vanvov.modules.goods.goods.vo.EptGoodsPriceUpdate;
import com.vanvov.modules.goods.goods.vo.EptGoodsVo;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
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
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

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
    private final TokenService tokenService;
    private final IModuleService iModuleService;

    /**
     * 查询商品
     */
    @ApiOperation("查询商品")
    @PreAuthorize("@ss.hasPermi('goods:goods:list')")
    @GetMapping("/list")
    public Object list(EptGoodsVo param) {
        return iEptGoodsService.mListPage(param);
    }

    /**
     * 导出商品
     */
    @ApiOperation("导出商品")
    @PreAuthorize("@ss.hasPermi('goods:goods:export')")
    @GetMapping("/export")
    public Object export(EptGoodsVo param) {
        List<EptGoodsVo> list = iEptGoodsService.mList(param);
        try {
            byte[] bytes = EasyExcelUtils.exportExcel(list, EptGoodsVo.class, "商品", null);
            String name = UUID.randomUUID() + "_商品.xlsx";
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
        } catch (IOException e) {
            throw new CustomI18nException("data.output.error");
        }
    }

    /**
     * 获取商品详细信息
     */
    @ApiOperation("获取商品详细信息")
    @PreAuthorize("@ss.hasPermi('goods:goods:query')")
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
    @GenParamValue(scope = true)
    @Transactional(rollbackFor = Exception.class)
    @ApiOperation("新增商品")
    @PreAuthorize("@ss.hasPermi('goods:goods:add')")
    @PostMapping
    public Object add(@RequestBody @Valid EptGoodsVo vo) {
        if (!iEptGoodsService.addVo(vo, EptGoods.class)) {
            throw new CustomI18nException();
        }
        if (vo.getExpands() != null) {
            List<EptGoodsExpand> expands = vo.getExpands().stream().map(t -> {
                t.setGoodsId(vo.getGoodsId());
                EptGoodsExpand expand = new EptGoodsExpand();
                CglibBeanCopierUtils.copyProperties(t, expand);
                return expand;
            }).collect(Collectors.toList());
            iEptGoodsExpandService.saveBatch(expands);
        }

        return vo;
    }

    /**
     * 修改商品
     */
    @Transactional(rollbackFor = Exception.class)
    @ApiOperation("修改商品")
    @PreAuthorize("@ss.hasPermi('goods:goods:edit')")
    @PutMapping
    public Object edit(@RequestBody @Valid EptGoodsVo vo) {
        if (!iEptGoodsService.editVo(vo, EptGoods.class)) {
            throw new CustomI18nException();
        }
        iEptGoodsExpandService.remove(new LambdaQueryWrapper<EptGoodsExpand>().eq(EptGoodsExpand::getGoodsId, vo.getGoodsId()));
        if (vo.getExpands() != null) {
            List<EptGoodsExpand> expands = vo.getExpands().stream().map(t -> {
                t.setGoodsId(vo.getGoodsId());
                EptGoodsExpand expand = new EptGoodsExpand();
                CglibBeanCopierUtils.copyProperties(t, expand);
                return expand;
            }).collect(Collectors.toList());
            iEptGoodsExpandService.saveBatch(expands);
        }
        // 下发关联的价签
        Long[] tags = iModuleService.relationTagList(EptPriceTag::getGoodsId, vo.getGoodsId()).stream().map(EptPriceTag::getTagId).filter(Objects::nonNull).toArray(Long[]::new);
        iModuleService.renderBachBind(null, TriggerType.GOODS_UPDATE, tags);
        return vo;
    }

    /**
     * 删除商品
     */
    @Transactional(rollbackFor = Exception.class)
    @ApiOperation("删除商品")
    @PreAuthorize("@ss.hasPermi('goods:goods:remove')")
    @DeleteMapping("/{goodsIds}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable Long[] goodsIds) {
        if (!iEptGoodsService.removeByIds(Arrays.asList(goodsIds))) {
            throw new CustomI18nException();
        }
        // 删除其他属性值
        iEptGoodsExpandService.remove(new LambdaQueryWrapper<EptGoodsExpand>().in(EptGoodsExpand::getGoodsId, Arrays.asList(goodsIds)));
        // 解绑
        iEptPriceTagService.refObject(EptPriceTag::getGoodsId, goodsIds);
        return "SUCCESS";
    }

    /**
     * 获取商品拓展字段
     */
    @SuccessHandle
    @ApiOperation("获取商品扩展字段信息")
    @GetMapping("/findGoodsExpandFields")
    public Object findGoodsExpandFields() {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        Long deptId = loginUser.getUser().getDeptId();
        LambdaQueryWrapper<EptGoodsField> wrapper = new LambdaQueryWrapper<EptGoodsField>().eq(EptGoodsField::getIsDel, "Y").eq(EptGoodsField::getStatus, "0").and(wr -> wr.eq(EptGoodsField::getDeptId, deptId).or().isNull(EptGoodsField::getDeptId));
        List<EptGoodsField> list = iEptGoodsFieldService.list(wrapper);
        return list == null ? new ArrayList<>() : list;
    }

    /**
     * 验证条形码唯一
     */
    @GenParamValue(scope = true)
    @ApiOperation("验证条形码唯一")
    @PreAuthorize("@ss.hasPermi('goods:goods:edit')")
    @GetMapping("/verifyBarCode")
    public Object exist(EptGoods obj) {
        LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<EptGoods>().ne(obj.getGoodsId() != null, EptGoods::getGoodsId, obj.getGoodsId()).eq(EptGoods::getDeptId, obj.getDeptId()).eq(EptGoods::getBarCode, obj.getBarCode());
        return iEptGoodsService.count(wrapper) > 0;
    }

    @SuccessHandle
    @ApiOperation("根据商品条码查询商品信息")
    @PreAuthorize("@ss.hasPermi('goods:goods:query')")
    @GetMapping("/findGoodsByBarcode")
    public Object findGoodsByBarcode(@NotNull(message = "goods.input.barcode.empty") String barCode) {
        EptGoods goods = iEptGoodsService.getOne(new LambdaQueryWrapper<EptGoods>().eq(EptGoods::getBarCode, barCode));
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
            byte[] bytes;
            String name = "商品批量模版";
            // 商品模版
            if ("0".equals(type)) {
                List<List<String>> header = iEptGoodsFieldService.lambdaQuery().eq(EptGoodsField::getStatus, "0").and(wr -> wr.eq(EptGoodsField::getDeptId, sysUser.getDeptId()).or().isNull(EptGoodsField::getDeptId)).list().stream().map(EptGoodsField::getFieldName).map(Arrays::asList).collect(Collectors.toList());
                bytes = EasyExcelUtils.exportExcel(name, header);
            } else {
                name = "商品改价模版";
                bytes = EasyExcelUtils.exportExcel(null, EptGoodsPriceUpdate.class, name, null);
            }
            resp.setContentType("application/octet-stream;charset=utf-8");
            resp.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(String.format("%s_%s.xlsx", name, RandomStringUtils.randomNumeric(5)), StandardCharsets.UTF_8));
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
    @SuccessHandle(1)
    @PostMapping("xlsx")
    public Object parseTemplate(HttpServletRequest request, @NotNull MultipartFile file, String type) throws Exception {
        String username = tokenService.getLoginUser(request).getUsername();
        if ("0".equals(type)) {
            // TODO change export func
            ExcelUtil<EptGoodsImportTemplateVo> util = new ExcelUtil<>(EptGoodsImportTemplateVo.class);
            List<EptGoodsImportTemplateVo> goodsList = util.importExcel(file.getInputStream());
            return iEptGoodsService.importGoods(goodsList, true, username);
        } else {
            List<EptGoodsPriceUpdate> updates = EasyExcelUtils.parseExcel(file.getBytes(), EptGoodsPriceUpdate.class);
            return iEptGoodsService.batchChangePrice(updates, true, username);
        }
    }

    /**
     * 商品改价模板下载
     */
    @Deprecated
    @SuccessHandle(1)
    @ApiOperation("商品改价模板下载")
    @PreAuthorize("@ss.hasPermi('goods:goods:batchChangePrice')")
    @GetMapping("/downPriceTemplate")
    public Object downPriceTemplate() {
        try {
            byte[] bytes = EasyExcelUtils.exportExcel(null, EptGoodsPriceUpdate.class, "商品批量改价模板", null);
            String name = UUID.randomUUID() + "_商品批量改价模板.xlsx";
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
        } catch (IOException e) {
            throw new CustomI18nException("goods.batch.price.template");
        }
    }

    /**
     * 商品模板下载
     */
    @Deprecated
    @SuccessHandle(1)
    @ApiOperation("商品模板下载")
    @PreAuthorize("@ss.hasPermi('goods:goods:batchChangePrice')")
    @GetMapping("/downImportTemplate")
    public Object downImportTemplate() {
        try {
            String[] strings = {"商品名称", "条形码", "计价单位", "零售价", "会员价", "促销价", "二维码URL"};
            List<List<String>> header = Arrays.stream(strings).map(Arrays::asList).collect(Collectors.toList());
            LambdaQueryWrapper<EptGoodsField> wrapper = new LambdaQueryWrapper<EptGoodsField>().eq(EptGoodsField::getIsDel, "Y").eq(EptGoodsField::getStatus, "0");
            List<List<String>> fields = iEptGoodsFieldService.list(wrapper).stream().map(t -> Collections.singletonList(t.getFieldName())).collect(Collectors.toList());
            header.addAll(fields);

            byte[] bytes = EasyExcelUtils.exportExcel("商品批量导入模板", header);
            String name = UUID.randomUUID() + "_商品批量导入模板.xlsx";
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
        } catch (IOException e) {
            throw new CustomI18nException("goods.batch.template");
        }
    }

    /**
     * @param file          excel文件
     * @param updateSupport 是否支持更新操作
     * @param type          导入数据类型 import:导入商品信息 price:批量改价
     * @author mds
     * 商品数据导入、批量改价
     */
    @Deprecated
    @ApiOperation("商品数据导入、批量改价")
    @SuccessHandle(value = 1)
    @PreAuthorize("@ss.hasAnyPermi('goods:goods:import, goods:goods:batchChangePrice')")
    @PostMapping("/importGoods")
    public Object importGoods(MultipartFile file, int updateSupport, @RequestParam("utype") String type) throws Exception {

        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        String username = loginUser.getUsername();
        if ("import".equals(type)) {
            // todo change to easyExcel
            ExcelUtil<EptGoodsImportTemplateVo> util = new ExcelUtil<>(EptGoodsImportTemplateVo.class);
            List<EptGoodsImportTemplateVo> goodsList = util.importExcel(file.getInputStream());
            return iEptGoodsService.importGoods(goodsList, updateSupport == 0, username);
        }
        if ("price".equals(type)) {
            List<EptGoodsPriceUpdate> updates = EasyExcelUtils.parseExcel(file.getBytes(), EptGoodsPriceUpdate.class);
            return iEptGoodsService.batchChangePrice(updates, updateSupport == 0, username);
        }

        return "未执定义的操作";
    }

    @ApiOperation("商品数据批量新增")
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('goods:goods:add')")
    @PostMapping("batch")
    public Object saasBatch(@RequestBody List<EptGoodsVo> list) {
        return iEptGoodsService.saasGoodsList(new EptGoodsVo(), list);
    }

    @ApiOperation("商品数据批量改价")
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('goods:goods:edit')")
    @PostMapping("batchPrice")
    public Object saasBatchPrice(@RequestBody List<EptGoodsVo> list) {
        return iEptGoodsService.saasGoodsPriceList(new EptGoodsVo(), list);
    }

    @ApiOperation("商品数据批量删除")
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('goods:goods:remove')")
    @PostMapping("removeList")
    public Object saasBatchRemove(@RequestBody List<String> goodsIds) {
        if (goodsIds == null) return new ArrayList<>();
        if (!iEptGoodsService.removeByIds(goodsIds)) {
            return new ArrayList<>();
        }
        // 删除其他属性值
        iEptGoodsExpandService.remove(new LambdaQueryWrapper<EptGoodsExpand>().in(EptGoodsExpand::getGoodsId, goodsIds));
        // 解绑
        iEptPriceTagService.refObject(EptPriceTag::getGoodsId, goodsIds.toArray(Serializable[]::new));
        return goodsIds;
    }
}