package com.vanvov.modules.common.mqtt.topic.hardware;

import com.vanvov.modules.common.mqtt.topic.Topic;
import com.vanvov.modules.common.utils.StrUtils;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/28 16:43
 * @description: 价签队列任务下发
 */

@Getter
@Setter
@ToString
public class TagQueue extends Topic {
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
     * 0正常 1超时
     */
    private byte status;

    public TagQueue(String tagCode) {
        super("priceTagUpdate");
        this.tagCode = StrUtils.subAfterStr(tagCode, 10);
    }

    @Override
    public String sendAddr() {
        return "/epts/s2c/" + stationNum + "/priceTag/update";
    }
}
