package com.vanvov.modules.common.mqtt.topic.hardware;

import com.vanvov.modules.common.utils.StrUtils;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/1/17
 */
@Getter
@Setter
public class PriceTagCode implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 价签编码
     */
    private String tagCode;

    public PriceTagCode(String tagCode) {
        this.tagCode = StrUtils.subAfterStr(tagCode, 10);
    }
}
