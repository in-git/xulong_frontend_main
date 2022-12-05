package com.vanvov.modules.v2.send;


import com.alibaba.fastjson.JSONObject;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.priceTag.bo.EptPriceTagEditBo;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.v2.mqtt.topic.BackstageTopic;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.List;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/12/2 10:55
 * @description: 下发业务处理
 */
public interface SendService {
    /**
     * @return 生成任务队列的ID
     */
    String randQueueId();

    /**
     * @param tagCode 价签编码
     * @return 截取10位长度的价签编码
     */
    String tagCodeSub(String tagCode);

    /**
     * @return 生成SN标识码
     */
    int randSn();

    /**
     * @param color 颜色名
     * @return 颜色序号
     */
    int searchColor(String color);

    /**
     * 更新价签信息
     *
     * @param image      图片信息
     * @param tag        价签信息
     * @param resolution 尺寸
     * @param ip         访问IP
     * @param color      颜色
     * @throws IOException IO
     */
    void tagUpdate(BufferedImage image, EptPriceTag tag, EptResolution resolution, String ip, int color) throws IOException;

    /**
     * 模板改动后触发的批量下发(批量下发模板绑定的价签)
     *
     * @param data 模板数据
     */
    void templateBachUpdate(JSONObject data);

    /**
     * 价签页面绑定操作触发的单个下发
     *
     * @param ep 价签信息
     */
    void tagPriceUpdate(EptPriceTagEditBo ep);

    /**
     * 修改商品信息后触发的批量下发(批量下发商品绑定的价签)
     *
     * @param goods 商品信息
     */
    void goodsUpdate(EptGoods goods);

    /**
     * 创建队列
     *
     * @param topics 下发数据列表
     */
    void createQueue(List<BackstageTopic> topics);

    /**
     * 批量下发
     *
     * @param topics 下发数据列表
     */
    void sendTopic(List<BackstageTopic> topics);

}
