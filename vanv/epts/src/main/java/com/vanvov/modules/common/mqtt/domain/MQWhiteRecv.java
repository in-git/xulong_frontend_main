package com.vanvov.modules.common.mqtt.domain;

import com.vanvov.modules.common.mqtt.topic.gateway.GwWhiteList;
import lombok.*;

import java.util.List;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/1/26
 */
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@Setter
@Getter
@ToString
public class MQWhiteRecv extends MQBody {
    /**
     * 已接收到的任务名单长度
     */
    private int recListLen;

    /**
     * 执行流水号
     */
    private Integer packetSn;

    /**
     * 任务
     */
    private List<GwWhiteList.TagWhite> listTags;

    @Getter
    public static class TagWhite {
        private final Long id;

        public TagWhite(Long id) {
            this.id = id;
        }
    }
}
