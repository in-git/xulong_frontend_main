package com.vanvov.common.enums;

import com.baomidou.mybatisplus.annotation.IEnum;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 价签目标颜色
 * @date 2023/5/17
 */
public enum TargetColor implements IEnum<String> {
    BLACK_WHITE("0", "黑白"), BLACK_WHITE_RED("1", "黑白红"), BLACK_WHITE_YELLOW("2", "黑白黄");

    private final String value;
    private final String color;

    TargetColor(String value, String color) {
        this.value = value;
        this.color = color;
    }

    @Override
    public String getValue() {
        return value;
    }

    public String getColor() {
        return color;
    }

    /**
     * @param value 编号
     */
    public static String findColor(String value) {
        if (value == null) return BLACK_WHITE_RED.getColor();

        for (TargetColor color : TargetColor.values()) {
            if (color.getValue().equals(value)) return color.getColor();
        }
        return BLACK_WHITE_RED.getColor();
    }
}
