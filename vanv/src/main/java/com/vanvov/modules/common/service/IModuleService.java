package com.vanvov.modules.common.service;


import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.vanvov.common.enums.TriggerType;
import com.vanvov.common.utils.paint.RGBPixels;
import com.vanvov.common.utils.paint.ShakeRGB;
import com.vanvov.modules.common.domain.*;
import com.vanvov.modules.priceTag.domain.EptPriceTag;

import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/12/2 10:55
 * @description: 模块业务处理
 */
public interface IModuleService {
    /**
     * 读取模版数据
     *
     * @param id   模版ID
     * @param func 回调
     */
    <T> T readCacheTemplate(Long id, Function<String, T> func);

    /**
     * 读取模板数据
     *
     * @param id 模板ID
     */
    EptTemplateJson readCacheTemplate(Long id);

    /**
     * 将模板缓存到Redis
     *
     * @param id 模版ID
     */
    void writeCacheTemplate(Long id, String data);

    /**
     * 删除模版
     *
     * @param serializables 模版ID
     */
    int deleteCacheTemplate(Long[] serializables);

    /**
     * @param t           价签信息
     * @param goods       绑定的商品
     * @param triggerType 类型 0绑定下发 1模版更新 2商品更新 3计划任务 4解绑下发
     * @param batchName   下发批次
     * @param photo       下发图片
     */
    void rQueue(EptPriceTag t, Map<String, Object> goods, TriggerType triggerType, String batchName, String photo);

    /**
     * 替换商品属性
     *
     * @param attributes 组件
     */
    void rAttr(List<EptAttribute> attributes, Map<String, Object> obj, boolean skip);

    /**
     * @param bgColor 画布背景色
     * @param bytes   模版数据
     * @param color   颜色
     * @param func    消费端
     */
    void mixRGBPixels(String bgColor, List<EptTemplateBytes> bytes, String color, int degree, int width, int height, Consumer<BufferedImage[]> func);

    /**
     * 混色效果
     *
     * @param bytes 数据源
     * @param cache 图像
     * @param color 颜色混合模式
     * @param func  回调
     */
    void mixRGB(List<EptTemplateBytes> bytes, BufferedImage cache, ShakeRGB.ShakeColor color, BiConsumer<Integer, RGBPixels> func);

    /**
     * 全彩显示效果
     *
     * @param bytes 数据源
     * @param cache 图像
     */
    void RGB(List<EptTemplateBytes> bytes, BufferedImage cache);

    /**
     * 切换模版版本
     *
     * @param func1 模版原始字符串数据
     */
    <T> T vMigrate(Supplier<String> func1, Function<JSONObject, T> func2);

    /**
     * 模版多屏渲染
     *
     * @param subs 模版数据
     * @param func 回调
     */
    <T> T multi(EptTemplateSubs subs, Function<BufferedImage, T> func);

    /**
     * @param configure 渲染配置
     * @param column    查询列
     * @param val       ID
     */
    void renderBachBySearch(ModuleConfigure configure, SFunction<EptPriceTag, ?> column, Object... val);
}