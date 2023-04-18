package com.vanvov.modules.priceTag.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.service.ExcelCommonService;
import com.vanvov.modules.common.service.IModuleService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.mapper.EptPriceTagMapper;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.priceTag.vo.EptPriceTagBindVo;
import com.vanvov.modules.priceTag.vo.EptPriceTagVo;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.service.IEptTemplateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 价签业务层处理
 * @date 2022-12-25
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class EptPriceTagServiceImpl extends ServiceImpl<EptPriceTagMapper, EptPriceTag> implements IEptPriceTagService {
    private final IEptTemplateService templateService;

    private final IEptGoodsService goodsService;

    private final IModuleService iModuleService;

    private final ExcelCommonService excelCommonService;

    /**
     * 价签 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue(scope = true)
    @Override
    public IPage<EptPriceTagVo> mListPage(EptPriceTagVo vo) {
        IPage<EptPriceTagVo> page = new Page<>();
        if (vo == null) {
            vo = new EptPriceTagVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptPriceTagVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @GenParamValue(scope = true)
    @Override
    public List<EptPriceTagVo> mList(EptPriceTagVo vo) {
        if (vo == null) new EptPriceTagVo();
        List<EptPriceTagVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    /**
     * @param vo 操作的价签
     */
    @Override
    public void bind(EptPriceTagVo vo) {
        EptPriceTag tag = getById(vo.getTagId());
        if (tag == null) {
            throw new CustomI18nException("notfound.data.with", vo.getTagId());
        }
        if (goodsService.lambdaQuery().eq(EptGoods::getGoodsId, vo.getGoodsId()).count() == 0) {
            throw new CustomI18nException("tag.notfound.goods", vo.getTagCode());
        }
        if (templateService.lambdaQuery().eq(EptTemplate::getTemplateId, vo.getTemplateId()).count() == 0) {
            throw new CustomI18nException("tag.notfound.template", vo.getTagCode());
        }
        if (!lambdaUpdate().set(EptPriceTag::getGoodsId, vo.getGoodsId()).set(EptPriceTag::getTemplateId, vo.getTemplateId()).set(EptPriceTag::getBindingTime, LocalDateTime.now()).eq(EptPriceTag::getTagId, vo.getTagId()).update()) {
            throw new CustomException("tag bind error!");
        }
        List<EptPriceTag> tags = lambdaQuery().eq(EptPriceTag::getTagId, vo.getTagId()).list();
        iModuleService.batchGroupQueue(tags);
    }

    /**
     * @param mByte 字节流
     */
    @Override
    public int bachBind(byte[] mByte) {
        List<EptPriceTagBindVo> list = excelCommonService.parseExcelData(mByte, EptPriceTagBindVo.class, "价签批量绑定").stream().filter(t -> StringUtils.isNotBlank(t.getTagCode())).distinct().collect(Collectors.toList());
        // 没有数据
        if (list.size() == 0) {
            log.warn("表格中没有任何数据.");
            return 0;
        }
        // 查询价签
        List<String> priceTags = list.stream().map(EptPriceTagBindVo::getTagCode).collect(Collectors.toList());
        List<EptPriceTag> eptPriceTags = lambdaQuery().in(priceTags.size() > 1, EptPriceTag::getTagCode, priceTags).eq(priceTags.size() == 1, EptPriceTag::getTagCode, priceTags.get(0)).list();
        // 没有任何价签
        if (eptPriceTags == null || eptPriceTags.size() == 0) {
            log.warn("表格中没有任何价签.");
            return 0;
        }
        // 查询商品
        List<String> goods = list.stream().map(EptPriceTagBindVo::getGoodLineCode).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        // 没有商品条码
        if (goods.size() == 0) {
            log.warn("表格中没有任何商品的条码.");
            return 0;
        }
        List<EptGoods> goodsList = goodsService.lambdaQuery().in(goods.size() > 1, EptGoods::getBarCode, goods).eq(goods.size() == 1, EptGoods::getBarCode, goods.get(0)).list();
        // 没有与条码匹配的商品
        if (goodsList == null || goodsList.size() == 0) {
            log.warn("没有与条码匹配的商品:{}", goods);
            return 0;
        }
        // 查询模板
        List<String> templates = list.stream().map(EptPriceTagBindVo::getTemplateName).filter(Objects::nonNull).collect(Collectors.toList());
        // 没有模板ID
        if (templates.size() == 0) {
            log.warn("表格中没有任何模版的名称.");
            return 0;
        }
        List<EptTemplate> eptTemplates = templateService.lambdaQuery().in(templates.size() > 1, EptTemplate::getTemplateName, templates).eq(templates.size() == 1, EptTemplate::getTemplateName, templates.get(0)).list();
        // 没有与模板名称相匹配的模板
        if (eptTemplates == null || eptTemplates.size() == 0) {
            log.warn("没有与名牌匹配的模版:{}", templates);
            return 0;
        }
        // 商品数据
        Map<String, EptGoods> mGoods = goodsList.stream().collect(Collectors.toMap(EptGoods::getBarCode, t -> t, (v1, v2) -> v1));
        // 模板数据
        Map<String, EptTemplate> mTemplate = eptTemplates.stream().collect(Collectors.toMap(EptTemplate::getTemplateName, t -> t, (v1, v2) -> v1));
        // 价签数据
        Map<String, EptPriceTag> mPriceTag = eptPriceTags.stream().collect(Collectors.toMap(EptPriceTag::getTagCode, t -> t, (v1, v2) -> v1));
        // 匹配绑定
        List<EptPriceTag> tags = list.stream().filter(t -> mGoods.containsKey(t.getGoodLineCode()) && mTemplate.containsKey(t.getTemplateName()) && mPriceTag.containsKey(t.getTagCode())).map(t -> {
            // 价签
            EptPriceTag tag = mPriceTag.get(t.getTagCode());
            // 商品
            EptGoods eptGoods = mGoods.get(t.getGoodLineCode());
            // 模板
            EptTemplate template = mTemplate.get(t.getTemplateName());
            // 绑定商品
            tag.setGoodsId(eptGoods.getGoodsId());
            // 绑定模板
            tag.setTemplateId(template.getTemplateId());
            // 绑定尺寸
            tag.setTagResolution(template.getTemplateResolution());
            // 绑定时间
            tag.setBindingTime(new Date());
            return tag;
        }).collect(Collectors.toList());

        boolean result = updateBatchById(tags);
        // 批量绑定
        if (result) {
            iModuleService.batchGroupQueue(tags);
        }
        return result ? tags.size() : 0;
    }

    /**
     * 电量提醒
     *
     * @param t 参数集
     */
    @GenParamValue(scope = true)
    @Override
    public List<Map<String, Object>> powerState(EptPriceTag t) {
        List<EptPriceTag> list = lambdaQuery().select(EptPriceTag::getTagCode, EptPriceTag::getStatus, EptPriceTag::getPower, EptPriceTag::getLastOnlineTime).eq(EptPriceTag::getDeptId, t.getDeptId()).lt(EptPriceTag::getPower, 30).list();
        if (list.size() > 0) {
            return list.stream().map(tag -> {
                Map<String, Object> m = new HashMap<>();
                m.put("tagCode", tag.getTagCode());
                m.put("power", tag.getPower());
                m.put("status", tag.getStatus());
                m.put("lastOnlineTime", tag.getLastOnlineTime());
                return m;
            }).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}