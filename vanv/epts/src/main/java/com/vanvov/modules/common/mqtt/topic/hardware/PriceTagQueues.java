package com.vanvov.modules.common.mqtt.topic.hardware;

import com.vanvov.modules.common.mqtt.topic.Topic;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 批量下发
 * @date 2024/1/12
 */
@Getter
@Setter
@ToString
public class PriceTagQueues extends Topic {
    /**
     * 下发队列,执行完后回传
     */
    private String queueId;
    /**
     * 资源前缀
     */
    private String imageStr;
    /**
     * 0正常 1超时
     */
    private byte status;
    /**
     * 升级价签
     */
    private List<PriceTagPacket> tags;

    public PriceTagQueues() {
        super("priceTagUpdate");
    }

    @Override
    public String sendAddr() {
        return "/epts/s2c/" + stationNum + "/priceTag/update";
    }
}
