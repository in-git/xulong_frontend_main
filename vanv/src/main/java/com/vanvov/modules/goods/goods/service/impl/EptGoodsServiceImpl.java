package com.vanvov.modules.goods.goods.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.enums.TriggerType;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.domain.ModuleConfigure;
import com.vanvov.modules.common.service.IModuleService;
import com.vanvov.modules.common.utils.EasyExcelUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.expand.vo.EptGoodsExpandVo;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.mapper.EptGoodsMapper;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.goods.goods.vo.EptGoodsVo;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.mapper.EptPriceTagMapper;
import com.vanvov.system.domain.SysUser;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;
import java.util.function.BiFunction;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author vanv
 * @version 1.0
 * @description 商品业务层处理
 * @date 2022-12-23
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class EptGoodsServiceImpl extends ServiceImpl<EptGoodsMapper, EptGoods> implements IEptGoodsService {
    private final IEptGoodsFieldService iEptGoodsFieldService;

    private final IEptGoodsExpandService iEptGoodsExpandService;

    private final IModuleService iModuleService;

    private IPage<EptGoodsVo> convertPage(EptGoodsVo vo, IPage<EptGoodsVo> iPage) {
        if (iPage == null || iPage.getRecords() == null || iPage.getRecords().isEmpty()) return new Page<>();

        List<Long> longs = iPage.getRecords().stream().map(EptGoodsVo::getGoodsId).collect(Collectors.toList());
        Stream<EptGoodsVo> stream = iPage.getRecords().stream();
        // 已绑定各个尺寸的数量
        if ("0".equals(vo.getParams().get("queryType"))) {
            LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<EptPriceTag>().select(EptPriceTag::getGoodsId, EptPriceTag::getTagCode, EptPriceTag::getResolutionId).eq(longs.size() == 1, EptPriceTag::getGoodsId, longs.get(0)).in(longs.size() > 1, EptPriceTag::getGoodsId, longs);
            List<EptPriceTag> priceTags = SpringUtils.getBean(EptPriceTagMapper.class).selectList(wrapper);
            if (priceTags != null && !priceTags.isEmpty()) {
                Map<Long, List<EptPriceTag>> mTags = priceTags.stream().collect(Collectors.groupingBy(EptPriceTag::getGoodsId));
                iPage.setRecords(stream.peek(t -> {
                    if (mTags.containsKey(t.getGoodsId())) {

                        t.setTagCount(mTags.get(t.getGoodsId()).stream().collect(Collectors.groupingBy(EptPriceTag::getResolutionId)).entrySet().stream().map(entry -> {
                            Map<String, Object> obj = new HashMap<>();
                            obj.put("resolutionId", entry.getKey());
                            obj.put("count", entry.getValue().size());
                            return obj;
                        }).collect(Collectors.toList()));
                    }
                }).collect(Collectors.toList()));
            }
        }
        // 商品扩展字段值
        else {
            LambdaQueryChainWrapper<EptGoodsExpand> wrapper = iEptGoodsExpandService.lambdaQuery();
            if (longs.size() == 1) {
                wrapper.eq(EptGoodsExpand::getGoodsId, longs.get(0));
            } else {
                wrapper.in(EptGoodsExpand::getGoodsId, longs);
            }
            Map<Long, List<EptGoodsExpandVo>> mExpands = wrapper.list().stream().map(t -> CglibBeanCopierUtils.copyProperties(t, EptGoodsExpandVo.class)).collect(Collectors.groupingBy(EptGoodsExpandVo::getGoodsId));
            if (!mExpands.isEmpty()) {
                iPage.setRecords(stream.peek(t -> {
                    if (mExpands.containsKey(t.getGoodsId())) {
                        t.setExpands(mExpands.get(t.getGoodsId()));
                    }
                }).collect(Collectors.toList()));
            }
        }
        return iPage;
    }

    /**
     * 商品 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue
    @Override
    public IPage<EptGoodsVo> mListPage(EptGoodsVo vo) {
        IPage<EptGoodsVo> page = new Page<>();
        if (vo == null) {
            vo = new EptGoodsVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());

        return convertPage(vo, baseMapper.mListPage(page, vo));
    }

    /**
     * @param vo 查询条件
     */
    @GenParamValue
    @Override
    public List<EptGoodsVo> mList(EptGoodsVo vo) {
        if (vo == null) new EptGoodsVo();
        List<EptGoodsVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    @Override
    public EptGoodsVo getGoods(EptGoods obj) {
        EptGoodsVo goods = new EptGoodsVo();
        CglibBeanCopierUtils.copyProperties(obj, goods);

        Map<Long, EptGoodsExpand> mExpand = iEptGoodsExpandService.list(new LambdaQueryWrapper<EptGoodsExpand>().eq(EptGoodsExpand::getGoodsId, goods.getGoodsId())).stream().collect(Collectors.toMap(EptGoodsExpand::getFieldId, t -> t, (t1, t2) -> t1));

        LambdaQueryWrapper<EptGoodsField> wrapper = new LambdaQueryWrapper<EptGoodsField>().eq(EptGoodsField::getIsDel, "Y").eq(EptGoodsField::getStatus, "0").eq(EptGoodsField::getDeptId, obj.getDeptId());
        List<EptGoodsField> list = iEptGoodsFieldService.list(wrapper);
        Stream<EptGoodsExpandVo> stream = list.stream().map(t -> {
            EptGoodsExpandVo vo = new EptGoodsExpandVo();
            CglibBeanCopierUtils.copyProperties(t, vo);
            if (mExpand.containsKey(t.getFieldId())) {
                CglibBeanCopierUtils.copyProperties(mExpand.get(t.getFieldId()), vo);
            }
            return vo;
        });
        goods.setExpands(stream.collect(Collectors.toList()));

        return goods;
    }

    /**
     * @param deptId 门店ID
     * @param bytes  文件流
     */
    private String parseFile(Long deptId, byte[] bytes, BiFunction<Integer, List<Map<String, String>>, String> func) throws IOException {
        List<Map<String, String>> maps = EasyExcelUtils.parseExcel(bytes);
        if (maps.isEmpty()) {
            throw new CustomI18nException("poi.read.invalid");
        }
        // 查询本店的所有商品
        Map<String, Long> mGoods = lambdaQuery().select(EptGoods::getGoodsId, EptGoods::getBarCode, EptGoods::getGoodsName).eq(EptGoods::getDeptId, deptId).isNotNull(EptGoods::getBarCode).list().stream().collect(Collectors.toMap(EptGoods::getBarCode, EptGoods::getGoodsId));
        // 可用字段
        List<EptGoodsField> fields = iEptGoodsFieldService.fieldsList(deptId, null);
        String name = fields.stream().filter(t -> "barCode".equals(t.getFieldCode())).map(EptGoodsField::getFieldName).findFirst().orElse("条形码");
        Map<String, String> mFields = fields.stream().collect(Collectors.toMap(EptGoodsField::getFieldName, EptGoodsField::getFieldCode, (v1, v2) -> v1));
        List<Map<String, String>> goods = maps.stream().map(t -> {
            Set<Map.Entry<String, String>> entries = t.entrySet();
            // 转成键值对
            Map<String, String> mMap = entries.stream().filter(t1 -> StringUtils.isNotBlank(t1.getValue())).filter(t1 -> mFields.containsKey(t1.getKey())).collect(Collectors.toMap(t1 -> mFields.get(t1.getKey()), Map.Entry::getValue));
            mMap.put("goodsId", "" + mGoods.get(t.get(name)));
            return mMap;
        }).collect(Collectors.toList());
        // 执行后续操作
        return func.apply(maps.size(), goods);
    }

    /**
     * @param bytes 表格数据
     */
    @Override
    public String priceUpdate(SysUser sysUser, byte[] bytes) throws IOException {
        return parseFile(sysUser.getDeptId(), bytes, (integer, maps) -> {
            // 无效数据项
            EptGoods[] goods = maps.stream().map(t -> {
                int i = 0;
                if (!StrUtils.isFloat(t.get("retailPrice"))) {
                    t.remove("retailPrice");
                    i++;
                }
                if (!StrUtils.isFloat(t.get("memberPrice"))) {
                    t.remove("memberPrice");
                    i++;
                }
                if (!StrUtils.isFloat(t.get("salePrice"))) {
                    t.remove("salePrice");
                    i++;
                }
                EptGoods eptGoods = JSON.parseObject(JSON.toJSONBytes(t), EptGoods.class);
                return i == 3 ? null : eptGoods;
            }).filter(Objects::nonNull).filter(t -> StringUtils.isNotBlank(t.getBarCode())).toArray(EptGoods[]::new);

            int count = 0;
            List<Long> products = new ArrayList<>();
            // 无效条码
            List<String> barcodeList = new ArrayList<>();
            // 更新失败
            List<String> failList = new ArrayList<>();
            for (EptGoods t : goods) {
                if (t.getGoodsId() == null) {
                    barcodeList.add(t.getBarCode());
                    continue;
                }
                // 改价失败
                if (!updateById(t)) {
                    failList.add(t.getBarCode());
                    continue;
                }
                products.add(t.getGoodsId());
                count++;
            }

            StringBuilder failure = new StringBuilder();
            if (!barcodeList.isEmpty()) {
                failure.append(MessageUtils.message("goods.batch.not.match.barcode", String.join("、", barcodeList)));
            }
            if (!failList.isEmpty()) {
                failure.append(MessageUtils.message("goods.batch.price.fail", String.join("、", failList)));
            }
            // 下发
            iModuleService.renderBachBySearch(new ModuleConfigure(TriggerType.GOODS_UPDATE), EptPriceTag::getGoodsId, products.toArray(Object[]::new));
            String message = (failure.length() > 0) ? (failure.toString()) : "[NONE]";
            if (count == 0) {
                throw new CustomI18nException("goods.batch.error", message);
            }
            return MessageUtils.message("goods.batch.success", count, (integer - count), integer, message);
        });
    }

    /**
     * 值转对象
     *
     * @param goodId  商品ID
     * @param expands 扩展属性
     * @param mFields 有效属性
     */
    private static List<EptGoodsExpand> map2GoodsExpand(long goodId, Map<String, String> expands, Map<String, Long> mFields) {
        List<EptGoodsExpand> expandList = new ArrayList<>();
        for (Map.Entry<String, String> entry : expands.entrySet()) {
            if (mFields.containsKey(entry.getKey())) {
                EptGoodsExpand expand = new EptGoodsExpand();
                expand.setGoodsId(goodId);
                expand.setFieldId(mFields.get(entry.getKey()));
                expand.setValue(entry.getValue());
                expandList.add(expand);
            }
        }
        return expandList;
    }

    /**
     * @param bytes 表格数据
     */
    @Override
    public String goodsUpdate(SysUser sysUser, byte[] bytes) throws IOException {
        return parseFile(sysUser.getDeptId(), bytes, (integer, maps) -> {
            // 扩展属性
            Map<String, Long> mFields = iEptGoodsFieldService.fieldsList(sysUser.getDeptId(), "Y").stream().collect(Collectors.toMap(EptGoodsField::getFieldCode, EptGoodsField::getFieldId, (v1, v2) -> v1));
            List<String> codeList = new ArrayList<>();
            List<String> failList = new ArrayList<>();
            List<String> failExpands = new ArrayList<>();

            int count = 0;
            List<Long> products = new ArrayList<>();

            for (Map<String, String> t : maps) {
                if (!StrUtils.isFloat(t.get("retailPrice"))) {
                    t.remove("retailPrice");
                }
                if (!StrUtils.isFloat(t.get("memberPrice"))) {
                    t.remove("memberPrice");
                }
                if (!StrUtils.isFloat(t.get("salePrice"))) {
                    t.remove("salePrice");
                }
                EptGoods goods = JSON.parseObject(JSON.toJSONBytes(t), EptGoods.class);
                // 缺少条码
                if (StringUtils.isBlank(goods.getBarCode())) {
                    codeList.add(goods.getGoodsName());
                    continue;
                }
                if (goods.getGoodsId() == null) {
                    goods.setDeptId(sysUser.getDeptId());
                    goods.setCreateBy(sysUser.getUserName());
                } else {
                    goods.setUpdateBy(sysUser.getUserName());
                }
                if (!saveOrUpdate(goods)) {
                    failList.add(goods.getGoodsName());
                    continue;
                }
                List<EptGoodsExpand> expands = map2GoodsExpand(goods.getGoodsId(), t, mFields);
                expands = mExpands(expands.stream());
                count++;
                products.add(goods.getGoodsId());
                // 删除原有的扩展字段
                iEptGoodsExpandService.remove(new LambdaQueryWrapper<EptGoodsExpand>().eq(EptGoodsExpand::getGoodsId, goods.getGoodsId()));
                if (!expands.isEmpty()) {
                    if (!iEptGoodsExpandService.saveBatch(expands)) {
                        failExpands.add(goods.getGoodsName());
                    }
                }
            }

            StringBuilder failure = new StringBuilder();
            if (!codeList.isEmpty()) {
                failure.append(MessageUtils.message("goods.batch.not.found.barcode", String.join("、", codeList)));
            }
            if (!failList.isEmpty()) {
                failure.append(MessageUtils.message("goods.batch.fail", String.join("、", codeList)));
            }
            if (!failExpands.isEmpty()) {
                failure.append(MessageUtils.message("goods.batch.expand.fail", String.join("、", failExpands)));
            }
            // 下发
            iModuleService.renderBachBySearch(new ModuleConfigure(TriggerType.GOODS_UPDATE), EptPriceTag::getGoodsId, products.toArray(Object[]::new));

            String message = (failure.length() > 0) ? (failure.toString()) : "";
            if (count == 0) {
                throw new CustomI18nException("goods.batch.error", message);
            }
            return MessageUtils.message("goods.batch.success", count, (integer - count), integer, message);
        });
    }

    @Override
    public List<EptGoodsExpand> mExpands(Stream<EptGoodsExpand> stream) {
        return stream.filter(t -> Objects.nonNull(t.getGoodsId())).filter(t -> Objects.nonNull(t.getFieldId())).filter(t -> StringUtils.isNotBlank(t.getValue())).distinct().collect(Collectors.toList());
    }

    @GenParamValue
    @Override
    public Map<String, Object> saasGoodsList(EptGoodsVo vo, List<EptGoodsVo> list) {
        Map<String, Object> res = new HashMap<>();
        res.put("msg", "[]");
        res.put("suc", "[]");
        if (list == null || list.isEmpty()) return res;
        // 查询已经存在的数据
        Set<String> hash = new HashSet<>(lambdaQuery().select(EptGoods::getBarCode).eq(EptGoods::getDeptId, vo.getDeptId()).list()).stream().map(EptGoods::getBarCode).collect(Collectors.toSet());
        List<String> strings = new ArrayList<>();
        List<EptGoodsVo> voList = new ArrayList<>();
        // 写入数据
        for (EptGoodsVo t : list) {
            if (StringUtils.isBlank(t.getBarCode())) {
                strings.add(t.getGoodsName() + ": barcode is null");
                continue;
            }
            if (hash.contains(t.getBarCode())) {
                strings.add(t.getGoodsName() + ": barcode already exists");
                continue;
            }
            EptGoods eptGoods = CglibBeanCopierUtils.copyProperties(t, EptGoods.class);
            eptGoods.setDeptId(vo.getDeptId());

            // 删除原有的扩展字段
            iEptGoodsExpandService.remove(new LambdaQueryWrapper<EptGoodsExpand>().eq(EptGoodsExpand::getGoodsId, eptGoods.getGoodsId()));
            try {
                if (!save(eptGoods)) {
                    strings.add(t.getGoodsName() + ": insert error");
                    continue;
                }
                voList.add(CglibBeanCopierUtils.copyProperties(eptGoods, EptGoodsVo.class));
                if (t.getExpands() != null) {
                    try {
                        Stream<EptGoodsExpand> stream = t.getExpands().stream().map(t1 -> {
                            EptGoodsExpand expand = new EptGoodsExpand();
                            expand.setGoodsId(eptGoods.getGoodsId());
                            expand.setFieldId(t1.getFieldId());
                            expand.setValue(t1.getValue());
                            return expand;
                        });
                        iEptGoodsExpandService.saveBatch(mExpands(stream));
                    } catch (Exception ignored) {
                    }
                } else if (StringUtils.isNotBlank(t.getExtendParams())) {
                    // 查询扩展字段
                    Map<String, Long> mFields = iEptGoodsFieldService.lambdaQuery().eq(EptGoodsField::getDeptId, eptGoods.getDeptId()).list().stream().collect(Collectors.toMap(EptGoodsField::getFieldCode, EptGoodsField::getFieldId, (v1, v2) -> v1));
                    if (mFields.isEmpty()) continue;

                    try {
                        Map<String, String> mHash = JSON.parseObject(t.getExtendParams(), new TypeReference<>() {
                        });
                        Stream<EptGoodsExpand> stream = mHash.entrySet().stream().map(tt -> {
                            EptGoodsExpand expand = new EptGoodsExpand();
                            expand.setGoodsId(eptGoods.getGoodsId());
                            expand.setFieldId(mFields.get(tt.getKey()));
                            expand.setValue(tt.getValue());
                            return expand;
                        });
                        iEptGoodsExpandService.saveBatch(mExpands(stream));
                    } catch (Exception ignored) {
                    }
                }
            } catch (Exception e) {
                strings.add(t.getGoodsName() + ": " + e.getMessage());
            }
        }
        res.put("msg", strings);
        res.put("suc", voList);
        return res;
    }

    @GenParamValue
    @Override
    public Map<String, Object> saasGoodsPriceList(EptGoodsVo vo, List<EptGoodsVo> list) {
        Map<String, Object> res = new HashMap<>();
        res.put("msg", "[]");
        res.put("suc", "[]");
        if (list == null || list.isEmpty()) return res;
        List<String> strings = new ArrayList<>();
        List<EptGoodsVo> voList = new ArrayList<>();
        // 查询已经存在的数据
        Set<Long> hash = new HashSet<>(lambdaQuery().select(EptGoods::getGoodsId).eq(EptGoods::getDeptId, vo.getDeptId()).list()).stream().map(EptGoods::getGoodsId).collect(Collectors.toSet());
        for (EptGoodsVo t : list) {
            if (!hash.contains(t.getGoodsId())) {
                strings.add(t.getGoodsId() + ": NOT_EXISTS");
                continue;
            }
            boolean retail = t.getRetailPrice() == null;
            boolean member = t.getMemberPrice() == null;
            boolean sale = t.getSalePrice() == null;
            if (retail && member && sale) {
                strings.add(t.getGoodsId() + ": PRICE_ALL_NULL");
                continue;
            }
            LambdaUpdateChainWrapper<EptGoods> wrapper = lambdaUpdate().set(!retail, EptGoods::getRetailPrice, t.getRetailPrice()).set(!member, EptGoods::getMemberPrice, t.getMemberPrice()).set(!sale, EptGoods::getSalePrice, t.getSalePrice());
            if (!wrapper.eq(EptGoods::getGoodsId, t.getGoodsId()).update()) {
                strings.add(t.getGoodsId() + ": UPDATE_FAILED");
            } else {
                voList.add(t);
            }
        }
        Object[] objects = voList.stream().map(EptGoodsVo::getGoodsId).toArray(Object[]::new);
        iModuleService.renderBachBySearch(new ModuleConfigure(TriggerType.GOODS_UPDATE), EptPriceTag::getGoodsId, objects);
        res.put("msg", strings);
        res.put("suc", voList);
        return res;
    }
}