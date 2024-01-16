package com.vanvov.modules.common.mqtt.topic;

import com.vanvov.modules.common.utils.StrUtils;
import lombok.Getter;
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
     * 升级价签
     */
    private List<TagsCode> tags;
    /**
     * 升级包地址
     */
    private String binUrl;
    /**
     * 价签尺寸
     */
    private String eptScreenSize;
    /**
     * 固件版本
     */
    private String fwCode;

    /**
     * 任务执行流水号标识
     */
    private int packetSn;

    /**
     * 尺寸编码
     */
    private byte pixelCode;

    public TagUpgrade() {
        super("eptUpgrade");
    }

    @Override
    public String sendAddr() {
        return "/epts/s2c/" + stationNum + "/priceTag/upgrade";
    }

    @Getter
    @Setter
    @ToString
    public static class TagsCode {
        /**
         * 价签编码
         */
        private String tagCode;

        public TagsCode(String tagCode) {
            this.tagCode = StrUtils.subAfterStr(tagCode, 10);
        }
    }
}
