package com.vanvov.common.utils;

import com.vanvov.common.http.HttpHelper;
import com.vanvov.common.http.IpUtils;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 获取地址类
 *
 * @author vanv
 */
public final class AddressUtils {
    public static volatile String IPV4 = null;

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
    public static synchronized String getHostIPv4() {
        if (IPV4 == null) {
            IPV4 = HttpHelper.get("https://api.ipify.org", "format=json", StandardCharsets.UTF_8, s -> {
                Pattern compile = Pattern.compile("[0-9.]{7,15}");
                Matcher matcher = compile.matcher(s);
                String ipv4 = matcher.find() ? matcher.group() : System.getProperty("domain", "");
                if ("".equals(ipv4)) {
                    throw new RuntimeException("utils.ipv4.pub.error");
                }
                return ipv4;
            });
        }
        return IPV4;
    }

    /**
     * 获取IP地址地理位置
     *
     * @param enabled 查询远端IP
     * @param ip      IP地址
     */
    public static String getRealAddressByIP(boolean enabled, String ip) {
        if (IpUtils.internalIp(ip)) return "内网IP";
        // 开启查询IP地理位置
        if (enabled) {
            return HttpHelper.get("https://whois.pconline.com.cn/ipJson.jsp", "ip=" + ip, Charset.forName("GB2312"), s -> {
                Pattern compile = Pattern.compile("(?<=addr[\":]{3})[\\u4e00-\\u9fa5\\w.]+");
                Matcher matcher = compile.matcher(s);
                if (matcher.find()) {
                    return matcher.group();
                }
                return "UNKNOWN";
            });
        }
        return "NONE";
    }
}
