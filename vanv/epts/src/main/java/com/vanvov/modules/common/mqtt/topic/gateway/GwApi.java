package com.vanvov.modules.common.mqtt.topic.gateway;

import com.vanvov.modules.common.mqtt.topic.Topic;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 基站设置
 * @date 2023/6/13
 */
@Getter
@Setter
@ToString
public class GwApi extends Topic {
    /**
     * 0基站信息 1基站mqtt客户端设置 2基站运行状态
     */
    private Byte reqTarget;

    /**
     * 组网编号
     */
    private Byte belongSn;

    public GwApi() {
        super("reqServer");
    }

    @Override
    public String sendAddr() {
        return "$delayed/5//epts/s2c/" + stationNum + "/reqServer";
    }
}
