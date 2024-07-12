package com.vanvov.modules.goods.goods.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.TypeReference;
import com.alibaba.fastjson2.filter.SimplePropertyPreFilter;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hankcs.hanlp.HanLP;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.enums.TriggerType;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.annotation.GoodsPriceXls;
import com.vanvov.modules.common.annotation.Manifest;
import com.vanvov.modules.common.domain.KvObject;
import com.vanvov.modules.common.domain.ModuleConfigure;
import com.vanvov.modules.common.domain.Similar;
import com.vanvov.modules.common.domain.SimilarResult;
import com.vanvov.modules.common.service.IMediaService;
import com.vanvov.modules.common.service.IModuleService;
import com.vanvov.modules.common.utils.RefUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.goods.category.domain.EptGoodsCategory;
import com.vanvov.modules.goods.category.service.IEptGoodsCategoryService;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.expand.vo.EptGoodsExpandVo;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.mapper.EptGoodsMapper;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.goods.goods.vo.EptGoodsVo;
import com.vanvov.modules.goods.record.domain.EptGoodsRecord;
import com.vanvov.modules.goods.record.service.IEptGoodsRecordService;
import com.vanvov.modules.library.domain.EptResourceLibrary;
import com.vanvov.modules.library.service.IEptResourceLibraryService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.mapper.EptPriceTagMapper;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.saas.domain.EptSaasMap;
import com.vanvov.modules.saas.mapper.EptSaasMapMapper;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.mapper.EptStoreMapper;
import com.vanvov.system.domain.SysUser;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.xm.Similarity;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.*;
import java.util.function.BiFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author vanv
 * @version 1.0
 * @description 商品业务层处理
 * @date 2022-12-23
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class EptGoodsServiceImpl extends ServiceImpl<EptGoodsMapper, EptGoods> implements IEptGoodsService {
    private final IEptResourceLibraryService iEptResourceLibraryService;

    private final IEptGoodsFieldService iEptGoodsFieldService;

    private final IEptGoodsExpandService iEptGoodsExpandService;

    private final IEptGoodsCategoryService iEptGoodsCategoryService;

    private final IEptGoodsRecordService iEptGoodsRecordService;

    private final EptSaasMapMapper saasMapMapper;

    private final EptStoreMapper storeMapper;

    private final IModuleService iModuleService;

    private final IMediaService iMediaService;

    private final TokenService tokenService;

    private IPage<EptGoodsVo> convertPage(EptGoodsVo vo, IPage<EptGoodsVo> iPage) {
        if (iPage == null || iPage.getRecords() == null || iPage.getRecords().isEmpty()) return new Page<>();

        List<Long> longs = iPage.getRecords().stream().map(EptGoodsVo::getGoodsId).collect(Collectors.toList());
        Stream<EptGoodsVo> stream = iPage.getRecords().stream();
        // 已绑定各个尺寸的数量
        if ("0".equals(vo.getParams().get("queryType"))) {
            LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(EptPriceTag::getGoodsId, EptPriceTag::getRef, EptPriceTag::getTagCode, EptPriceTag::getResolutionId)
                    .and(wr -> wr.eq(longs.size() == 1, EptPriceTag::getGoodsId, longs.get(0))
                            .in(longs.size() > 1, EptPriceTag::getGoodsId, longs)
                            // JSON交集
                            .or().apply("JSON_OVERLAPS(JSON_EXTRACT(`ref`,'$[*].value'),JSON_ARRAY(" + longs.stream().map(t -> "'" + t + "'").collect(Collectors.joining(",")) + "))"));

            List<EptPriceTag> priceTags = SpringUtils.getBean(EptPriceTagMapper.class).selectList(wrapper);
            if (priceTags != null && !priceTags.isEmpty()) {

                Map<Long, List<EptPriceTag>> mTags = priceTags.stream().map(t -> {
                    if (t.getGoodsId() == null) {
                        return t.getRef().toJavaList(JSONObject.class).stream().map(t1 -> {
                            EptPriceTag copied = CglibBeanCopierUtils.copyProperties(t, EptPriceTag.class);
                            copied.setGoodsId(t1.getLong("value"));
                            return copied;
                        });
                    }
                    return Stream.of(t);
                }).reduce(Stream::concat).map(t -> t.collect(Collectors.toList())).orElse(new ArrayList<>()).stream().filter(t -> t.getGoodsId() != null).collect(Collectors.groupingBy(EptPriceTag::getGoodsId));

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
    @GenParamValue(children = true)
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
    @GenParamValue(children = true)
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
        // 处理图片
        String photo = obj.getGoodsPhoto();
        if (photo == null || photo.isEmpty() || "#".equals(photo)) {
            goods.setGoodsPhoto(null);
        } else {
            goods.setGoodsPhoto(StrUtils.preUrlReplace(VanvConfig.getHttpPre(), photo));
        }
        // 视频
        String video = obj.getGoodsVideo();
        if (video == null || video.isEmpty() || "#".equals(video)) {
            goods.setGoodsVideo(null);
        } else {
            goods.setGoodsVideo(StrUtils.preUrlReplace(VanvConfig.getProfile(), video));
            // 封面
            LambdaQueryWrapper<EptResourceLibrary> tWrapper = new LambdaQueryWrapper<>();
            tWrapper.select(EptResourceLibrary::getCover).isNotNull(EptResourceLibrary::getCover).eq(EptResourceLibrary::getUri, video);
            String string = iEptResourceLibraryService.list(tWrapper).stream().map(EptResourceLibrary::getCover).findFirst().orElse(null);
            goods.setCover(string);
        }

        // 写入门店名称
        LambdaQueryWrapper<EptStore> tWrapper = new LambdaQueryWrapper<>();
        tWrapper.select(EptStore::getStoreNo, EptStore::getStoreName).eq(EptStore::getId, goods.getDeptId());
        EptStore one = storeMapper.selectOne(tWrapper);
        goods.setStoreName(one == null ? null : one.getStoreName());
        return goods;
    }


    /**
     * @param goodsList 商品数据
     * @param isBarcode 根据条码执行
     */
    private Map<String, Long> refGoodsMap(List<EptGoods> goodsList, boolean isBarcode) {
        if (goodsList == null || goodsList.isEmpty()) return new HashMap<>();

        return goodsList.stream().filter(t -> StringUtils.isNotBlank(isBarcode ? t.getBarCode() : t.getSku()))
                .collect(Collectors.toMap(t -> (isBarcode ? t.getBarCode() : t.getSku()).strip(), EptGoods::getGoodsId, (v1, v2) -> v1));
    }

    /**
     * @param mMap 映射数据
     */
    private Long refGoodsId(Map<String, Long> mMap, String string) {
        return string == null ? null : mMap.get(string.strip());
    }


    /**
     * @param bytes 表格数据
     */
    @Override
    public String priceUpdate(SysUser sysUser, byte[] bytes) {
        final Locale locale = SpringUtils.getBean(TokenService.class).getBrowseLocale();
        List<EptGoodsVo> list = RefUtils.refExcel2Object(EptGoodsVo.class, GoodsPriceXls.class, bytes, locale);
        if (list.isEmpty()) throw new CustomI18nException("poi.read.invalid");

        Long deptId = sysUser.getDeptId();
        // 查询本店的所有商品
        List<EptGoods> goodsLists = lambdaQuery().select(EptGoods::getGoodsId, EptGoods::getBarCode, EptGoods::getSku, EptGoods::getGoodsName).eq(EptGoods::getDeptId, deptId).list();
        Map<String, Long> mGoods = refGoodsMap(goodsLists, true);
        Map<String, Long> mGoodsSku = refGoodsMap(goodsLists, false);
        // 无效条码
        List<String> barcodeList = new ArrayList<>();
        // 价格有误
        List<String> priceList = new ArrayList<>();
        List<EptGoods> goodsList = list.stream().filter(t -> StringUtils.isNotBlank(t.getBarCode()) || StringUtils.isNotBlank(t.getSku())).map(t -> {
            Long id = refGoodsId(mGoods, t.getBarCode());
            if ((id = id == null ? refGoodsId(mGoodsSku, t.getSku()) : id) != null) {
                t.setGoodsId(id);
                t.setDeptId(deptId);
                if (digits(t)) {
                    priceList.add(t.getBarCode() == null ? t.getSku() : t.getBarCode());
                    return null;
                }
                return CglibBeanCopierUtils.copyProperties(t, EptGoods.class);
            }
            barcodeList.add(t.getBarCode() == null ? t.getSku() : t.getBarCode());
            return null;
        }).filter(Objects::nonNull).collect(Collectors.toList());

        String message = "[NONE]";
        if (!barcodeList.isEmpty()) {
            message = MessageUtils.message(locale, "goods.batch.not.match.barcode", String.join("、", barcodeList));
        }
        if (!priceList.isEmpty()) {
            message = ("[NONE]".equals(message) ? "" : message) + MessageUtils.message(locale, "goods.input.price") + ":" + String.join("、", priceList);
        }

        int integer = list.size();
        List<EptGoodsVo> objects = new ArrayList<>();
        LambdaUpdateWrapper<EptGoods> wrapper = new LambdaUpdateWrapper<>();
        for (EptGoods t : goodsList) {
            // 原始数据
            EptGoodsVo rawData = rawData(t.getGoodsId());

            wrapper.eq(EptGoods::getGoodsId, t.getGoodsId())
                    .set(EptGoods::getRetailPrice, t.getRetailPrice())
                    .set(EptGoods::getMemberPrice, t.getMemberPrice())
                    .set(EptGoods::getSalePrice, t.getSalePrice());
            if (baseMapper.update(wrapper) > 0) {
                objects.add(rawData);
            }
            wrapper.clear();
        }
        if (!objects.isEmpty()) {
            // 存储下发记录
            recordData(sysUser.getUserName(), sysUser.getNickName(), "SUNLUX", objects.toArray(EptGoodsVo[]::new));
            // 下发数据
            ModuleConfigure configure = new ModuleConfigure(TriggerType.GOODS_UPDATE, StrUtils.snowId());
            Object[] val = objects.stream().map(EptGoodsVo::getGoodsId).toArray(Object[]::new);
            iModuleService.renderBachBySearch(configure, EptPriceTag::getGoodsId, val);
            iMediaService.branch(configure, null, val);
            return MessageUtils.message(locale, "goods.batch.success", objects.size(), (integer - objects.size()), integer, message.replace("[NONE]", ""), locale);
        }
        // 全部更新失败
        if ("[NONE]".equals(message)) {
            throw new CustomI18nException("goods.batch.success", 0, integer, integer);
        }
        // 其他错误
        throw new CustomI18nException("goods.batch.error", message);
    }

    private final Pattern pattern = Pattern.compile("^\\d{1,10}(\\.\\d{1,2})?$");

    private boolean digits(String string) {
        return string != null && !string.isEmpty() && !pattern.matcher(string).matches();
    }

    /**
     * 防止价格越界
     */
    private boolean digits(@NotNull EptGoodsVo t) {

        if (t.getRetailPrice() != null && !pattern.matcher(t.getRetailPrice().toString()).matches()) {
            return true;
        }
        if (t.getMemberPrice() != null && !pattern.matcher(t.getMemberPrice().toString()).matches()) {
            return true;
        }
        return t.getSalePrice() != null && !pattern.matcher(t.getSalePrice().toString()).matches();
    }

    /**
     * @param bytes 表格数据
     */
    @Override
    public String goodsUpdate(SysUser sysUser, byte[] bytes) {
        final Locale locale = SpringUtils.getBean(TokenService.class).getBrowseLocale();
        // 公共字段
        Set<String> stringSet = RefUtils.refColumnsList(EptGoodsVo.class, Manifest.class, locale).stream().map(t -> t.get(0)).collect(Collectors.toSet());
        Long deptId = sysUser.getDeptId();
        String userName = sysUser.getUserName();
        // 扩展属性
        final Map<String, Long> mFields = iEptGoodsFieldService.fieldsList(deptId, "Y").stream().collect(Collectors.toMap(t -> t.getFieldName().strip(), EptGoodsField::getFieldId, (v1, v2) -> v1));

        List<EptGoodsVo> list = RefUtils.refExcel2Object(EptGoodsVo.class, Manifest.class, bytes, locale, (t, m) -> {
            List<EptGoodsExpandVo> expands = new ArrayList<>();
            for (Map.Entry<String, String> entry : m.entrySet()) {
                String key = entry.getKey().strip();
                // 新增字段
                if (!mFields.containsKey(key) && !stringSet.contains(key)) {
                    EptGoodsField field = new EptGoodsField();
                    field.setFieldName(key);
                    String string = iEptGoodsFieldService.genFieldCode(deptId);
                    field.setFieldCode(string);
                    field.setFieldType("0");
                    field.setIsDel("Y");
                    field.setStatus("0");
                    field.setShare("0");
                    field.setDeptId(deptId);
                    field.setCreateBy(userName);
                    field.setCreateTime(new Date());

                    if (iEptGoodsFieldService.save(field)) {
                        mFields.put(key, field.getFieldId());
                    }
                }
                // 扩展字段值填充
                if (mFields.containsKey(key)) {
                    EptGoodsExpandVo expand = new EptGoodsExpandVo();
                    expand.setFieldId(mFields.get(key));
                    expand.setValue(entry.getValue());
                    expands.add(expand);
                }
            }
            t.setExpands(expands);
        });

        // 查询本门店的所有分类
        Set<String> strings = iEptGoodsCategoryService.lambdaQuery().select(EptGoodsCategory::getCategoryName).eq(EptGoodsCategory::getDeptId, deptId).list().stream().map(EptGoodsCategory::getCategoryName).collect(Collectors.toSet());

        // 查询本店的所有商品
        List<EptGoods> goodsList = lambdaQuery().select(EptGoods::getGoodsId, EptGoods::getBarCode, EptGoods::getSku, EptGoods::getGoodsName).eq(EptGoods::getDeptId, deptId).list();
        Map<String, Long> mGoods = refGoodsMap(goodsList, true);
        Map<String, Long> mGoodsSku = refGoodsMap(goodsList, false);
        int count = 0;
        List<Long> products = new ArrayList<>();
        List<String> failList = new ArrayList<>();
        List<String> priceList = new ArrayList<>();
        List<String> failExpands = new ArrayList<>();

        for (EptGoodsVo t : list) {
            EptGoods goods = CglibBeanCopierUtils.copyProperties(t, EptGoods.class);
            Long id = refGoodsId(mGoods, t.getBarCode());
            id = id == null ? refGoodsId(mGoodsSku, t.getSku()) : id;
            goods.setGoodsId(id);

            if (id == null) {
                goods.setBarCode(t.getBarCode());
                goods.setSku(t.getSku());
                goods.setDeptId(deptId);
                goods.setCreateBy(sysUser.getUserName());
            } else {
                goods.setDeptId(deptId);
                goods.setUpdateBy(sysUser.getUserName());
            }

            if (StrUtils.isBlank(t.getGoodsName()) || StrUtils.isBlank(t.getBarCode())) {
                log.warn("product name or barcode is empty! {}", t);
                if (StrUtils.isNotBlank(t.getGoodsName())) {
                    failList.add(t.getGoodsName());
                } else if (StrUtils.isNotBlank(t.getBarCode())) {
                    failList.add(t.getBarCode());
                }
                continue;
            }

            // 校验价格长度
            if (digits(t)) {
                if (StrUtils.isNotBlank(t.getGoodsName())) {
                    priceList.add(t.getGoodsName());
                } else if (StrUtils.isNotBlank(t.getBarCode())) {
                    priceList.add(t.getBarCode());
                }
                continue;
            }
            // 原始数据
            EptGoodsVo rawData = rawData(goods.getGoodsId());
            if (!saveOrUpdate(goods)) {
                failList.add(goods.getGoodsName());
                continue;
            }
            if (id != null) {
                recordData(sysUser.getUserName(), sysUser.getNickName(), "SUNLUX", rawData);
            }

            // 增添分类
            String categoryName = goods.getCategory();
            if (StringUtils.isNotBlank(categoryName) && !strings.contains(categoryName)) {
                EptGoodsCategory category = new EptGoodsCategory();
                category.setCategoryName(categoryName);
                category.setStatus("0");
                category.setDeptId(deptId);
                category.setCreateBy(sysUser.getUserName());
                category.setCreateTime(new Date());
                if (iEptGoodsCategoryService.save(category)) {
                    strings.add(categoryName);
                }
            }

            count++;
            products.add(goods.getGoodsId());
            // 删除原有的扩展字段
            iEptGoodsExpandService.remove(new LambdaQueryWrapper<EptGoodsExpand>().eq(EptGoodsExpand::getGoodsId, goods.getGoodsId()));
            if (!t.getExpands().isEmpty()) {
                List<EptGoodsExpand> tExpands = t.getExpands().stream().map(t1 -> {
                    EptGoodsExpand expand = CglibBeanCopierUtils.copyProperties(t1, EptGoodsExpand.class);
                    expand.setGoodsId(goods.getGoodsId());
                    return expand;
                }).collect(Collectors.toList());
                if (!iEptGoodsExpandService.saveBatch(tExpands)) {
                    failExpands.add(goods.getGoodsName());
                }
            }
        }

        int integer = list.size();

        String message = "[NONE]";
        if (!failList.isEmpty()) {
            message = MessageUtils.message(locale, "goods.batch.fail", String.join("、"));
        }

        if (!priceList.isEmpty()) {
            String string = MessageUtils.message(locale, "goods.input.price") + ":" + String.join("、", priceList);
            message = message.equals("[NONE]") ? string : (message + string);
        }

        if (!failExpands.isEmpty()) {
            String tm = MessageUtils.message(locale, "goods.batch.expand.fail", String.join("、", failExpands));
            message = message.equals("[NONE]") ? tm : (message + tm);
        }
        // 下发
        if (count > 0) {
            ModuleConfigure configure = new ModuleConfigure(TriggerType.GOODS_UPDATE, StrUtils.snowId());
            Object[] val = products.toArray(Object[]::new);
            iModuleService.renderBachBySearch(configure, EptPriceTag::getGoodsId, val);
            iMediaService.branch(configure, null, val);
            return MessageUtils.message(locale, "goods.batch.success", count, (integer - count), integer, message.replace("[NONE]", ""));
        }
        throw new CustomI18nException("goods.batch.error", message);
    }

    @Override
    public List<EptGoodsExpand> mExpands(Stream<EptGoodsExpand> stream) {
        return stream.filter(t -> Objects.nonNull(t.getGoodsId())).filter(t -> Objects.nonNull(t.getFieldId())).filter(t -> StringUtils.isNotBlank(t.getValue())).distinct().collect(Collectors.toList());
    }

    @Override
    public <T> T batchGoods(Long deptId, List<JSONObject> objects, BiFunction<List<Map<String, String>>, List<EptGoodsVo>, T> func) {
        if (objects == null || objects.isEmpty()) return func.apply(new ArrayList<>(), new ArrayList<>());
        // 查询商品
        LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptGoods::getGoodsId, EptGoods::getBarCode, EptGoods::getSku).eq(EptGoods::getDeptId, deptId);
        List<EptGoods> goodsList = baseMapper.selectList(wrapper);
        goodsList = goodsList == null ? new ArrayList<>() : goodsList;

        Map<String, Long> mGoods = goodsList.stream().filter(t -> StringUtils.isNotBlank(t.getBarCode())).collect(Collectors.toMap(EptGoods::getBarCode, EptGoods::getGoodsId));
        Set<String> keySet = mGoods.keySet();

        Set<String> strings = goodsList.stream().map(EptGoods::getSku).filter(StringUtils::isNotBlank).collect(Collectors.toSet());

        // 查询字段
        LambdaQueryWrapper<EptGoodsField> tWrapper = new LambdaQueryWrapper<>();
        tWrapper.select(EptGoodsField::getFieldId, EptGoodsField::getFieldCode).isNotNull(EptGoodsField::getFieldCode).and(wr -> wr.eq(EptGoodsField::getDeptId, 0).or().eq(EptGoodsField::getDeptId, deptId));
        List<EptGoodsField> goodsFields = iEptGoodsFieldService.list(tWrapper);

        Map<String, Long> mFields = goodsFields.stream().collect(Collectors.toMap(EptGoodsField::getFieldCode, EptGoodsField::getFieldId, (v1, v2) -> v1));

        Locale locale = tokenService.getBrowseLocale();
        // 名称为空
        String nMessage = MessageUtils.message(locale, "goods.input.name.empty");
        // 条码为空
        String bMessage = MessageUtils.message(locale, "goods.input.barcode.empty");
        // 价格有误
        String pMessage = MessageUtils.message(locale, "goods.input.price");
        // SKU
        String sMessage = MessageUtils.message(locale, "goods.input.sku.exist");
        // 添加/更新
        String sqlMessage = MessageUtils.message(locale, "goods.saas.write.failed");
        // 错误消息
        List<Map<String, String>> error = new ArrayList<>();
        // 成功列表
        List<EptGoodsVo> suc = new ArrayList<>();
        int i = 0;
        for (JSONObject object : objects) {
            // 行号
            i += 1;
            String index = "ROW_" + i;
            // 名称
            String name = object.getString("goodsName");
            if (name == null || name.isEmpty()) {
                error.add(Map.of(index, nMessage));
                continue;
            }
            // 条码
            String barcode = object.getString("barCode");
            if (barcode == null || barcode.isEmpty()) {
                error.add(Map.of(name, bMessage));
                continue;
            }
            // 价格校验
            if (digits(object.getString("retailPrice")) || digits(object.getString("memberPrice")) || digits(object.getString("salePrice"))) {
                error.add(Map.of(name, pMessage));
                continue;
            }
            // SKU
            if (strings.contains(object.getString("sku"))) {
                error.add(Map.of(name, sMessage));
                continue;
            }
            Map<String, String> mExtends = JSON.parseObject(object.getString("extendParams"), new TypeReference<>() {
            });

            // 添加字段
            List<EptGoodsField> fieldList = mExtends.keySet().stream().filter(t -> !mFields.containsKey(t)).map(t -> {
                EptGoodsField field = new EptGoodsField();
                field.setFieldCode(t);
                field.setFieldName(t);
                field.setDeptId(deptId);
                return field;
            }).collect(Collectors.toList());
            if (!fieldList.isEmpty()) {
                if (iEptGoodsFieldService.saveBatch(fieldList)) {
                    Map<String, Long> nFields = fieldList.stream().collect(Collectors.toMap(EptGoodsField::getFieldCode, EptGoodsField::getFieldId));
                    mFields.putAll(nFields);
                }
            }
            // 商品
            EptGoods t = object.toJavaObject(EptGoods.class);
            t.setDeptId(deptId);
            // 已存在商品
            if (keySet.contains(barcode)) {
                t.setGoodsId(mGoods.get(barcode));
            }
            if (!saveOrUpdate(t)) {
                error.add(Map.of(name, sqlMessage));
                continue;
            }

            List<EptGoodsExpand> expands = mExtends.entrySet().stream().map(t1 -> {
                EptGoodsExpand expand = new EptGoodsExpand();
                expand.setGoodsId(t.getGoodsId());
                expand.setFieldId(mFields.get(t1.getKey()));
                expand.setValue(t1.getValue());
                return expand;
            }).collect(Collectors.toList());
            // 清除原有的扩展字段值
            iEptGoodsExpandService.remove(new LambdaQueryWrapper<EptGoodsExpand>().eq(EptGoodsExpand::getGoodsId, t.getGoodsId()));
            // 重写扩展项
            iEptGoodsExpandService.saveBatch(expands);

            EptGoodsVo copied = CglibBeanCopierUtils.copyProperties(t, EptGoodsVo.class);
            copied.setExpands(expands.stream().map(t1 -> CglibBeanCopierUtils.copyProperties(t1, EptGoodsExpandVo.class)).collect(Collectors.toList()));
            suc.add(copied);
        }

        // 触发下发操作
        Object[] objectList = suc.stream().map(EptGoodsVo::getGoodsId).toArray(Object[]::new);
        ModuleConfigure configure = new ModuleConfigure(TriggerType.GOODS_UPDATE, StrUtils.snowId());
        iModuleService.renderBachBySearch(configure, EptPriceTag::getGoodsId, objectList);
        iMediaService.branch(configure, null, objectList);
        return func.apply(error, suc);
    }

    @GenParamValue
    @Override
    public Map<String, Object> saasGoodsList(EptGoodsVo vo, List<EptGoodsVo> list) {
        Map<String, Object> res = new HashMap<>();
        res.put("msg", "[]");
        res.put("suc", "[]");
        if (list == null || list.isEmpty()) return res;
        // 查询已经存在的数据
        LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptGoods::getBarCode).eq(EptGoods::getDeptId, vo.getDeptId()).isNotNull(EptGoods::getBarCode);
        List<EptGoods> goodsList = baseMapper.selectList(wrapper);
        Set<String> hash = goodsList == null ? new HashSet<>() : goodsList.stream().map(EptGoods::getBarCode).collect(Collectors.toSet());

        List<String> strings = new ArrayList<>();
        List<EptGoodsVo> voList = new ArrayList<>();

        Locale locale = tokenService.getBrowseLocale();
        // 写入数据
        for (EptGoodsVo t : list) {
            if (StrUtils.isBlank(t.getGoodsName())) {
                log.warn("product name is empty! {}", t);
                continue;
            }
            if (StringUtils.isBlank(t.getBarCode())) {
                strings.add(MessageUtils.message(locale, "goods.saas.barcode.empty", t.getGoodsName()));
                continue;
            }
            if (hash.contains(t.getBarCode())) {
                strings.add(MessageUtils.message(locale, "goods.saas.barcode.exist", t.getGoodsName()));
                continue;
            }
            // 校验价格长度
            if (digits(t)) {
                strings.add(MessageUtils.message(locale, "goods.input.price"));
                continue;
            }

            EptGoods eptGoods = CglibBeanCopierUtils.copyProperties(t, EptGoods.class);
            eptGoods.setDeptId(vo.getDeptId());

            // 删除原有的扩展字段
            iEptGoodsExpandService.remove(new LambdaQueryWrapper<EptGoodsExpand>().eq(EptGoodsExpand::getGoodsId, eptGoods.getGoodsId()));
            try {
                if (!save(eptGoods)) {
                    strings.add(MessageUtils.message(locale, "goods.saas.failed", t.getGoodsName()));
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

        List<Long> invalid = new ArrayList<>();
        List<Long> failed = new ArrayList<>();
        List<Long> price = new ArrayList<>();

        SysUser sysUser = tokenService.getLoginUser(ServletUtils.getRequest()).getUser();

        List<EptGoodsVo> success = new ArrayList<>();
        // 查询已经存在的数据
        Set<Long> hash = new HashSet<>(lambdaQuery().select(EptGoods::getGoodsId).eq(EptGoods::getDeptId, vo.getDeptId()).list()).stream().map(EptGoods::getGoodsId).collect(Collectors.toSet());
        for (EptGoodsVo t : list) {
            if (!hash.contains(t.getGoodsId())) {
                invalid.add(t.getGoodsId());
                continue;
            }
            if (digits(t)) {
                price.add(t.getGoodsId());
                continue;
            }
            // 记录变价
            LambdaQueryWrapper<EptSaasMap> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(EptSaasMap::getPlatform).eq(EptSaasMap::getUid, sysUser.getUserName());
            EptSaasMap one = saasMapMapper.selectOne(wrapper);
            String platform = one == null ? "UNKNOWN" : one.getPlatform();
            // 原始数据
            EptGoodsVo rawData = rawData(t.getGoodsId());

            LambdaUpdateWrapper<EptGoods> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(EptGoods::getGoodsId, t.getGoodsId()).set(EptGoods::getRetailPrice, t.getRetailPrice()).set(EptGoods::getMemberPrice, t.getMemberPrice()).set(EptGoods::getSalePrice, t.getSalePrice());
            if (update(updateWrapper)) {
                t.setDeptId(vo.getDeptId());
                success.add(t);
                recordData(sysUser.getUserName(), sysUser.getNickName(), platform, rawData);
            } else {
                failed.add(t.getGoodsId());
            }
        }
        Object[] objects = success.stream().map(EptGoodsVo::getGoodsId).toArray(Object[]::new);
        ModuleConfigure configure = new ModuleConfigure(TriggerType.GOODS_UPDATE, StrUtils.snowId());
        iModuleService.renderBachBySearch(configure, EptPriceTag::getGoodsId, objects);
        iMediaService.branch(configure, null, objects);

        Locale locale = tokenService.getBrowseLocale();
        // 错误消息
        List<String> message = new ArrayList<>();
        // 无效商品ID
        if (!invalid.isEmpty()) {
            String string = MessageUtils.message(locale, "goods.saas.invalid.id");
            message.add(string + ":" + invalid.stream().map(t -> "" + t).collect(Collectors.joining("、")));
        }
        // 更新失败商品ID
        if (!failed.isEmpty()) {
            String string = MessageUtils.message(locale, "goods.saas.price.error");
            message.add(string + ":" + failed.stream().map(t -> "" + t).collect(Collectors.joining("、")));
        }
        // 商品价格超出范围
        if (!price.isEmpty()) {
            String string = MessageUtils.message(locale, "goods.input.price");
            message.add(string + ":" + price.stream().map(t -> "" + t).collect(Collectors.joining("、")));
        }
        res.put("msg", message);
        res.put("suc", success);
        return res;
    }

    @Override
    public void permission(LoginUser loginUser, Serializable id) {
        List<SFunction<EptGoods, ?>> params = new ArrayList<>();
        params.add(EptGoods::getDeptId);
        params.add(EptGoods::getGoodsName);
        iPermission(loginUser, id, EptGoods::getGoodsId, t -> new KvObject<>(t.getDeptId(), t.getGoodsName()), params);
    }

    @Override
    public void permissions(LoginUser loginUser, Serializable[] id) {
        List<SFunction<EptGoods, ?>> params = new ArrayList<>();
        params.add(EptGoods::getDeptId);
        params.add(EptGoods::getGoodsName);
        iPermissions(loginUser, id, EptGoods::getGoodsId, t -> new KvObject<>(t.getDeptId(), t.getGoodsName()), params);
    }

    /**
     * 共享/取消共享
     *
     * @param uWrapper 商品属性更新
     * @param wrapper  标签更新
     */
    @SneakyThrows
    private int share(LambdaUpdateWrapper<EptGoods> uWrapper, LambdaQueryWrapper<EptGoods> wrapper) {
        uWrapper.set(EptGoods::getShare, wrapper == null ? "1" : "0");
        // 解除绑定
        if (wrapper != null) {
            IEptPriceTagService priceTagService = SpringUtils.getBean(IEptPriceTagService.class);
            // 设置属性的商品
            List<EptGoods> goodsList = baseMapper.selectList(wrapper);

            LambdaUpdateWrapper<EptPriceTag> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.set(EptPriceTag::getGoodsId, null);

            for (Map.Entry<Long, List<EptGoods>> entry : goodsList.stream().collect(Collectors.groupingBy(EptGoods::getDeptId)).entrySet()) {
                if (entry.getKey() == null) continue;
                List<Long> value = entry.getValue().stream().map(EptGoods::getGoodsId).distinct().collect(Collectors.toList());

                priceTagService.lambdaUpdate().set(EptPriceTag::getGoodsId, null).ne(EptPriceTag::getDeptId, entry.getKey()).eq(value.size() == 1, EptPriceTag::getGoodsId, value.get(0)).in(value.size() > 1, EptPriceTag::getGoodsId, value).update();
            }
        }
        // 更新商品类型(0私有 1共享)
        return baseMapper.update(null, uWrapper);
    }

    @SneakyThrows
    @Override
    public int selectShare(Long[] id, String share) {
        if (id == null || id.length == 0) return 0;

        LambdaUpdateWrapper<EptGoods> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(id.length == 1, EptGoods::getGoodsId, id[0]).in(id.length > 1, EptGoods::getGoodsId, Arrays.asList(id));
        if ("1".equals(share)) {
            return share(updateWrapper, null);
        }

        LambdaQueryWrapper<EptGoods> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(id.length == 1, EptGoods::getGoodsId, id[0]).in(id.length > 1, EptGoods::getGoodsId, Arrays.asList(id));
        return share(updateWrapper, queryWrapper);
    }

    @SneakyThrows
    @Override
    public int ounTouchShare(LoginUser loginUser, String share) {
        // 所在门店ID
        Long deptId = loginUser.getUser().getDeptId();
        LambdaUpdateWrapper<EptGoods> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(EptGoods::getDeptId, deptId);
        if ("1".equals(share)) {
            return share(updateWrapper, null);
        }

        LambdaQueryWrapper<EptGoods> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EptGoods::getDeptId, deptId);
        return share(updateWrapper, queryWrapper);
    }

    @Override
    public List<SimilarResult<String>> similarResource(Long deptId) {
        // 读取上级门店
        LambdaQueryWrapper<EptStore> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(EptStore::getParentId).eq(EptStore::getId, deptId);
        EptStore store = storeMapper.selectOne(queryWrapper);
        // 共有输错
        List<Long> parents = new ArrayList<>(List.of(0L));
        if (store != null) {
            parents.add(store.getParentId());
        }
        // 查询所有素材
        LambdaQueryWrapper<EptResourceLibrary> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptResourceLibrary::getResId, EptResourceLibrary::getName, EptResourceLibrary::getWord, EptResourceLibrary::getUri, EptResourceLibrary::getType)
                // 图片或视频
                .and(wr -> wr.eq(EptResourceLibrary::getType, "0").or().eq(EptResourceLibrary::getType, "1"))
                // 已通过审核
                .eq(EptResourceLibrary::getStatus, "0")
                // 链接地址不为空
                .isNotNull(EptResourceLibrary::getUri)
                // 本门店的素材及共享素材
                .and(wr -> wr.eq(EptResourceLibrary::getDeptId, deptId).or(wr1 -> wr1.eq(EptResourceLibrary::getShare, "1").in(EptResourceLibrary::getDeptId, parents)));

        List<EptResourceLibrary> libraries = iEptResourceLibraryService.list(wrapper);
        // 门店素材为空
        if (libraries.isEmpty()) {
            log.warn("门店 {} 没有素材.", deptId);
            return new ArrayList<>();
        }
        // 门店商品
        LambdaQueryWrapper<EptGoods> tWrapper = new LambdaQueryWrapper<>();
        tWrapper.select(EptGoods::getGoodsId, EptGoods::getGoodsName, EptGoods::getGoodsPhoto, EptGoods::getGoodsVideo)
                .eq(EptGoods::getDeptId, deptId)
                .isNotNull(EptGoods::getGoodsName)
                .and(wr -> wr.isNull(EptGoods::getGoodsPhoto).or().isNull(EptGoods::getGoodsVideo));

        List<EptGoods> goodsList = baseMapper.selectList(tWrapper);

        if (goodsList == null || goodsList.isEmpty()) {
            log.warn("门店 {} 没有素材.", deptId);
            return new ArrayList<>();
        }
        // 图片
        Map<String, String> image = libraries.stream().filter(t -> "0".equals(t.getType())).collect(Collectors.toMap(EptResourceLibrary::getName, EptResourceLibrary::getUri, (v1, v2) -> v1));

        // 视频
        Map<String, String> video = libraries.stream().filter(t -> "1".equals(t.getType())).collect(Collectors.toMap(EptResourceLibrary::getName, EptResourceLibrary::getUri, (v1, v2) -> v1));

        Set<String> iKeys = image.keySet();
        Set<String> vKeys = video.keySet();

        List<SimilarResult<String>> results = new ArrayList<>();

        Pattern pattern = Pattern.compile("([\\u4e00-\\u9fa5-_&]|[a-zA-Z\\s-_&])+");

        for (EptGoods goods : goodsList) {
            String name = goods.getGoodsName();
            if (StringUtils.isBlank(name)) continue;

            SimilarResult<String> similarResult = new SimilarResult<>(name);
            String goodsPhoto = goods.getGoodsPhoto();

            // 全量匹配图片
            if ((goodsPhoto == null || goodsPhoto.isEmpty()) && iKeys.contains(name)) {
                String string = image.get(name);
                goods.setGoodsPhoto(string);
                similarResult.appendImage(string);
            }
            // 分词
            Set<String> strings = HanLP.segment(name).stream()
                    .filter(t -> t.nature.startsWith('n'))
                    .map(t -> t.word)
                    .collect(Collectors.toSet());


            if (goodsPhoto == null || goodsPhoto.isEmpty()) {
                String string = iKeys.stream()
                        // 包含文本
                        .filter(t -> strings.stream().anyMatch(t::contains))
                        .map(t -> {
                            // 完全匹配
                            if (t.equals(name)) return new Similar<>(t, 1.0);
                            // 提取有效文本
                            Matcher matcher = pattern.matcher(t);
                            if (matcher.find()) {
                                String group = matcher.group();
                                if (StrUtils.isNotBlank(group)) {
                                    return new Similar<>(t, Similarity.charBasedSimilarity(name, group));
                                }
                            }
                            return new Similar<>(t, Similarity.charBasedSimilarity(name, t));
                        })
                        .filter(t -> t.getValue() > 0.45f)
                        .min((o1, o2) -> (int) ((o2.getValue() - o1.getValue()) * 100.f))
                        .map(Similar::getKey).orElse(null);
                if (string != null) {
                    goods.setGoodsPhoto(image.get(string));
                    log.info("photo similarity: {} {} {}", name, string, image.get(string));
                    similarResult.appendImage(string);
                }
            }

            // 全量匹配视频
            String goodsVideo = goods.getGoodsVideo();
            if ((goodsVideo == null || goodsVideo.isEmpty()) && vKeys.contains(name)) {
                String string = video.get(name);
                goods.setGoodsVideo(string);
                similarResult.appendVideo(string);
            }

            if (goodsVideo == null || goodsVideo.isEmpty()) {
                String string = vKeys.stream()
                        .filter(t -> strings.stream().anyMatch(t::contains))
                        .map(t -> {
                            // 完全匹配
                            if (t.equals(name)) return new Similar<>(t, 1.0);
                            // 提取有效文本
                            Matcher matcher = pattern.matcher(t);
                            if (matcher.find()) {
                                String group = matcher.group();
                                if (StrUtils.isNotBlank(group)) {
                                    return new Similar<>(t, Similarity.charBasedSimilarity(name, group));
                                }
                            }
                            return new Similar<>(t, Similarity.charBasedSimilarity(name, t));
                        })
                        .filter(t -> t.getValue() > 0.45f)
                        .min((o1, o2) -> (int) ((o2.getValue() - o1.getValue()) * 100.f))
                        .map(Similar::getKey).orElse(null);
                if (string != null) {
                    goods.setGoodsVideo(video.get(string));
                    log.info("video similarity: {} {} {}", name, string, video.get(string));
                    similarResult.appendVideo(string);
                }

            }

            if (similarResult.isNotEmpty()) {
                LambdaUpdateWrapper<EptGoods> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.set(StringUtils.isNotBlank(goods.getGoodsPhoto()), EptGoods::getGoodsPhoto, goods.getGoodsPhoto())
                        .set(StringUtils.isNotBlank(goods.getGoodsVideo()), EptGoods::getGoodsVideo, goods.getGoodsVideo())
                        .eq(EptGoods::getGoodsId, goods.getGoodsId());

                if (baseMapper.update(updateWrapper) > 0) {
                    results.add(similarResult);
                }
            }
        }

        return results;
    }

    @Override
    public EptGoodsVo rawData(Long goodsId) {
        if (goodsId == null) return null;
        LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptGoods::getGoodsId, goodsId);
        EptGoods obj = getOne(wrapper);
        return obj == null ? null : getGoods(obj);
    }

    /**
     * 记录变价数据
     *
     * @param username 用户名
     * @param nickName 昵称
     * @param platform 来源标识
     * @param rawList  原始数据
     */
    @Override
    public void recordData(String username, String nickName, String platform, EptGoodsVo... rawList) {
        if (rawList == null || rawList.length == 0) return;
        // 商品ID
        List<Long> idList = Arrays.stream(rawList).map(EptGoodsVo::getGoodsId).collect(Collectors.toList());
        LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(idList.size() == 1, EptGoods::getGoodsId, idList.get(0)).in(idList.size() > 1, EptGoods::getGoodsId, idList);
        // 商品数据
        List<EptGoods> goodsList = baseMapper.selectList(wrapper);
        if (goodsList == null || goodsList.isEmpty()) return;

        SimplePropertyPreFilter filter = new SimplePropertyPreFilter();
        filter.getExcludes().add("deptId");
        filter.getExcludes().add("refreshTimes");
        filter.getExcludes().add("createBy");
        filter.getExcludes().add("createTime");
        filter.getExcludes().add("updateBy");
        filter.getExcludes().add("updateTime");

        Map<Long, String> tGoods = goodsList.stream().map(this::getGoods).filter(Objects::nonNull).collect(Collectors.toMap(EptGoodsVo::getGoodsId, t -> JSON.toJSONString(t, filter)));

        // 数据转换记录
        List<EptGoodsRecord> records = Arrays.stream(rawList).map(t -> {
            // 原始数据
            String rawData = JSON.toJSONString(t, filter);
            // 提交数据
            String postData = tGoods.get(t.getGoodsId());

            EptGoodsRecord record = new EptGoodsRecord();
            record.setGoodsName(t.getGoodsName());
            record.setPlatform(platform);
            record.setRawData(rawData);
            record.setPostData(postData == null ? "" : postData);
            record.setDeptId(t.getDeptId());
            record.setUsername(username);
            record.setCreateBy(nickName);
            record.setCreateTime(new Date());
            return record;
        }).distinct().collect(Collectors.toList());
        // 批量写入商品操作记录
        iEptGoodsRecordService.saveBatch(records);
    }

    @Override
    public int clearResource(Long... id) {
        if (id == null || id.length == 0) return 0;

        LambdaUpdateWrapper<EptGoods> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(id.length == 1, EptGoods::getGoodsId, id[0]).in(id.length > 1, EptGoods::getGoodsId, Arrays.asList(id))
                .set(EptGoods::getGoodsPhoto, null)
                .set(EptGoods::getGoodsVideo, null);
        return baseMapper.update(wrapper);
    }
}