package com.vanvov.modules.common.service;


import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.vanvov.common.enums.TriggerType;
import com.vanvov.images.rgb.RGBPixels;
import com.vanvov.images.rgb.ShakeRGB;
import com.vanvov.modules.common.domain.*;
import com.vanvov.modules.device.domain.EptMediaDevice;
import com.vanvov.modules.priceTag.domain.EptPriceTag;

import java.awt.image.BufferedImage;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/12/2 10:55
 * @description: 模块业务处理
 */
public interface IModuleService {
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
     * 多商品映射多屏
     *
     * @param jo   原始数据
     * @param fill 填充其他屏
     */
    Map<String, Long> refScreenGoods(JSONObject jo, boolean fill);

    /**
     * @param subs    组件
     * @param goodsId 商品
     * @param replace 替换内容
     * @param func    回调
     * @param meta    视频信息
     */
    <T> T component(EptTemplateSubs subs, Long goodsId, boolean replace, Function<BufferedImage, T> func, Consumer<String> meta);

    /**
     * 预览
     *
     * @param subs 模版数据
     * @param map  多商品
     * @param func 回调
     */
    <T> T multi(EptTemplateSubs subs, Map<String, Long> map, Function<BufferedImage, T> func);

    /**
     * 存储文件
     *
     * @param cloud    是否云存储
     * @param im       文件内容
     * @param path     文件路径
     * @param cropPath 物理前置路径
     * @param name     文件名
     * @param format   格式
     * @param func     回调
     */
    <T> T bufferImageToURL(boolean cloud, BufferedImage im, String path, String cropPath, Serializable name, String format, Function<String, T> func);

    /**
     * 存储文件
     *
     * @param cloud    是否云存储
     * @param async    异步上传
     * @param im       文件内容
     * @param path     文件路径
     * @param cropPath 物理前置路径
     * @param name     文件名
     * @param format   格式
     * @param func     回调
     */
    <T> T bufferImageToURL(boolean cloud, boolean async, BufferedImage im, String path, String cropPath, Serializable name, String format, Function<String, T> func);

    /**
     * 存储文件
     *
     * @param cloud  是否云存储
     * @param async  异步上传
     * @param bytes  文件内容
     * @param path   绝对路径
     * @param rPath  相对路径
     * @param name   文件名
     * @param format 格式
     * @param func   回调
     */
    <T> T bufferImageToURL(boolean cloud, boolean async, byte[] bytes, String path, String rPath, Serializable name, String format, Function<String, T> func);

    /**
     * 读取文件信息
     *
     * @param uri 文件路径
     */
    ObjectMeta objectMeta(String uri);

    /**
     * 视频转码
     */
    void videoTranscode(EptAttribute attribute);

    /**
     * 视频截图
     */
    BufferedImage videoScreenShot(EptAttribute attribute);

    /**
     * @param entry     分组价签
     * @param subs      模版数据
     * @param configure 执行参数
     * @param auto      自动切换模版策略/使用指定模版
     */
    void issued(Map.Entry<Long, List<EptPriceTag>> entry, EptTemplateSubs subs, ModuleConfigure configure, boolean auto);

    /**
     * @param configure 渲染配置
     * @param column    查询列
     * @param val       ID
     */
    void renderBachBySearch(ModuleConfigure configure, SFunction<EptPriceTag, ?> column, Object... val);

    /**
     * @param entry     分组LCD
     * @param subs      模板数据
     * @param configure 执行参数
     * @param auto      自动切换模板策略/使用指定模板
     */
    void issuedRGB(Map.Entry<Long, List<EptMediaDevice>> entry, EptTemplateSubs subs, ModuleConfigure configure, boolean auto);

    /**
     * @param configure 渲染配置
     * @param column    查询列
     * @param val       ID
     */
    void renderRGBBySearch(ModuleConfigure configure, SFunction<EptMediaDevice, ?> column, Object... val);
}