package com.vanvov.modules.v2.common.mqtt.topic;

import lombok.*;

import java.util.List;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/28 22:44
 * @description: 价签升级 任务下发
 */

@EqualsAndHashCode(callSuper = true)
@Data
public class UpgradeTopic extends Topic {
    @Getter
    @Setter
    @ToString
    private static class Tag {
        /**
         * 价签编码
         */
        private String tagCode;
    }

    /**
     * 升级文件的URL地址
     */
    private String binUrl;
    /**
     * 将升级的价签 的数组
     */
    private List<Tag> tags;


    @Override
    public String getAction() {
        return "eptUpgrade";
    }

    @Override
    public String sendAddr() {
        return "/epts/s2c/priceTag/upgrade";
    }

    @Override
    public String toString() {
        return super.toString() + "UpgradeTopic{" +
                "binUrl='" + binUrl + '\'' +
                ", tags=" + tags +
                '}';
    }
}
