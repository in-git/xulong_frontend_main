package com.vanvov.modules.common.mqtt.topic;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/5/17
 */
@Getter
@Setter
@ToString
public class GatewayUpgrade extends Topic {

    /**
     * 升级对象标志0:网关应用；1:基站射频；2:webSocket
     */
    private Byte upgradeTarget;

    /**
     * 固件文件资源定位符
     */
    private String binUrl;

    public GatewayUpgrade() {
        super("gwApUpgrade");
    }

    @Override
    public String sendAddr() {
        return "/epts/s2c/" + stationNum + "/GwAp/upgrade";
    }
}
