package com.vanvov.common.enums;

import com.baomidou.mybatisplus.annotation.IEnum;
import com.vanvov.common.utils.MessageUtils;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/6/14
 */
public enum TriggerType implements IEnum<String> {
    // "绑定下发", "模版更新", "商品更新", "计划任务", "解绑下发"
    BIND("0", "queue.trigger.bind"), TEMPLATE_UPDATE("1", "queue.trigger.template"), GOODS_UPDATE("2", "queue.trigger.goods"), TIMER_UPDATE("3", "queue.trigger.timer"), UNBIND("4", "queue.trigger.unbind");
    private final String value;
    private final String i18n;

    TriggerType(String value, String i18n) {
        this.value = value;
        this.i18n = i18n;
    }

    @Override
    public String getValue() {
        return value;
    }

    public String getI18n() {
        return i18n;
    }

    /**
     * @param value 类型
     */
    public static String findTrigger(String value) {
        if (value == null) return MessageUtils.message(BIND.getI18n());

        for (TriggerType enums : TriggerType.values()) {
            if (enums.getValue().equals(value)) return MessageUtils.message(enums.getI18n());
        }
        return MessageUtils.message(BIND.getI18n());
    }

}
