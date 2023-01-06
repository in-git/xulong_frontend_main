package com.vanvov.common.enums;

import com.baomidou.mybatisplus.annotation.IEnum;
import lombok.Getter;
import lombok.ToString;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2022/12/22
 */
@Getter
@ToString
public enum QueueStatus implements IEnum<String> {
    /**
     * 待更新
     */
    TODO("1"),

    /**
     * 更新中
     */
    UPDATING("2"),

    /**
     * 已更新
     */
    UPDATED("3"),

    /**
     * 已过期
     */
    OVERDUE("4"),

    /**
     * 已删除
     */
    DELETED("5");

    private final String value;

    QueueStatus(String value) {
        this.value = value;
    }
}
