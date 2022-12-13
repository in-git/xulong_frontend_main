package com.vanvov.modules.v2.common.mqtt.service;


import com.alibaba.fastjson.JSONObject;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.priceTag.bo.EptPriceTagEditBo;
import com.vanvov.modules.v2.common.mqtt.topic.BackstageTopic;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/12/2 10:55
 * @description: 下发业务处理
 */
public interface SendService {

    /**
     * 下发
     *
     * @param topic 下发价签更新数据
     */
    void sendBackstage(BackstageTopic topic);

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
     * 上传批量绑定文件后执行
     *
     * @param bytes 字节流
     */
    void bachBindExcel(byte[] bytes);

}
