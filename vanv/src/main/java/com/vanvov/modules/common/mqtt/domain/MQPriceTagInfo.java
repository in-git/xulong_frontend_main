package com.vanvov.modules.common.mqtt.domain;

import com.vanvov.modules.common.utils.StrUtils;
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
         * 价签所属基站的基站序号
         */
        private Byte bLApSn;
        /**
         * 信号强度
         */
        private short rssi;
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
        private byte flag;
        /**
         * 电量
         */
        private short value0;
        /**
         * 温度
         */
        private short value1;
        /**
         * 功率
         */
        private short value2;
        /**
         * 速率
         */
        private short value3;
        /**
         * 新协议
         */
        private boolean nProto;
        /**
         * 固件版本
         */
        private String version;
        /**
         * 电压
         */
        private short soc;
        /**
         * 温度
         */
        private int celsius;

        public String getTagCode() {
            if (!StrUtils.isInteger(tagCode)) return tagCode;
            // 不足10位补0
            return String.format("%010d", Long.parseLong(tagCode));
        }
    }
}