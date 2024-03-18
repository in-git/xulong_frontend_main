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
     * 0:名单非空 1:名单为空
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
         * 0x00: 任务完成
         * 0x01~0x7F: 点名超时次数
         * 0x80: 旧任务替换新任务
         * 0x81~0xFF: 推图超时次数
         */
        private short state;

        public String getTagCode() {
            // 不足10位补0
            return String.format("%10s", tagCode).replace(" ", "0");
        }
    }
}
