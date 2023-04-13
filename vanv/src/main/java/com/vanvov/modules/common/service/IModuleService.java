package com.vanvov.modules.common.service;


import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.vanvov.modules.common.domain.EptRenderCache;
import com.vanvov.modules.common.domain.EptRenderResult;
import com.vanvov.modules.common.domain.EptTemplateBytes;
import com.vanvov.modules.common.domain.EptTemplateJson;
import com.vanvov.modules.priceTag.domain.EptPriceTag;

import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/12/2 10:55
 * @description: 模块业务处理
 */
public interface IModuleService {
    /**
     * 像素分离
     *
     * @param bytes  图源
     * @param width  宽度
     * @param height 高度
     * @param degree 翻转
     * @param color  颜色
     * @param id     价签ID
     */
    Map<Long, EptRenderResult> extractPixels(List<EptTemplateBytes> bytes, int width, int height, int degree, String color, Long... id);

    /**
     * 渲染模板各组件
     *
     * @param value 模板数据
     * @param func  回调
     */
    <T> T renderTemplate(EptTemplateJson value, Function<List<EptTemplateBytes>, T> func);

    /**
     * 模版效果预览
     *
     * @param value 模版json数据
     * @param func  回调
     */
    <T> T viewTemplate(EptTemplateJson value, Function<BufferedImage, T> func);

    /**
     * RGB全彩显示效果
     *
     * @param bytes  数据源
     * @param width  宽
     * @param height 高
     * @param func   回调
     */
    <T> T rgbEffect(List<EptTemplateBytes> bytes, int width, int height, Function<BufferedImage, T> func);

    /**
     * RGB全彩屏渲染
     *
     * @param renderCache 渲染缓存
     * @param tags        价签
     * @param mGoods      商品
     */
    void rgbTagUpgrade(EptRenderCache renderCache, List<EptPriceTag> tags, Map<Long, Map<String, Object>> mGoods);

    /**
     * 价签显示效果
     *
     * @param bytes  数据源
     * @param color  设备颜色
     * @param width  宽
     * @param height 高
     * @param func   回调
     */
    <T> T tagEffect(List<EptTemplateBytes> bytes, String color, int width, int height, Function<BufferedImage, T> func);

    /**
     * @param column 条件列名
     * @param val    参数值
     */
    List<EptPriceTag> relationTagList(SFunction<EptPriceTag, ?> column, Object val);

    /**
     * 根据价签查询商品
     *
     * @param tags 价签列表
     */
    Map<Long, Map<String, Object>> relationGoodsList(List<EptPriceTag> tags);

    /**
     * 下发队列
     *
     * @param tag   价签信息
     * @param num   基站编号
     * @param goods 商品信息
     * @param img   传输图像
     */
    void sendQueue(EptPriceTag tag, Map<String, Object> goods, String num, String img);

    /**
     * 下发前渲染
     *
     * @param renderCache 渲染缓存
     * @param tags        价签
     * @param mGoods      商品
     */
    void renderQueue(EptRenderCache renderCache, List<EptPriceTag> tags, Map<Long, Map<String, Object>> mGoods);

    /**
     * 价签下发前
     *
     * @param tags 价签
     */
    void batchGroupQueue(List<EptPriceTag> tags);

    /**
     * 读取模板数据
     *
     * @param templateId 模板ID
     */
    EptTemplateJson readCacheTemplate(Long templateId);
}