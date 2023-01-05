package com.vanvov.modules.v2.common.mqtt.topic;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 价签升级下发
 * @date 2022/12/15
 */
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

    public TagUpgrade() {
        super("eptUpgrade");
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
