package com.vanvov.common.enums;

import com.baomidou.mybatisplus.annotation.IEnum;
import lombok.Getter;
import lombok.ToString;

/**
 * @authoer: HuangYongLang
 * @createDate: 2023/2/9 下午9:56
 * @description:
 */
@Getter
@ToString
public enum QueueStatus implements IEnum<String> {
    // 待下发、已下发、更新中、已更新、任务超时、已取消
    READY("0", "加入队列"), SENDING("1", "待更新"), UPDATING("2", "更新中"), UPDATED("3", "已更新"), TIMEOUT("4", "任务超时"), CANCEL("5", "已取消");

    private final String value;
    @Getter
    private final String desc;

    QueueStatus(String value, String desc) {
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
    public static String findDesc(String value) {
        if (value == null) return "Unknown";

        for (QueueStatus enums : QueueStatus.values()) {
            if (enums.getValue().equals(value)) return enums.getDesc();
        }
        return "Unknown";
    }
}