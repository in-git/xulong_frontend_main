package com.vanvov.modules.v2.mqtt.topic;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/28 16:43
 * @description: 后台价签刷新任务下发
 */

@EqualsAndHashCode(callSuper = true)
@Data
public class BackstageTopic extends Topic {
    /**
     * 下发队列,执行完后回传
     */
    private Long queueId;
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
    private Short packetSn;

    @Override
    public String getAction() {
        return "priceTagUpdate";
    }

    @Override
    protected String sendAddr() {
        return "/epts/s2c/priceTag/update";
    }

    @Override
    public String toString() {
        return super.toString() + "PriceTagRefresh{" +
                "queueId=" + queueId +
                ", tagCode='" + tagCode + '\'' +
                ", imageStr='" + imageStr + '\'' +
                ", packetSn=" + packetSn +
                '}';
    }
}
