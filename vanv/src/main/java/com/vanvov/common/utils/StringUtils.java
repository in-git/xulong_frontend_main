package com.vanvov.common.utils;

/**
 * @description 字符串工具类
 * @author zsj
 * @date Nov 08, 2022 Tue 8:57
 * @remark 涵盖字符串处理常用功能
 */

public class StringUtils {
    /**
     * 字符串替换
     *
     * @param source 包含动态标志的源串
     * @param replaceWith 动态标志部分替换为的字符串
     * @return
     */
    public static String textReplacing(String source, String replaceWith) {
        int iFlagBeginAt = source.indexOf('{');
        int iFlagEndAt = source.lastIndexOf('}');

        String strToBeReplaced = source.substring(iFlagBeginAt, iFlagEndAt + 1);

        return source.replace(strToBeReplaced, replaceWith);
    }
}
