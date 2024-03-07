package com.vanvov.common.utils;

import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.http.HttpUtils;
import com.vanvov.common.utils.ip.IpUtils;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 获取地址类
 *
 * @author vanv
 */
public class AddressUtils {
    /**
     * 获取内网IP
     */
    public static String getHostIp() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException ignored) {
            return "127.0.0.1";
        }
    }

    /**
     * 获取公网IP
     */
    public static String getHostIPv4() {
        String str = HttpUtils.get("https://www.taobao.com/help/getip.php", "");
        String pattern = "[0-9.]{7,15}";
        Pattern compile = Pattern.compile(pattern);
        Matcher matcher = compile.matcher(str);
        if (!matcher.find()) {
            throw new CustomI18nException("utils.ipv4.pub.error");
        }
        return matcher.group();
    }

    /**
     * 获取IP地址地理位置
     *
     * @param ip IP地址
     */
    public static String getRealAddressByIP(String ip) {
        if (IpUtils.internalIp(ip)) return "内网IP";
        // 开启查询IP地理位置
        if (VanvConfig.isAddressEnabled()) {
            String str = HttpUtils.get("https://whois.pconline.com.cn/ipJson.jsp", "ip=" + ip, "GB2312");
            Pattern compile = Pattern.compile("(?<=addr[\":]{3})[\\u4e00-\\u9fa5\\w.]+");
            Matcher matcher = compile.matcher(str);
            if (matcher.find()) {
                return matcher.group();
            }
            return "未知";
        }
        return "无";
    }
}
