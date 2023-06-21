package com.vanvov.modules.common.service;


import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.vanvov.common.enums.TriggerType;
import com.vanvov.modules.common.domain.EptAttribute;
import com.vanvov.modules.common.domain.EptTemplateBytes;
import com.vanvov.modules.common.domain.EptTemplateJson;
import com.vanvov.modules.priceTag.domain.EptPriceTag;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/12/2 10:55
 * @description: 模块业务处理
 */
public interface IModuleService {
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
     * @param photo       下发图片
     */
    void rQueue(EptPriceTag t, Map<String, Object> goods, TriggerType triggerType, String photo);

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
    void mixRGBPixels(Color bgColor, List<EptTemplateBytes> bytes, String color, int degree, int width, int height, Consumer<BufferedImage[]> func);

    /**
     * 混色效果
     *
     * @param bytes 数据源
     * @param cache 图像
     * @param color 颜色混合模式
     */
    void mixRGB(List<EptTemplateBytes> bytes, BufferedImage cache, String color);

    /**
     * 全彩显示效果
     *
     * @param bytes 数据源
     * @param cache 图像
     */
    void RGB(List<EptTemplateBytes> bytes, BufferedImage cache);

    /**
     * @param column 条件列名
     * @param val    参数值
     */
    List<EptPriceTag> relationTagList(SFunction<EptPriceTag, ?> column, Object val);

    /**
     * 根据价签查询商品
     *
     * @param tags   价签列表
     * @param fields 变价属性
     */
    Map<Long, Map<String, Object>> relationGoodsList(List<EptPriceTag> tags, Map<String, String> fields);

    /**
     * 渲染
     *
     * @param jo   模版
     * @param func 后续处理函数
     */
    <T> T render(EptTemplateJson jo, Function<BufferedImage, T> func);

    /**
     * @param id          模版ID
     * @param tags        价签
     * @param fields      变价属性
     * @param triggerType 类型 0绑定下发 1模版更新 2商品更新 3计划任务 4解绑下发
     */
    void renderTemplate(Long id, List<EptPriceTag> tags, Map<String, String> fields, TriggerType triggerType);

    /**
     * @param fields      变价属性
     * @param triggerType 类型 0绑定下发 1模版更新 2商品更新 3计划任务 4解绑下发
     * @param id          价签ID
     */
    void renderBachBind(Map<String, String> fields, TriggerType triggerType, Long... id);

}