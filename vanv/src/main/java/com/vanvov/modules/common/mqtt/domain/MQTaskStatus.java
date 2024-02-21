package com.vanvov.modules.common.mqtt.domain;

import lombok.*;

import java.util.List;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/1/18
 */
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@Setter
@Getter
@ToString
public class MQTaskStatus extends MQBody {
    /**
     * 任务标志
     */
    private byte taskFlag;
    /**
     * 0:直接推送价签 1:需唤醒价签
     */
    private Byte taskListNull;
    /**
     * 价签数据
     */
    private List<PriceTagRecv> typeTaskAttr;

    @Getter
    @Setter
    @ToString
    public static class PriceTagRecv {
        /**
         * 价签编码
         */
        private String tagCode;
        /**
         * 执行流水号
         */
        private short packetSn;
        /**
         * 执行状态
         */
        private byte state;

        public String getTagCode() {
            // 不足10位补0
            return String.format("%10s", tagCode).replace(" ", "0");
        }
    }
}
