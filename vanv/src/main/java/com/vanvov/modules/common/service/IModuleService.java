package com.vanvov.modules.common.service;


import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.template.json.EptRenderCache;
import com.vanvov.modules.template.json.EptTemplateBytes;
import com.vanvov.modules.template.json.EptTemplateJson;

import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/12/2 10:55
 * @description: 下发业务处理
 */
public interface IModuleService {
    /**
     * 像素分离
     *
     * @param id     价签ID
     * @param bytes  图源
     * @param width  宽度
     * @param height 高度
     * @param degree 翻转
     * @param color  颜色
     */
    String[] extractPixels(Long id, List<EptTemplateBytes> bytes, int width, int height, int degree, String color);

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
     * 价签刷新下发
     *
     * @param goods 商品信息
     * @param tag   价签信息
     * @param num   基站编号
     * @param img   传输图像
     */
    void sendQueue(EptGoods goods, EptPriceTag tag, String num, String img);


    /**
     * @param renderCache 渲染缓存
     * @param tags        下发价签
     * @param mGoods      相关桑皮
     */
    void templateQueue(EptRenderCache renderCache, List<EptPriceTag> tags, Map<Long, EptGoods> mGoods);

    /**
     * @param renderCache 渲染缓存
     * @param id          模版id
     */
    void templateQueue(EptRenderCache renderCache, Long id);

    /**
     * 商品更新下发
     *
     * @param goods 相关商品
     */
    void goodsQueue(EptGoods goods);

    /**
     * 绑定下发
     *
     * @param tags 价签
     */
    void bindQueue(List<EptPriceTag> tags);

    /**
     * 读取模板数据
     *
     * @param templateId 模板ID
     */
    EptTemplateJson readCacheTemplate(Long templateId);
}