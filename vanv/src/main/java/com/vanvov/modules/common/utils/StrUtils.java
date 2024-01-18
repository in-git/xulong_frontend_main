package com.vanvov.modules.common.utils;

import cn.hutool.core.util.IdUtil;
import org.apache.commons.lang3.StringUtils;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 字符串处理
 * @date 2022/12/29
 */
public class StrUtils extends StringUtils {
    /**
     * 资源路径前缀
     */
    private final static Pattern PRE_REGEX = Pattern.compile("(?<=http(s)?.{0,60}(/epts-api)?/profile).+");

    public static String preUrlReplace(String preUrl, String source) {
        Matcher matcher = PRE_REGEX.matcher(source);
        if (matcher.find()) {
            return preUrl + matcher.group();
        }
        return (source.startsWith("http://") || source.startsWith("https://")) ? source : preUrl + source;
    }

    /**
     * 首字母小写
     *
     * @param str 字符串
     */
    public static String lowerFirst(String str) {
        if (str == null || str.isEmpty()) return str;
        char c = str.charAt(0);
        if (c > 0x40 && c <= 0x5a) {
            return ((char) (c + 32)) + str.substring(1);
        }
        return str;
    }

    /**
     * 首字母大写
     *
     * @param str 字符串
     */
    public static String upperFirst(String str) {
        if (str == null || str.isEmpty()) return str;
        char c = str.charAt(0);
        if (c > 0x60 && c <= 0x7a) {
            return ((char) (c - 32)) + str.substring(1);
        }
        return str;
    }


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
     * 生成雪花ID
     */

    public static long snowId() {
        return IdUtil.getSnowflake(1, 1).nextId();
    }

    /**
     * 判断是否为整数
     */
    public static boolean isInteger(Object obj) {
        return obj != null && Pattern.compile("[0-9]+").matcher(String.valueOf(obj)).matches();
    }

    /**
     * 判断是否为数值
     */
    public static boolean isFloat(Object obj) {
        return obj != null && Pattern.compile("^\\d+(\\.\\d+)?$").matcher(String.valueOf(obj)).matches();
    }

    /**
     * 判断是否包含浮点数
     */
    public static boolean containsFloat(Object obj) {
        return obj != null && Pattern.compile("\\d+\\.\\d+").matcher(String.valueOf(obj)).find();
    }

    /**
     * @param str 价签编号
     */
    public static boolean isNewCodeRule(String str) {
        return Pattern.compile("^[1-9](0?[1-9]|1[0-2])\\d{13}$").matcher(str).matches();
    }

    /**
     * 判断是不是URL
     */
    public static boolean isURL(String str) {
        return str != null && Pattern.compile("(http|https)://\\S*").matcher(str).find();
    }

    /**
     * @param strings 版本字符串转换 (eg:1.0.1)
     */
    public static Long version2integer(String strings) {
        if (strings != null && Pattern.compile("(\\d{1,3}[.]?){3}").matcher(strings).find()) {
            StringBuilder builder = new StringBuilder();
            for (String string : strings.split("\\.")) {
                if (string.length() < 3) {
                    string = StringUtils.rightPad(string, 3, "0");
                }
                builder.append(string);
            }
            return Long.parseLong(builder.toString());
        }
        return 100000000L;
    }

    /**
     * @param uid 商户ID
     */
    public static String sign(String sid, String key, String uid, long timestamp) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("MD5");
        String str = "sid=" + sid + "&key=" + key + "&uid=" + uid + "&timestamp=" + timestamp;
        md.update(str.getBytes(StandardCharsets.UTF_8));
        return new BigInteger(1, md.digest()).toString(16);
    }

    /**
     * @param platform 平台名称
     */
    public static String sidEncrypt(String sid, String platform) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("MD5");
        md.update((platform + sid).getBytes(StandardCharsets.UTF_8));
        return new BigInteger(1, md.digest()).toString(16);
    }
}
