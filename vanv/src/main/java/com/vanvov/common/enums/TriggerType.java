package com.vanvov.common.enums;

import com.baomidou.mybatisplus.annotation.IEnum;
import lombok.Getter;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/6/14
 */
public enum TriggerType implements IEnum<String> {
    // "绑定下发", "模板更新", "商品更新", "定时任务", "解绑下发"
    BIND("0", "绑定下发"), TEMPLATE_UPDATE("1", "模板更新"), GOODS_UPDATE("2", "商品更新"), TIMER_UPDATE("3", "定时任务"), UNBIND("4", "解绑下发");
    private final String value;
    @Getter
    private final String desc;

    TriggerType(String value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    @Override
    public String getValue() {
        return value;
    }

    /**
     * @param value 类型
     */
    public static String findTrigger(String value) {
        if (value == null) return "Unknown";

        for (TriggerType enums : TriggerType.values()) {
            if (enums.getValue().equals(value)) return enums.getDesc();
        }
        return "Unknown";
    }
}
