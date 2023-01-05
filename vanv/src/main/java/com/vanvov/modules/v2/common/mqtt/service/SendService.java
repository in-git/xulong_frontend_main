package com.vanvov.modules.v2.common.mqtt.service;


import com.alibaba.fastjson.JSONObject;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.template.json.EptTemplateJson;

import java.awt.image.BufferedImage;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/12/2 10:55
 * @description: 下发业务处理
 */
public interface SendService {
    /**
     * 价签刷新下发
     *
     * @param goods 商品信息
     * @param tag   价签信息
     * @param num   基站编号
     * @param img   传输图像
     */
    void sendTagImage(EptGoods goods, EptPriceTag tag, String num, String img);

    /**
     * 查询价签相关关的基站ID与编号
     *
     * @param tagList 价签集合
     */
    Map<Long, String> stationsMap(List<EptPriceTag> tagList);

    /**
     * 查询价签相关的商品
     *
     * @param tagList 价签集合
     */
    Map<Long, EptGoods> goodsMap(List<EptPriceTag> tagList);

    /**
     * 旋转角度
     *
     * @param resolutionId 尺寸ID
     */
    int degree(Serializable resolutionId);

    /**
     * 存储价签图片
     *
     * @param id    价签ID
     * @param image 渲染图片
     */
    String tagFile(Long id, BufferedImage image);

    /**
     * 存储价签二值化图片
     *
     * @param id     价签ID
     * @param image  图片
     * @param degree 旋转角度
     * @param color  目标设备颜色
     */
    String tagBitFile(Long id, BufferedImage image, int degree, String color);

    /**
     * 缓存模板
     *
     * @param templateId 模板Id
     * @param jo         模板数据
     */
    void cacheTemplate(Long templateId, JSONObject jo);

    /**
     * 读取模板数据
     *
     * @param templateId 模板ID
     */
    EptTemplateJson readCacheTemplate(Long templateId);
}