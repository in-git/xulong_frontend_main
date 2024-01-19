package com.vanvov.modules.common.mqtt.topic.gateway;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 基站重置
 * @date 2023/6/13
 */
@Getter
@Setter
@ToString(callSuper = true)
public class GwReset extends GwApi {
    /**
     * MQTT服务器IP
     */
    private String serverIp;
    /**
     * 基站编号
     */
    private String clientId;
    /**
     * MQTT用户名
     */
    private String username;
    /**
     * MQTT密码
     */
    private String password;
    /**
     * MQTT端口
     */
    private String port;
}
