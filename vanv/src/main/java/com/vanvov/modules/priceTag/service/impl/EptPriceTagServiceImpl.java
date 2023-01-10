package com.vanvov.modules.priceTag.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.zxing.WriterException;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.file.ImageDrawUtils;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.mapper.EptPriceTagMapper;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.priceTag.vo.EptPriceTagBindVo;
import com.vanvov.modules.priceTag.vo.EptPriceTagVo;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.json.EptCanvas;
import com.vanvov.modules.template.json.EptTemplateBytes;
import com.vanvov.modules.template.json.EptTemplateJson;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.modules.v2.common.annotation.GenParamValue;
import com.vanvov.modules.v2.common.mqtt.service.SendService;
import com.vanvov.modules.v2.common.service.ExcelCommonService;
import com.vanvov.modules.v2.common.utils.GoodsUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.util.*;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 价签业务层处理
 * @date 2022-12-25
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class EptPriceTagServiceImpl extends ServiceImpl<EptPriceTagMapper, EptPriceTag> implements IEptPriceTagService {

    private final IEptTemplateService templateService;

    private final IEptGoodsService goodsService;

    private final IEptStationService stationService;

    private final SendService sendService;

    private final GoodsUtils goodsUtils;

    private final ExcelCommonService excelCommonService;

    private final ScheduledExecutorService executorService;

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
    public void bindPush(EptPriceTagVo vo) {
        EptPriceTag tag = getById(vo.getTagId());
        if (tag == null) {
            throw new CustomException("无法查询到此价签相关的信息");
        }
        EptGoods eptGoods = goodsService.getById(vo.getGoodsId());
        if (eptGoods == null) {
            throw new CustomException("未查询到与价签[" + tag.getTagCode() + "]绑定的商品信息");
        }
        EptTemplateJson json = sendService.readCacheTemplate(vo.getTemplateId());
        if (json == null) {
            throw new CustomException("未查询到与价签[" + tag.getTagCode() + "]绑定的模板西悉尼");
        }
        Map<String, Object> obj = goodsUtils.goodsExpands(eptGoods);
        // 绘制静态部分
        EptCanvas canvas = json.getStage();
        // 画布
        BufferedImage image = ImageDrawUtils.drawCanvas(canvas.getWidth(), canvas.getHeight());
        // 静态组件
        List<EptTemplateBytes> templateBytes = ImageDrawUtils.drawPubShape(json.getTemplateList(), canvas.getDeviceColor());
        // 绘制动态部分
        try {
            templateBytes.addAll(ImageDrawUtils.drawPrivateShape(json.getTemplateList(), canvas.getDeviceColor(), obj));
        } catch (WriterException e) {
            throw new CustomI18nException("template.render.error", e);
        }
        // 渲染模板
        ImageDrawUtils.drawBytesToCanvas(image, templateBytes);
        // 图片
        String src = sendService.tagFile(tag.getTagId(), image);
        tag.setImgSrc(src);
        tag.setTemplateId(vo.getTemplateId());
        tag.setGoodsId(vo.getGoodsId());
        // 绑定时间
        tag.setBindingTime(new Date());
        if (!this.updateById(tag)) {
            throw new CustomException("价签[" + tag.getTagCode() + "]信息更新错误");
        }
        // 查询基站
        EptStation station = stationService.getById(tag.getStationId());
        if (station == null || StringUtils.isBlank(station.getStationNum())) {
            throw new CustomException("价签未绑定基站");
        }
        // 翻转角度
        int degree = sendService.degree(tag.getTagResolution());

        String str = sendService.tagBitFile(tag.getTagId(), image, degree, canvas.getDeviceColor());

        sendService.sendTagImage(eptGoods, tag, station.getStationNum(), str);
    }

    /**
     * @param mByte 字节流
     */
    @Override
    public void bachBindPush(byte[] mByte) {

        final IEptPriceTagService service = this;

        (new Function<byte[], Boolean>() {
            @Override
            public Boolean apply(byte[] bytes) {
                List<EptPriceTagBindVo> list = excelCommonService.parseExcelData(bytes, EptPriceTagBindVo.class, "价签批量绑定").stream().filter(t -> StringUtils.isNotBlank(t.getTagCode())).distinct().collect(Collectors.toList());
                // 没有数据
                if (list.size() == 0) return true;
                // 查询价签
                List<String> priceTags = list.stream().map(EptPriceTagBindVo::getTagCode).collect(Collectors.toList());
                List<EptPriceTag> eptPriceTags = service.lambdaQuery().in(priceTags.size() > 1, EptPriceTag::getTagCode, priceTags).eq(priceTags.size() == 1, EptPriceTag::getTagCode, priceTags.get(0)).list();
                // 没有任何价签
                if (eptPriceTags == null || eptPriceTags.size() == 0) return true;

                // 查询商品
                List<String> goods = list.stream().map(EptPriceTagBindVo::getGoodLineCode).filter(Objects::nonNull).distinct().collect(Collectors.toList());
                // 没有商品条码
                if (goods.size() == 0) return true;
                List<EptGoods> goodsList = goodsService.lambdaQuery().in(goods.size() > 1, EptGoods::getBarCode, goods).eq(goods.size() == 1, EptGoods::getBarCode, goods.get(0)).list();
                // 没有与条码匹配的商品
                if (goodsList == null || goodsList.size() == 0) return true;

                // 查询模板
                List<String> templates = list.stream().map(EptPriceTagBindVo::getTemplateName).filter(Objects::nonNull).collect(Collectors.toList());
                // 没有模板ID
                if (templates.size() == 0) return true;
                List<EptTemplate> eptTemplates = templateService.lambdaQuery().in(templates.size() > 1, EptTemplate::getTemplateName, templates).eq(templates.size() == 1, EptTemplate::getTemplateName, templates.get(0)).list();
                // 没有与模板名称相匹配的模板
                if (eptTemplates == null || eptTemplates.size() == 0) return true;

                // 商品数据
                Map<String, EptGoods> mGoods = goodsList.stream().collect(Collectors.toMap(EptGoods::getBarCode, t -> t, (v1, v2) -> v1));
                // 模板数据
                Map<String, EptTemplate> mTemplate = eptTemplates.stream().collect(Collectors.toMap(EptTemplate::getTemplateName, t -> t, (v1, v2) -> v1));
                // 价签数据
                Map<String, EptPriceTag> mPriceTag = eptPriceTags.stream().collect(Collectors.toMap(EptPriceTag::getTagCode, t -> t, (v1, v2) -> v1));

                // 匹配绑定
                list.stream().filter(t -> mGoods.containsKey(t.getGoodLineCode()) && mTemplate.containsKey(t.getTemplateName()) && mPriceTag.containsKey(t.getTagCode())).forEach(t -> {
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
                    if (!service.updateById(tag)) {
                        log.error("价签[" + t.getTagCode() + "]绑定失败 商品[" + t.getGoodLineCode() + "] 模板[" + t.getTemplateName() + "]");
                        return;
                    }
                    executorService.schedule(() -> {
                        EptTemplateJson json = sendService.readCacheTemplate(template.getTemplateId());
                        if (json == null) {
                            log.warn("价签[" + t.getTagCode() + "]没有查询到模板数据");
                            return;
                        }
                        Map<String, Object> obj = goodsUtils.goodsExpands(eptGoods);
                        // 绘制静态部分
                        EptCanvas canvas = json.getStage();
                        // 画布
                        BufferedImage image = ImageDrawUtils.drawCanvas(canvas.getWidth(), canvas.getHeight());
                        // 静态组件
                        List<EptTemplateBytes> templateBytes = ImageDrawUtils.drawPubShape(json.getTemplateList(), canvas.getDeviceColor());
                        // 绘制动态部分
                        try {
                            templateBytes.addAll(ImageDrawUtils.drawPrivateShape(json.getTemplateList(), canvas.getDeviceColor(), obj));
                        } catch (WriterException e) {
                            log.error("模板渲染出错，请联系管理员", e);
                            return;
                        }
                        // 渲染模板
                        ImageDrawUtils.drawBytesToCanvas(image, templateBytes);
                        // 图片
                        String src = sendService.tagFile(tag.getTagId(), image);
                        tag.setImgSrc(src);
                        if (!service.updateById(tag)) {
                            log.error("价签[" + tag.getTagCode() + "]信息更新错误");
                            return;
                        }
                        // 查询基站
                        EptStation station = stationService.getById(tag.getStationId());
                        if (station == null || StringUtils.isBlank(station.getStationNum())) {
                            throw new CustomException("价签未绑定基站");
                        }
                        // 翻转角度
                        int degree = sendService.degree(tag.getTagResolution());

                        String str = sendService.tagBitFile(tag.getTagId(), image, degree, canvas.getDeviceColor());

                        sendService.sendTagImage(eptGoods, tag, station.getStationNum(), str);

                    }, 100, TimeUnit.MILLISECONDS);

                });

                return true;
            }
        }).apply(mByte);
    }
}