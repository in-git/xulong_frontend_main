package com.vanvov.modules.v2.send;


import com.alibaba.fastjson.JSONObject;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.priceTag.bo.EptPriceTagEditBo;
import com.vanvov.modules.v2.mqtt.topic.BackstageTopic;

import java.util.List;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/12/2 10:55
 * @description: 下发处理
 */
public interface SendService {
    /**
     * 生成队列ID
     *
     * @return
     */
    String randQueueId();

    /**
     * 截取价签编码
     *
     * @param tagCode 价签编码
     * @return
     */
    String tagCodeSub(String tagCode);

    /**
     * 生成SN码
     *
     * @return
     */
    int randSn();

    /**
     * 模板更新更新价签
     *
     * @param data 模板数据
     */
    void templateBachUpdate(JSONObject data);

    /**
     * @param ep 价签信息
     */
    void tagPriceUpdate(EptPriceTagEditBo ep);

    /**
     * @param goods 商品信息
     */
    void goodsUpdate(EptGoods goods);

    /**
     * @param topics 消息列表
     */
    void createQueue(List<BackstageTopic> topics);

    /**
     * 发送主题
     *
     * @param topics 消息列表
     */
    void sendTopic(List<BackstageTopic> topics);

}
