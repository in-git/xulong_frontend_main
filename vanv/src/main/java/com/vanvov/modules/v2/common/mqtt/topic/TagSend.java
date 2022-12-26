package com.vanvov.modules.v2.common.mqtt.topic;

import com.alibaba.fastjson.annotation.JSONField;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import lombok.*;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/28 16:43
 * @description: 价签队列任务下发
 */

@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@Getter
@Setter
@ToString
public class TagSend extends Topic {
    /**
     * 下发队列,执行完后回传
     */
    private String queueId;
    /**
     * 价签ID
     */
    private String tagCode;
    /**
     * 模板图片URL
     */
    private String imageStr;
    /**
     * 任务执行流水号标识
     */
    private int packetSn;
    /**
     * 商品ID
     */
    private long goodId;
    /**
     * 商品信息
     */
    @JSONField(serialize = false)
    private EptGoods goods;
    /**
     * 尺寸
     */
    private long tagResolution;

    @Override
    public void setAction(String action) {
        super.setAction(action);
    }

    @Override
    public String getAction() {
        return "priceTagUpdate";
    }

    @Override
    public String sendAddr() {
        return "/epts/s2c/" + getStationNum() + "/priceTag/update";
    }
}
