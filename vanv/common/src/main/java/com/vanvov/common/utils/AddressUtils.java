package com.vanvov.common.utils;

import com.vanvov.common.http.IpUtils;
import com.vanvov.common.retrofit.Ipv4Service;
import dev.failsafe.RetryPolicy;
import dev.failsafe.retrofit.FailsafeCall;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;
import retrofit2.Retrofit;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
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

    final static Map<String, Integer> tMap = new ConcurrentHashMap<>();

    /**
     * 获取公网IP
     */
    public static synchronized String getHostIPv4() {
        if (IPV4 == null) {
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl("https://whois.pconline.com.cn/")
                    .build();

            Ipv4Service ipv4Service = retrofit.create(Ipv4Service.class);
            Call<ResponseBody> call = ipv4Service.ipv4("0");
            RetryPolicy<Response<ResponseBody>> retryPolicy = RetryPolicy.<Response<ResponseBody>>builder()
                    .withDelay(Duration.ofMillis(3000))
                    .withJitter(.25)
                    .onRetry(t -> System.out.println("https://whois.pconline.com.cn/ipJson.jsp retrying."))
                    .onSuccess(t -> System.out.println("https://whois.pconline.com.cn/ipJson.jsp GET IPV4 = " + t))
                    .onFailure(t -> System.out.println("https://whois.pconline.com.cn/ipJson.jsp failure."))
                    .build();
            FailsafeCall<ResponseBody> compose = FailsafeCall.with(retryPolicy).compose(call);
            try {
                Response<ResponseBody> execute = compose.execute();
                Pattern compile = Pattern.compile("[0-9.]{7,15}");
                Matcher matcher = compile.matcher(Objects.requireNonNull(execute.body()).string());
                IPV4 = matcher.find() ? matcher.group() : System.getProperty("domain", "");
            } catch (IOException e) {
                throw new RuntimeException("utils.ipv4.pub.error");
            }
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
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl("https://whois.pconline.com.cn/")
                    .build();

            Ipv4Service ipv4Service = retrofit.create(Ipv4Service.class);
            Call<ResponseBody> call = ipv4Service.who("1", ip);
            RetryPolicy<Response<ResponseBody>> retryPolicy = RetryPolicy.<Response<ResponseBody>>builder()
                    .withDelay(Duration.ofMillis(3000))
                    .withJitter(.25)
                    .onRetry(t -> System.out.println("https://whois.pconline.com.cn/ipJson.jsp retrying."))
                    .onSuccess(t -> System.out.println("https://whois.pconline.com.cn/ipJson.jsp GET IPV4 = " + t))
                    .onFailure(t -> System.out.println("https://whois.pconline.com.cn/ipJson.jsp failure."))
                    .build();
            FailsafeCall<ResponseBody> compose = FailsafeCall.with(retryPolicy).compose(call);
            try {
                Response<ResponseBody> execute = compose.execute();
                Pattern compile = Pattern.compile("(?<=addr[\":]{3})[\\u4e00-\\u9fa5\\w.]+");
                Matcher matcher = compile.matcher(Objects.requireNonNull(execute.body()).string());
                if (matcher.find()) {
                    return matcher.group();
                }
            } catch (IOException ignored) {
            }
            return "UNKNOWN";
        }
        return "NONE";
    }
}
