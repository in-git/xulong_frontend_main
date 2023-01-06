package com.vanvov.modules.v2.common.utils;

import cn.hutool.core.util.IdUtil;
import org.apache.commons.lang3.StringUtils;

import java.util.regex.Pattern;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 字符串处理
 * @date 2022/12/29
 */
public class StrUtils extends StringUtils {

    /**
     * 生成 1-32767*2 的值
     *
     * @return 生成两个字节范围长的的整型
     */
    public static int shortId() {
        return (int) (Math.random() * Math.round(Short.MAX_VALUE * 2 - 1) + 1);
    }

    /**
     * @param str    截取后N个长度的字符串
     * @param length 截取长度
     * @return 截取10位长度的价签编码
     */
    public static String subAfterStr(String str, int length) {
        if (str == null) return "";
        return (str.length() > length) ? str.substring(str.length() - length) : str;
    }

    /**
     * 生辰雪花ID
     */

    public static long snowId() {
        return IdUtil.getSnowflake(1, 1).nextId();
    }

    /**
     * 判断是否为整数
     *
     * @param str 字符串
     */
    public static boolean isInteger(String str) {
        return Pattern.compile("[0-9]+").matcher(str).matches();
    }
}
