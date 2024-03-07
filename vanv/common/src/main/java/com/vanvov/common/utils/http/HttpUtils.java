package com.vanvov.common.utils.http;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 通用http发送方法
 *
 * @author vanv
 */
public final class HttpUtils {
    private static final Logger log = LoggerFactory.getLogger(HttpUtils.class);

    /**
     * 设置请求头参数
     *
     * @param conn   连接对象
     * @param header 请求头参数
     */
    public static void setRequestHeader(URLConnection conn, Map<String, String> header) {
        conn.setRequestProperty("accept", "*/*");
        conn.setRequestProperty("connection", "Keep-Alive");
        conn.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1;SV1)");
        conn.setRequestProperty("Accept-Charset", "utf-8");
        conn.setRequestProperty("contentType", "utf-8");
        if (header != null) {
            for (Map.Entry<String, String> entry : header.entrySet()) {
                conn.setRequestProperty(entry.getKey(), entry.getValue());
            }
        }
    }

    /**
     * 读取相应的数据
     *
     * @param stream  数据流
     * @param charset 字符集
     */
    private static String parseHttpResponse(InputStream stream, String charset) throws IOException {
        StringBuilder result = new StringBuilder();
        try (BufferedInputStream in = new BufferedInputStream(stream)) {
            int size = 2048;
            byte[] bytes = new byte[size];
            int len;
            while ((len = in.read(bytes)) != -1) {
                result.append(new String(bytes, 0, len, Optional.ofNullable(charset).map(Charset::forName).orElse(StandardCharsets.UTF_8)));
            }
        }
        return result.toString();
    }

    /**
     * 向指定 URL 发送GET方法的请求
     *
     * @param url   发送请求的 URL
     * @param param 请求参数，请求参数应该是 name1=value1&name2=value2 的形式。
     * @return 所代表远程资源的响应结果
     */
    private static String send(String url, String param, String method, String charset, Map<String, String> header) {
        String urlNameString = url + Optional.ofNullable(param).map(t -> "?" + t).orElse("");
        log.debug("send - {}", urlNameString);

        HttpURLConnection conn;
        try {
            URL realUrl = new URL(urlNameString);
            conn = (HttpURLConnection) realUrl.openConnection();
            conn.setRequestMethod(method);
            setRequestHeader(conn, header);
            conn.connect();
            return parseHttpResponse(conn.getInputStream(), charset);
        } catch (IOException e) {
            log.debug("调用HttpUtils.send ConnectException, url=" + url + ",param=" + param, e);
        }
        return "";
    }

    /**
     * 向指定 URL 发送POST方法的请求
     *
     * @param url   发送请求的 URL
     * @param param 请求参数，请求参数应该是 name1=value1&name2=value2 的形式。
     * @return 所代表远程资源的响应结果
     */
    private static String sendBody(String url, String param, String method, String charset, Map<String, String> header) {
        log.debug("sendBody - {} {}", url, param);
        HttpURLConnection conn;
        try {
            URL realUrl = new URL(url);
            conn = (HttpURLConnection) realUrl.openConnection();
            conn.setRequestMethod(method);
            setRequestHeader(conn, header);
            conn.setDoOutput(true);
            conn.setDoInput(true);
            if (StringUtils.isNotBlank(param)) {
                try (BufferedOutputStream out = new BufferedOutputStream(conn.getOutputStream())) {
                    out.write(param.getBytes(StandardCharsets.UTF_8));
                    out.flush();
                }
            }
            parseHttpResponse(conn.getInputStream(), charset);
        } catch (IOException e) {
            log.debug("调用HttpUtils.sendBody ConnectException, url=" + url + ",param=" + param, e);
        }
        return "";
    }

    /**
     * GET 请求
     *
     * @param url   请求地址
     * @param param 请求参数
     */
    public static String get(String url, String param) {
        return send(url, param, "GET", null, new HashMap<>());
    }

    /**
     * GET 请求
     *
     * @param url     请求地址
     * @param param   请求参数
     * @param charset 响应结果编码
     */
    public static String get(String url, String param, String charset) {
        return send(url, param, "GET", charset, new HashMap<>());
    }

    /**
     * GET 请求
     *
     * @param url     请求地址
     * @param param   请求参数
     * @param charset 响应结果编码
     */
    public static String get(String url, String param, String charset, Map<String, String> header) {
        return send(url, param, "GET", charset, header);
    }

    /**
     * POST 请求
     *
     * @param url     请求地址
     * @param param   请求参数
     * @param charset 响应结果编码
     */
    public static String post(String url, String param, String charset) {
        return send(url, param, "POST", charset, new HashMap<>());
    }

    /**
     * POST 请求
     *
     * @param url     请求地址
     * @param param   请求参数
     * @param charset 响应结果编码
     */
    public static String post(String url, String param, String charset, Map<String, String> header) {
        return sendBody(url, param, "POST", charset, header);
    }

    /**
     * PUT 请求
     *
     * @param url     请求地址
     * @param param   请求参数
     * @param charset 响应结果编码
     */
    public static String put(String url, String param, String charset) {
        return send(url, param, "PUT", charset, new HashMap<>());
    }

    /**
     * PUT 请求
     *
     * @param url     请求地址
     * @param param   请求参数
     * @param charset 响应结果编码
     */
    public static String put(String url, String param, String charset, Map<String, String> header) {
        return sendBody(url, param, "PUT", charset, header);
    }

    /**
     * DELETE 请求
     *
     * @param url    请求地址
     * @param param  请求参数
     * @param header 请求头参数
     */
    public static String delete(String url, String param, String charset, Map<String, String> header) {
        return send(url, param, charset, "DELETE", header);
    }
}
