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
    READY("0", "准备就绪"), SENDING("1", "主题发送"), UPDATING("2", "正在更新"), UPDATED("3", "更新完成"), OVERDUE("4", "任务超时"), DELETED("5", "已被删除");
    private final String value;
    private final String desc;

    QueueStatus(String value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    @Override
    public String getValue() {
        return value;
    }
}
