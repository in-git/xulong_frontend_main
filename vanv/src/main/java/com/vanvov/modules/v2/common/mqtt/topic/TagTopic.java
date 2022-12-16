package com.vanvov.modules.v2.common.mqtt.topic;

import lombok.*;

import java.util.List;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/28 21:58
 * @description: 基站对价签 信息上报
 */

@EqualsAndHashCode(callSuper = true)
@Data
public class TagTopic extends Topic {
    @Getter
    @Setter
    @ToString
    private static class Tag {
        /**
         * 价签ID
         */
        private String tagCode;
        /**
         * 基站连接价签的信号强度值
         */
        private int rssi;
        /**
         * 更新任务执行流水号（跟踪结果）
         */
        private int packetSn;
        /**
         * 指明
         * 后续 数据域业务 含义
         * 1：电量 温度 功率 速率
         * 2：固件版本
         * 3：屏参数（尺寸 IC+ 颜色 温度）
         * 4：硬件参数 IC+NFC+ 灯颜色）
         */
        private Short flag;
        /**
         * 固件（版本）编码
         */
        private String fwCode;
        /**
         * 剩余电量
         */
        private int sco;
        /**
         * （摄氏）温度
         */
        private Float centigrade;
    }

    /**
     * 上报的价签数
     */
    private String rangeTag;

    /**
     * 上报的价签属性
     */
    private List<Tag> tags;


    @Override
    public String getAction() {
        return "priceTagInfo";
    }

    @Override
    public String sendAddr() {
        return "/epts/c2s/station/" + getStationNum() + "/priceTag";
    }

    @Override
    public String toString() {
        return super.toString() + "PriceTagEscalation{" +
                "rangeTag='" + rangeTag + '\'' +
                ", tags=" + tags +
                '}';
    }
}
