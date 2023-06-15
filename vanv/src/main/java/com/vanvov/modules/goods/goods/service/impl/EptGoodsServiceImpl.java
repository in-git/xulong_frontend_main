package com.vanvov.modules.goods.goods.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.core.domain.entity.SysUser;
import com.vanvov.common.enums.TriggerType;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.service.IModuleService;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.expand.vo.EptGoodsExpandVo;
import com.vanvov.modules.goods.field.domain.EptGoodsField;
import com.vanvov.modules.goods.field.service.IEptGoodsFieldService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.mapper.EptGoodsMapper;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.goods.goods.vo.EptGoodsImportTemplateVo;
import com.vanvov.modules.goods.goods.vo.EptGoodsPriceUpdate;
import com.vanvov.modules.goods.goods.vo.EptGoodsVo;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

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

    private final TokenService tokenService;

    private final IModuleService iModuleService;

    /**
     * 商品 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue(scope = true)
    @Override
    public IPage<EptGoodsVo> mListPage(EptGoodsVo vo) {
        IPage<EptGoodsVo> page = new Page<>();
        if (vo == null) {
            vo = new EptGoodsVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptGoodsVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @GenParamValue(scope = true)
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
        goods.setExpands(list.stream().map(t -> {
            EptGoodsExpandVo vo = new EptGoodsExpandVo();
            CglibBeanCopierUtils.copyProperties(t, vo);
            if (mExpand.containsKey(t.getFieldId())) {
                CglibBeanCopierUtils.copyProperties(mExpand.get(t.getFieldId()), vo);
            }
            return vo;
        }).collect(Collectors.toList()));

        return goods;
    }

    @Override
    public String batchChangePrice(List<EptGoodsPriceUpdate> goodsList, boolean isUpdateSupport, String opera) {
        if (goodsList == null || goodsList.size() == 0) {
            throw new CustomI18nException("poi.read.invalid");
        }
        List<EptGoodsPriceUpdate> vos = goodsList.stream().filter(t -> {
            // 空值
            if (t == null) return false;
            // 条码空值
            return !StringUtils.isBlank(t.getBarCode());
        }).collect(Collectors.toList());

        if (vos.size() == 0) {
            throw new CustomI18nException("goods.batch.price.barcode.notnull");
        }
        StringBuilder failure = new StringBuilder();

        List<Long> tags = new ArrayList<>();
        int count = 0;
        for (EptGoodsPriceUpdate t : vos) {
            if (t.getRetailPrice() == null) {
                failure.append("<br/>").append(MessageUtils.message("goods.batch.price.notfound", t.getBarCode())).append("、");
                continue;
            }
            // 验证是否存在这个商品
            LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(EptGoods::getBarCode, t.getBarCode());
            EptGoods eptGoods = getOne(wrapper);
            if (eptGoods == null) {
                failure.append("<br/>").append(MessageUtils.message("goods.batch.price.notfound.goods", t.getBarCode())).append("、");
                continue;
            }
            eptGoods.setRetailPrice(t.getRetailPrice());
            eptGoods.setMemberPrice(t.getMemberPrice());
            eptGoods.setSalePrice(t.getSalePrice());
            if (!updateById(eptGoods)) {
                failure.append("<br/>").append(MessageUtils.message("goods.batch.price.detail", eptGoods.getGoodsName())).append("、");
            } else {
                tags.addAll(iModuleService.relationTagList(EptPriceTag::getGoodsId, eptGoods.getGoodsId()).stream().map(EptPriceTag::getTagId).filter(Objects::nonNull).collect(Collectors.toList()));
            }
            count++;
        }
        iModuleService.renderBachBind(null, TriggerType.GOODS_UPDATE, tags.toArray(Long[]::new));

        String message = failure.toString();
        message = message.length() > 0 ? message.substring(0, message.length() - 1) : "";
        if (count == 0) {
            throw new CustomI18nException("goods.batch.price.err", message);
        }
        return MessageUtils.message("goods.batch.price.success", count, (vos.size() - count), vos.size(), message);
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
                expand.setValue(String.valueOf(entry.getValue()));
                expandList.add(expand);
            }
        }
        return expandList;
    }

    @Override
    public String importGoods(List<EptGoodsImportTemplateVo> goodsList, boolean isUpdateSupport, String username) {
        if (goodsList == null || goodsList.size() == 0) {
            throw new CustomI18nException("poi.read.invalid");
        }
        // 查询出已存在的商品
        Map<String, EptGoods> mGoods = list().stream().collect(Collectors.toMap(EptGoods::getBarCode, t -> t, (v1, v2) -> v1));
        // 错误消息
        StringBuilder failure = new StringBuilder();
        // 过滤无效商品
        List<EptGoodsImportTemplateVo> list = goodsList.stream().filter(t -> {
            // 空值或没有商品名
            if ((t == null || StringUtils.isBlank(t.getGoodsName()))) {
                return false;
            }
            // 没有条码
            if (StringUtils.isBlank(t.getBarCode())) {
                failure.append("<br/>").append(MessageUtils.message("goods.batch.notfound.barcode", t.getGoodsName())).append("、");
                return false;
            }
            // 没有价格
            if (t.getRetailPrice() == null) {
                failure.append("<br/>").append(MessageUtils.message("goods.batch.notfound.retail.price", t.getGoodsName())).append("、");
                return false;
            }
            if (t.getMemberPrice() == null) {
                t.setMemberPrice(t.getRetailPrice());
            }
            if (t.getSalePrice() == null) {
                t.setSalePrice(t.getRetailPrice());
            }
            //有条码但不允许更新操作
            if (!isUpdateSupport && mGoods.containsKey(t.getBarCode())) {
                failure.append("<br/>").append(MessageUtils.message("form.input.exists", t.getGoodsName())).append("、");
                return false;
            }
            return true;
        }).collect(Collectors.toList());

        if (list.size() == 0) {
            String message = failure.toString();
            throw new CustomI18nException("goods.batch.err", goodsList.size(), message.substring(0, message.length() - 1));
        }
        // 门店
        SysUser sysUser = tokenService.getLoginUser(ServletUtils.getRequest()).getUser();
        // 有效的扩展字段
        Map<String, Long> mFields = iEptGoodsFieldService.list(new LambdaQueryWrapper<EptGoodsField>().eq(EptGoodsField::getStatus, "0")).stream().collect(Collectors.toMap(EptGoodsField::getFieldName, EptGoodsField::getFieldId, (v1, v2) -> v1));
        // 执行成功数量
        int count = 0, update = 0;
        // 写入操作
        for (EptGoodsImportTemplateVo vo : list) {

            EptGoods goods = CglibBeanCopierUtils.copyProperties(vo, EptGoods.class);

            EptGoods eptGoods = mGoods.get(vo.getBarCode());
            // 做新增操作
            if (eptGoods == null) {
                goods.setDeptId(sysUser.getDeptId());
                // 新增
                goods.setCreateBy(username);
                if (!save(goods)) {
                    failure.append(MessageUtils.message("input.insert.err", vo.getGoodsName())).append("、");
                    continue;
                }
                count++;
                // 新增扩展字段
                if (vo.getExpands() != null) {
                    List<EptGoodsExpand> expandList = map2GoodsExpand(goods.getGoodsId(), vo.getExpands(), mFields);
                    if (!iEptGoodsExpandService.saveBatch(expandList)) {
                        failure.append(MessageUtils.message("goods.batch.expand.fail", goods.getGoodsName())).append("、");
                    }
                }
                continue;
            }
            // 执行更新
            goods.setGoodsId(eptGoods.getGoodsId());
            goods.setUpdateBy(username);
            if (!updateById(goods)) {
                failure.append(MessageUtils.message("input.update.err", vo.getGoodsName())).append("、");
            }
            update++;
            // 更新扩展字段
            if (vo.getExpands() != null) {
                // 删除原有的扩展字段
                iEptGoodsExpandService.remove(new LambdaQueryWrapper<EptGoodsExpand>().eq(EptGoodsExpand::getGoodsId, goods.getGoodsId()));
                List<EptGoodsExpand> expandList = map2GoodsExpand(goods.getGoodsId(), vo.getExpands(), mFields);
                if (!iEptGoodsExpandService.saveBatch(expandList)) {
                    failure.append(MessageUtils.message("goods.batch.expand.fail", eptGoods.getGoodsName()));
                }
            }
        }
        String message = failure.toString();
        message = message.length() > 0 ? message.substring(0, message.length() - 1) : "";

        if ((list.size() - count - update) > 0) {
            throw new CustomI18nException("goods.batch.err", message);
        }
        return MessageUtils.message("goods.batch.success", count, update, count + update, message);
    }

    @GenParamValue(scope = true)
    @Override
    public Map<String, Object> saasGoodsList(EptGoodsVo vo, List<EptGoodsVo> list) {
        Map<String, Object> res = new HashMap<>();
        res.put("msg", "[]");
        res.put("suc", "[]");
        if (list == null || list.size() == 0) return res;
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
            try {
                if (!save(eptGoods)) {
                    strings.add(t.getGoodsName() + ": insert error");
                    continue;
                }
                voList.add(CglibBeanCopierUtils.copyProperties(eptGoods, EptGoodsVo.class));

                if (StringUtils.isNotBlank(t.getExtendParams())) {
                    // 查询扩展字段
                    Map<String, Long> mFields = iEptGoodsFieldService.lambdaQuery().eq(EptGoodsField::getDeptId, eptGoods.getDeptId()).list().stream().collect(Collectors.toMap(EptGoodsField::getFieldCode, EptGoodsField::getFieldId, (v1, v2) -> v1));
                    if (mFields.size() == 0) continue;

                    Long goodsId = eptGoods.getGoodsId();
                    // 删除原有的扩展字段
                    iEptGoodsExpandService.remove(new LambdaQueryWrapper<EptGoodsExpand>().eq(EptGoodsExpand::getGoodsId, goodsId));
                    try {
                        Map<String, String> mHash = JSON.parseObject(t.getExtendParams(), new TypeReference<Map<String, String>>() {
                        });
                        List<EptGoodsExpand> mExpands = mHash.entrySet().stream().map(tt -> {
                            EptGoodsExpand expand = new EptGoodsExpand();
                            expand.setGoodsId(goodsId);
                            expand.setFieldId(mFields.get(tt.getKey()));
                            expand.setValue(tt.getValue());
                            return expand;
                        }).collect(Collectors.toList());
                        iEptGoodsExpandService.saveBatch(mExpands);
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

    @GenParamValue(scope = true)
    @Override
    public Map<String, Object> saasGoodsPriceList(EptGoodsVo vo, List<EptGoodsVo> list) {
        Map<String, Object> res = new HashMap<>();
        res.put("msg", "[]");
        res.put("suc", "[]");
        if (list == null || list.size() == 0) return res;
        List<String> strings = new ArrayList<>();
        List<EptGoodsVo> voList = new ArrayList<>();
        List<Long> tags = new ArrayList<>();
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
                tags.addAll(iModuleService.relationTagList(EptPriceTag::getGoodsId, t.getGoodsId()).stream().map(EptPriceTag::getTagId).filter(Objects::nonNull).collect(Collectors.toList()));
            }
        }
        iModuleService.renderBachBind(null, TriggerType.GOODS_UPDATE, tags.toArray(Long[]::new));
        res.put("msg", strings);
        res.put("suc", voList);
        return res;
    }
}