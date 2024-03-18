package com.vanvov.common.enums;

import com.baomidou.mybatisplus.annotation.IEnum;
import lombok.Getter;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/3/10
 */
public enum QueueError implements IEnum<String> {
    // "价签不在线", "无法发送主题", "网关未响应", "缓存已过期", "未绑定基站"
    OFFLINE("0", "价签不在线"), NOT_SEND("1", "消息无法发出"), UNANSWERED("2", "基站未做响应"), CACHE_DELETE("3", "下发缓存已过期"), NOT_BIND_STATION("4", "未绑定基站"), REPLACED_NEW_TASK("5", "已被新任务取代");
    private final String value;
    @Getter
    private final String desc;

    QueueError(String value, String desc) {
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
    public static String findErr(String value) {
        if (value == null) return "";

        for (QueueError error : QueueError.values()) {
            if (error.getValue().equals(value)) return error.getDesc();
        }
        return "";
    }
}
