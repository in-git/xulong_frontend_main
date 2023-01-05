package com.vanvov.modules.v2.common.mqtt.domain;

import lombok.*;

import java.util.List;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 基站上报价签信息
 * @date 2022/12/15
 */
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@Getter
@Setter
@ToString
public class MQPriceTagInfo extends MQBody {
    /**
     * 上报的价签数
     */
    private String rangeTag;
    /**
     * 价签
     */
    private List<TagInfo> tags;

    @NoArgsConstructor
    @Getter
    @Setter
    @ToString
    public static class TagInfo {
        /**
         * 价签ID
         */
        private String tagCode;
        /**
         * 信号强度
         */
        private Integer rssi;
        /**
         * 下发队列任务执行流水号(+1)
         */
        private int packetSn;
        /**
         * 指明后续数据域业务含义
         * 1 电量+温度+功率+速率
         * 2 固件版本
         * 3 屏参数（尺寸+IC+颜色+温度）
         * 4 硬件参数（IC+NFC+灯颜色）
         */
        private String flag;
        /**
         * 固件（版本）编码
         */
        private String fwCode;
        /**
         * 剩余电量
         */
        private Integer soc;
        /**
         * （摄氏）温度
         */
        private Float centigrade;

    }

}
