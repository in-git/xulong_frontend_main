package com.vanvov.common.enums;

import com.baomidou.mybatisplus.annotation.IEnum;
import lombok.Getter;
import lombok.ToString;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2022/12/15
 */

@Getter
@ToString
public enum OnlineStatus implements IEnum<String> {
    ON_LINE("0", "在线"), OFF_LINE("1", "离线");
    private final String value;
    private final String desc;

    OnlineStatus(String value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}
