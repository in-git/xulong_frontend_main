package com.vanvov.modules.v2.common.mqtt.topic;

import lombok.*;

import java.util.List;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 价签升级下发
 * @date 2022/12/15
 */
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@Getter
@Setter
@ToString
public class TagUpgrade extends Topic {
    /**
     * 升级包地址
     */
    private String binUrl;
    /**
     * 升级价签的ID
     */
    private List<TagsCode> tags;

    @Override
    public void setAction(String action) {
        super.setAction(action);
    }

    @Override
    public String getAction() {
        return "eptUpgrade";
    }

    @Override
    public String sendAddr() {
        return "/epts/s2c/priceTag/upgrade";
    }

    @NoArgsConstructor
    @Getter
    @Setter
    @ToString
    public static class TagsCode {
        /**
         * 价签编码
         */
        private String tagCode;
    }
}
