package com.vanvov.modules.common.mqtt.topic.gateway;

import com.vanvov.modules.common.mqtt.topic.Topic;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/1/26
 */
@Getter
@Setter
@ToString
public class GwWhiteList extends Topic {
    /**
     * 执行流水号
     */
    private int packetSn;
    /**
     * 长度
     */
    private int listLen;

    /**
     * 任务
     */
    private List<TagWhite> listTags;

    public GwWhiteList() {
        super("taskList");
    }

    @Override
    public String sendAddr() {
        return "/epts/s2c/" + stationNum + "/taskList";
    }

    @Getter
    public static class TagWhite {
        private final Long id;

        public TagWhite(Long id) {
            this.id = id;
        }
    }
}
