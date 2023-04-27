package com.vanvov.common.enums;

import com.baomidou.mybatisplus.annotation.IEnum;
import lombok.Getter;
import lombok.ToString;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/3/10
 */
@Getter
@ToString
public enum QueueError implements IEnum<String> {
    OFFLINE("offline", "价签不在线"), NOT_SEND("send", "无法发送主题"), UNANSWERED("unanswered", "网关未响应"), CACHE_DELETE("cache_deleted", "缓存已过期"), NOT_BIND_STATION("not_bind_station", "未绑定基站");
    private final String value;

    private final String msg;

    QueueError(String value, String msg) {
        this.value = value;
        this.msg = msg;
    }

    @Override
    public String getValue() {
        return value;
    }
}
