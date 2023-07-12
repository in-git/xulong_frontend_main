package com.vanvov.common.enums;

import com.baomidou.mybatisplus.annotation.IEnum;
import com.vanvov.common.utils.MessageUtils;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/3/10
 */
public enum QueueError implements IEnum<String> {
    // "价签不在线", "无法发送主题", "网关未响应", "缓存已过期", "未绑定基站"
    OFFLINE("0", "queue.error.offline"), NOT_SEND("1", "queue.error.send"), UNANSWERED("2", "queue.error.unanswered"), CACHE_DELETE("3", "queue.error.cache_deleted"), NOT_BIND_STATION("4", "queue.error.not_bind_station");
    private final String value;
    private final String i18n;

    QueueError(String value, String i18n) {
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
    public static String findErr(String value) {
        if (value == null) return "";
        for (QueueError error : QueueError.values()) {
            if (error.getValue().equals(value)) return MessageUtils.message(error.getI18n());
        }
        return "";
    }
}
