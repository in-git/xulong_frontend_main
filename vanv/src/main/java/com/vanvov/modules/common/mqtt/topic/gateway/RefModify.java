package com.vanvov.modules.common.mqtt.topic.gateway;

import com.vanvov.modules.common.mqtt.topic.Topic;
import com.vanvov.modules.common.mqtt.topic.hardware.PriceTagRef;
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
     * 0:对信号范围内价签操作 1:对已绑定原组迁移 2:指定价签解绑
     */
    private byte ctrlType;
    /**
     * 价签列表
     */
    private List<PriceTagRef> tags;

    public RefModify() {
        super("priceTagBelongCtrl");
    }

    @Override
    public String sendAddr() {
        return "/epts/s2c/" + stationNum + "/priceTag/belong";
    }
}
