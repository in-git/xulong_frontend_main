package com.vanvov.modules.common.mqtt.topic.hardware;

import com.vanvov.modules.common.mqtt.topic.Topic;
import com.vanvov.modules.common.utils.StrUtils;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 价签闪灯
 * @date 2022/12/29
 */
@Getter
@Setter
@ToString
public class FlashLight extends Topic {
    /**
     * 下发队列,执行完后回传
     */
    private String queueId;
    /**
     * 价签ID
     */
    private String tagCode;
    /**
     * 亮灯颜色
     */
    private Integer colorLight;
    /**
     * 亮灯次数
     */
    private Integer flashTimes;
    /**
     * 包流号
     */
    private Integer packetSn;

    public FlashLight(String tagCode) {
        super("priceTagFlashLight");
        this.tagCode = StrUtils.subAfterStr(tagCode, 10);
    }

    @Override
    public String sendAddr() {
        return "/epts/s2c/" + stationNum + "/priceTag/flashLight";
    }

}
