package com.vanvov.modules.goods.goods.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.enums.TriggerType;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.annotation.GoodsPriceXls;
import com.vanvov.modules.common.annotation.GoodsXls;
import com.vanvov.modules.common.domain.ModuleConfigure;
import com.vanvov.modules.common.service.IModuleService;
import com.vanvov.modules.common.utils.RefUtils;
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
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.mapper.EptPriceTagMapper;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.system.domain.SysUser;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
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

    private final IEptGoodsCategoryService iEptGoodsCategoryService;

    private final IModuleService iModuleService;

    private IPage<EptGoodsVo> convertPage(EptGoodsVo vo, IPage<EptGoodsVo> iPage) {
        if (iPage == null || iPage.getRecords() == null || iPage.getRecords().isEmpty()) return new Page<>();
        // 预处理
        iPage.setRecords(iPage.getRecords().stream().peek(t -> {
            Integer stock = t.getStock();
            t.setStock(stock == -1 ? null : stock);
        }).collect(Collectors.toList()));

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

        return goods;
    }

    /**
     * @param bytes 表格数据
     */
    @Override
    public String priceUpdate(SysUser sysUser, byte[] bytes) {
        final Locale locale = SpringUtils.getBean(TokenService.class).getBrowseLocale();
        List<EptGoodsVo> list = RefUtils.refExcel2Object(EptGoodsVo.class, GoodsPriceXls.class, bytes, locale);
        if (list.isEmpty()) throw new CustomI18nException("poi.read.invalid");

        // 查询本店的所有商品
        final Map<String, Long> mGoods = lambdaQuery().select(EptGoods::getGoodsId, EptGoods::getBarCode, EptGoods::getGoodsName).eq(EptGoods::getDeptId, sysUser.getDeptId()).isNotNull(EptGoods::getBarCode).list().stream().collect(Collectors.toMap(EptGoods::getBarCode, EptGoods::getGoodsId));

        // 无效条码
        List<String> barcodeList = new ArrayList<>();
        List<EptGoods> goodsList = list.stream().filter(t -> StringUtils.isNotBlank(t.getBarCode())).filter(t -> !(t.getRetailPrice() == null && t.getMemberPrice() == null && t.getSalePrice() == null)).map(t -> {
            if (mGoods.containsKey(t.getBarCode())) {
                t.setGoodsId(mGoods.get(t.getBarCode()));
                return CglibBeanCopierUtils.copyProperties(t, EptGoods.class);
            }
            barcodeList.add(t.getBarCode());
            return null;
        }).filter(Objects::nonNull).collect(Collectors.toList());

        String message = "[NONE]";
        if (!barcodeList.isEmpty()) {
            message = MessageUtils.message(locale, "goods.batch.not.match.barcode", String.join("、", barcodeList));
        }
        if (updateBatchById(goodsList)) {
            int integer = list.size();
            int count = goodsList.size();
            // 下发
            iModuleService.renderBachBySearch(new ModuleConfigure(TriggerType.GOODS_UPDATE), EptPriceTag::getGoodsId, goodsList.stream().map(EptGoods::getGoodsId).toArray(Object[]::new));
            return MessageUtils.message(locale, "goods.batch.success", count, (integer - count), integer, message.replace("[NONE]", ""), locale);
        }

        throw new CustomI18nException("goods.batch.error", message);
    }

    /**
     * @param bytes 表格数据
     */
    @Override
    public String goodsUpdate(SysUser sysUser, byte[] bytes) {
        final Locale locale = SpringUtils.getBean(TokenService.class).getBrowseLocale();
        // 扩展属性
        final Map<String, Long> mFields = iEptGoodsFieldService.fieldsList(sysUser.getDeptId(), "Y").stream().collect(Collectors.toMap(t -> t.getFieldName().strip(), EptGoodsField::getFieldId, (v1, v2) -> v1));
        List<EptGoodsVo> list = RefUtils.refExcel2Object(EptGoodsVo.class, GoodsXls.class, bytes, locale, (t, m) -> {
            List<EptGoodsExpandVo> expands = new ArrayList<>();
            for (Map.Entry<String, String> entry : m.entrySet()) {
                String key = entry.getKey().strip();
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
        Set<String> strings = iEptGoodsCategoryService.lambdaQuery().select(EptGoodsCategory::getCategoryName).eq(EptGoodsCategory::getDeptId, sysUser.getDeptId()).list().stream().map(EptGoodsCategory::getCategoryName).collect(Collectors.toSet());
        // 查询本店的所有商品
        Map<String, Long> mGoods = lambdaQuery().select(EptGoods::getGoodsId, EptGoods::getBarCode, EptGoods::getGoodsName).eq(EptGoods::getDeptId, sysUser.getDeptId()).isNotNull(EptGoods::getBarCode).list().stream().collect(Collectors.toMap(EptGoods::getBarCode, EptGoods::getGoodsId));
        int count = 0;
        List<Long> products = new ArrayList<>();
        List<String> failList = new ArrayList<>();
        List<String> failExpands = new ArrayList<>();

        for (EptGoodsVo t : list) {
            // 无效商品
            if (StringUtils.isBlank(t.getGoodsName()) && StringUtils.isBlank(t.getBarCode()) && StringUtils.isBlank(t.getBarCode())) {
                continue;
            }
            EptGoods goods = CglibBeanCopierUtils.copyProperties(t, EptGoods.class);
            if (mGoods.containsKey(t.getBarCode())) {
                goods.setGoodsId(mGoods.get(t.getBarCode()));
                goods.setUpdateBy(sysUser.getUserName());
            } else {
                goods.setDeptId(sysUser.getDeptId());
                goods.setCreateBy(sysUser.getUserName());
            }
            if (!saveOrUpdate(goods)) {
                failList.add(goods.getGoodsName());
                continue;
            }
            // 增添分类
            String categoryName = goods.getCategory();
            if (StringUtils.isNotBlank(categoryName) && !strings.contains(categoryName)) {
                EptGoodsCategory category = new EptGoodsCategory();
                category.setCategoryName(categoryName);
                category.setStatus("0");
                category.setDeptId(sysUser.getDeptId());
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
            message = MessageUtils.message("goods.batch.fail", String.join("、"));
        }
        if (!failExpands.isEmpty()) {
            String tm = MessageUtils.message("goods.batch.expand.fail", String.join("、", failExpands));
            message = message.equals("[NONE]") ? tm : (message + tm);
        }
        // 下发
        if (count > 0) {
            iModuleService.renderBachBySearch(new ModuleConfigure(TriggerType.GOODS_UPDATE), EptPriceTag::getGoodsId, products.toArray(Object[]::new));
            return MessageUtils.message(locale, "goods.batch.success", count, (integer - count), integer, message.replace("[NONE]", ""));
        }
        throw new CustomI18nException("goods.batch.error", message);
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

    @Override
    public void permission(LoginUser loginUser, Long id) {
        if (!loginUser.hasAnyRole("admin", "common", "manager")) {
            LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(EptGoods::getGoodsName, EptGoods::getDeptId).eq(EptGoods::getGoodsId, id);
            EptGoods goods = getOne(wrapper);
            if (goods != null) {
                SysUser sysUser = loginUser.getUser();
                if (goods.getDeptId() == null || !(goods.getDeptId().equals(sysUser.getDeptId()))) {
                    throw new CustomI18nException("goods.no.permission", goods.getGoodsName());
                }
            }
        }
    }

    @Override
    public void permissions(LoginUser loginUser, Long[] id) {
        if (!loginUser.hasAnyRole("admin", "common", "manager")) {
            Long deptId = loginUser.getUser().getDeptId();
            LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<>();
            // 共享商品
            wrapper.select(EptGoods::getGoodsName, EptGoods::getDeptId)
                    .eq(id.length == 1, EptGoods::getGoodsId, id[0])
                    .in(id.length > 1, EptGoods::getGoodsId, Arrays.asList(id));

            List<EptGoods> goodsList = list(wrapper);
            Set<String> strings = goodsList.stream().filter(t -> t.getDeptId() == null || !(t.getDeptId().equals(deptId))).map(EptGoods::getGoodsName).collect(Collectors.toSet());

            if (!strings.isEmpty()) {
                throw new CustomI18nException("goods.no.permission", strings);
            }
        }
    }

    /**
     * 共享/取消共享
     *
     * @param uWrapper 商品属性更新
     * @param wrapper  标签更新
     */
    @SneakyThrows
    private int genre(LambdaUpdateWrapper<EptGoods> uWrapper, LambdaQueryWrapper<EptGoods> wrapper) {
        uWrapper.set(EptGoods::getGenre, wrapper == null ? "1" : "0");
        if (wrapper != null) {
            wrapper.select(EptGoods::getGoodsId, EptGoods::getDeptId);

            LambdaUpdateWrapper<EptPriceTag> priceTagWrapper = new LambdaUpdateWrapper<>();
            priceTagWrapper.set(EptPriceTag::getGoodsId, null);
            Map<Long, Set<Long>> tMap = new HashMap<>();

            for (EptGoods goods : list(wrapper)) {
                Long deptId = goods.getDeptId();
                Set<Long> set;
                if (tMap.containsKey(deptId)) {
                    set = tMap.get(deptId);
                } else {
                    set = new HashSet<>();
                }
                set.add(goods.getGoodsId());
                tMap.put(deptId, set);
            }
            for (Map.Entry<Long, Set<Long>> entry : tMap.entrySet()) {
                Long key = entry.getKey();
                Set<Long> value = entry.getValue();
                if (value == null || value.isEmpty()) continue;
                priceTagWrapper.or(t -> t.eq(EptPriceTag::getDeptId, key).in(EptPriceTag::getGoodsId, value));
            }

            IEptPriceTagService priceTagService = SpringUtils.getBean(IEptPriceTagService.class);
            priceTagService.update(priceTagWrapper);
        }
        return baseMapper.update(null, uWrapper);
    }

    @SneakyThrows
    @Override
    public int selectGenre(Long[] id, String genre) {
        if (id == null || id.length == 0) return 0;

        LambdaUpdateWrapper<EptGoods> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(id.length == 1, EptGoods::getGoodsId, id[0]).in(id.length > 1, EptGoods::getGoodsId, Arrays.asList(id));
        if ("1".equals(genre)) {
            return genre(updateWrapper, null);
        }

        LambdaQueryWrapper<EptGoods> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(id.length == 1, EptGoods::getGoodsId, id[0]).in(id.length > 1, EptGoods::getGoodsId, Arrays.asList(id));
        return genre(updateWrapper, queryWrapper);
    }

    @SneakyThrows
    @Override
    public int ounTouchGenre(LoginUser loginUser, String genre) {
        // 所在门店ID
        Long deptId = loginUser.getUser().getDeptId();
        LambdaUpdateWrapper<EptGoods> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(EptGoods::getDeptId, deptId);
        if ("1".equals(genre)) {
            return genre(updateWrapper, null);
        }

        LambdaQueryWrapper<EptGoods> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EptGoods::getDeptId, deptId);
        return genre(updateWrapper, queryWrapper);
    }
}