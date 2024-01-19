package com.vanvov.modules.common.mqtt.topic.gateway;

import com.vanvov.modules.common.mqtt.topic.Topic;
import com.vanvov.modules.common.mqtt.topic.hardware.PriceTagCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/1/17
 */
@Getter
@Setter
@ToString
public class RefModify extends Topic {
    /**
     * 0:绑定 1:解绑
     */
    private byte ctrlAct;
    /**
     * 价签列表
     */
    private List<PriceTagCode> tags;

    public RefModify() {
        super("priceTagBelongCtrl");
    }

    @Override
    public String sendAddr() {
        return "/epts/s2c/" + stationNum + "/priceTag/belong";
    }
}
