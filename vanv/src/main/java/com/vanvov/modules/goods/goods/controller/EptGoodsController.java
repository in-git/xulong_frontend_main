package com.vanvov.modules.goods.goods.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.annotation.Log;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.core.domain.model.LoginUser;
import com.vanvov.common.enums.BusinessType;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.poi.ExcelUtil;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.expand.vo.EptGoodsExpandVo;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.goods.goods.vo.EptGoodsVo;
import com.vanvov.modules.v2.common.annotation.SuccessHandle;
import com.vanvov.modules.v2.common.mqtt.service.SendService;
import com.vanvov.modules.v2.common.utils.EasyExcelUtils;
import com.vanvov.modules.v2.excel.vo.EptGoodsImportTemplateVo;
import com.vanvov.modules.v2.excel.vo.EptGoodsPriceUpdate;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.FileOutputStream;
import java.io.IOException;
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

    private final TokenService tokenService;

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
            String name = "/" + UUID.randomUUID() + "_商品.xlsx";
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
        } catch (IOException e) {
            throw new CustomException("仓库数据导出失败");
        }
    }

    /**
     * 获取商品详细信息
     */
    @ApiOperation("获取商品详细信息")
    @PreAuthorize("@ss.hasPermi('goods:goods:query')")
    @GetMapping("/{goodsId}")
    public Object getInfo(@NotNull(message = "主键不能为空") @PathVariable("goodsId") Long goodsId) {
        EptGoods obj = iEptGoodsService.getById(goodsId);
        if (obj == null) {
            throw new CustomException("没有查询到与[" + goodsId + "]相关的商品");
        }
        EptGoodsVo goods = new EptGoodsVo();
        BeanUtils.copyProperties(obj, goods);

        Map<Long, EptGoodsExpand> mExpand = iEptGoodsExpandService.list(new LambdaQueryWrapper<EptGoodsExpand>().eq(EptGoodsExpand::getGoodsId, goods.getGoodsId())).stream().collect(Collectors.toMap(EptGoodsExpand::getFieldId, t -> t, (t1, t2) -> t1));

        LambdaQueryWrapper<EptGoodsField> wrapper = new LambdaQueryWrapper<EptGoodsField>().eq(EptGoodsField::getIsDel, "Y").eq(EptGoodsField::getStatus, "0");
        List<EptGoodsField> list = iEptGoodsFieldService.list(wrapper);
        goods.setExpands(list.stream().map(t -> {
            EptGoodsExpandVo vo = new EptGoodsExpandVo();
            BeanUtils.copyProperties(t, vo);
            if (mExpand.containsKey(t.getFieldId())) {
                BeanUtils.copyProperties(mExpand.get(t.getFieldId()), vo);
            }
            return vo;
        }).collect(Collectors.toList()));

        return goods;
    }

    /**
     * 新增商品
     */
    @Transactional(rollbackFor = Exception.class)
    @ApiOperation("新增商品")
    @PreAuthorize("@ss.hasPermi('goods:goods:add')")
    @PostMapping
    public Object add(@RequestBody EptGoodsVo vo) {
        EptGoods target = new EptGoods();
        BeanUtils.copyProperties(vo, target);
        if (!iEptGoodsService.save(target)) {
            throw new CustomException("商品添加失败");
        }
        List<EptGoodsExpand> expands = vo.getExpands().stream().map(t -> {
            t.setGoodsId(target.getGoodsId());
            EptGoodsExpand expand = new EptGoodsExpand();
            BeanUtils.copyProperties(t, expand);
            return expand;
        }).collect(Collectors.toList());
        iEptGoodsExpandService.saveBatch(expands);
        return vo;
    }

    /**
     * 修改商品
     */
    @Transactional(rollbackFor = Exception.class)
    @ApiOperation("修改商品")
    @PreAuthorize("@ss.hasPermi('goods:goods:edit')")
    @PutMapping
    public Object edit(@RequestBody EptGoodsVo vo) {
        EptGoods target = new EptGoods();
        BeanUtils.copyProperties(vo, target);
        if (!iEptGoodsService.updateById(target)) {
            throw new CustomException("商品修改失败");
        }
        iEptGoodsExpandService.remove(new LambdaQueryWrapper<EptGoodsExpand>().eq(EptGoodsExpand::getGoodsId, target.getGoodsId()));
        List<EptGoodsExpand> expands = vo.getExpands().stream().map(t -> {
            t.setGoodsId(target.getGoodsId());
            EptGoodsExpand expand = new EptGoodsExpand();
            BeanUtils.copyProperties(t, expand);
            return expand;
        }).collect(Collectors.toList());
        iEptGoodsExpandService.saveBatch(expands);
        // todo 待迁移
        SpringUtils.getBean(SendService.class).goodsUpdate(target);
        return vo;
    }

    /**
     * 删除商品
     */
    @Transactional(rollbackFor = Exception.class)
    @ApiOperation("删除商品")
    @PreAuthorize("@ss.hasPermi('goods:goods:remove')")
    @Log(title = "商品", businessType = BusinessType.DELETE)
    @DeleteMapping("/{goodsIds}")
    public Object remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] goodsIds) {
        if (!iEptGoodsService.removeByIds(Arrays.asList(goodsIds))) {
            throw new CustomException("商品删除失败");
        }
        // 删除拓展属性值
        iEptGoodsExpandService.remove(new LambdaQueryWrapper<EptGoodsExpand>().in(EptGoodsExpand::getGoodsId, Arrays.asList(goodsIds)));
        return "商品删除成功";
    }

    /**
     * 获取商品拓展字段
     */
    @SuccessHandle
    @ApiOperation("获取商品扩展字段信息")
    @GetMapping("/findGoodsExpandFields")
    public Object findGoodsExpandFields() {
        LambdaQueryWrapper<EptGoodsField> wrapper = new LambdaQueryWrapper<EptGoodsField>().eq(EptGoodsField::getIsDel, "Y").eq(EptGoodsField::getStatus, "0");
        List<EptGoodsField> list = iEptGoodsFieldService.list(wrapper);
        return list == null ? new ArrayList<>() : list;
    }

    /**
     * 验证条形码唯一
     */
    @SuccessHandle
    @ApiOperation("验证条形码唯一")
    @PreAuthorize("@ss.hasPermi('goods:goods:edit')")
    @GetMapping("/verifyBarCode")
    public Object verifyBarCode(EptGoods obj) {
        LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<EptGoods>().ne(obj.getGoodsId() != null, EptGoods::getGoodsId, obj.getGoodsId()).eq(EptGoods::getBarCode, obj.getBarCode());
        return iEptGoodsService.count(wrapper) > 0;
    }

    /**
     * 商品改价模板下载
     */
    @SuccessHandle(1)
    @ApiOperation("商品改价模板下载")
    @PreAuthorize("@ss.hasPermi('goods:goods:batchChangePrice')")
    @GetMapping("/downPriceTemplate")
    public Object downPriceTemplate() {
        try {
            byte[] bytes = EasyExcelUtils.exportExcel(null, EptGoodsPriceUpdate.class, "商品批量改价模板", null);
            String name = "/" + UUID.randomUUID() + "_商品批量改价模板.xlsx";
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
        } catch (IOException e) {
            throw new CustomException("商品批量改价模板导出失败");
        }
    }

    /**
     * 商品模板下载
     */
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
            String name = "/" + UUID.randomUUID() + "_商品批量导入模板.xlsx";
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
        } catch (IOException e) {
            throw new CustomException("商品批量导入模板导出失败");
        }
    }

    /**
     * @param file          excel文件
     * @param updateSupport 是否支持更新操作
     * @param type          导入数据类型 import:导入商品信息 price:批量改价
     * @author mds
     * @DateTime 2021年10月12日 上午11:33:32
     * 商品数据导入、批量改价
     */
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

}
