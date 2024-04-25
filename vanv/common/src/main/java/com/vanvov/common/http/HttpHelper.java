package com.vanvov.common.http;

import lombok.extern.slf4j.Slf4j;

import javax.servlet.ServletInputStream;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.Charset;
import java.time.Duration;
import java.util.Map;
import java.util.function.Function;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/3/21
 */
@Slf4j
public final class HttpHelper {
    /**
     * @param stream 输入流
     * @param <T>    回调
     */
    public static <T> T stream2byte(ServletInputStream stream, Function<byte[], T> func) {
        try (BufferedInputStream input = new BufferedInputStream(stream); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            int length;
            byte[] bytes = new byte[2048];
            while ((length = input.read(bytes)) != -1) {
                output.write(bytes, 0, length);
            }
            return func.apply(output.toByteArray());
        } catch (IOException e) {
            log.error("HttpHelper stream to bytes error!");
            return func.apply(new byte[0]);
        }
    }

    private static HttpRequest.Builder builder(String uri, Map<String, String> header) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .timeout(Duration.ofMillis(15 * 1000L))
                .header("accept", "*/*")
                .header("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1;SV1)")
                .header("Accept-Charset", "utf-8")
                .header("contentType", "utf-8");

        if (header != null) {
            for (Map.Entry<String, String> entry : header.entrySet()) {
                builder.header(entry.getKey(), entry.getValue());
            }
        }
        return builder;
    }

    /**
     * @param uri     请求地址
     * @param method  请求方法
     * @param param   请求参数
     * @param charset 编码
     * @param func    回调
     */
    private static <T> T send(String uri, String method, String param, Charset charset, Map<String, String> header, Function<String, T> func) {
        HttpRequest.Builder builder = builder(uri, header).method(method, (param == null || param.isEmpty()) ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(param));
        HttpResponse<String> response;
        try {
            response = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
                    .followRedirects(HttpClient.Redirect.NEVER)
                    .connectTimeout(Duration.ofMillis(15 * 1000L))
                    .build()
                    .send(builder.build(), HttpResponse.BodyHandlers.ofString(charset));
        } catch (IOException | InterruptedException e) {
            log.debug("Http ConnectException, url=" + uri + ",param=" + param, e);
            throw new RuntimeException("Http ConnectException[" + uri + "]");
        }
        if (200 == response.statusCode()) return func.apply(response.body());

        throw new RuntimeException("Request failed! [" + response.statusCode() + "][" + uri + "]");
    }

    public static <T> T get(String uri, String param, Charset charset, Map<String, String> header, Function<String, T> func) {
        return send(uri, "GET", param, charset, header, func);
    }

    public static <T> T get(String uri, String param, Charset charset, Function<String, T> func) {
        return get(uri, param, charset, null, func);
    }

    public static <T> T delete(String uri, String param, Charset charset, Map<String, String> header, Function<String, T> func) {
        return send(uri, "DELETE", param, charset, header, func);
    }

    public static <T> T delete(String uri, String param, Charset charset, Function<String, T> func) {
        return delete(uri, param, charset, null, func);
    }

    public static <T> T post(String uri, String param, Charset charset, Map<String, String> header, Function<String, T> func) {
        return send(uri, "POST", param, charset, header, func);
    }

    public static <T> T put(String uri, String param, Charset charset, Map<String, String> header, Function<String, T> func) {
        return send(uri, "PUT", param, charset, header, func);
    }

    /**
     * 判断远端文件是否存在
     *
     * @param uri 文件URL
     */
    public static byte[] existFile(String uri) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .header("Range", "bytes=-100")
                .uri(URI.create(uri))
                .timeout(Duration.ofMillis(15 * 1000L)).GET();
        HttpResponse<byte[]> response;
        try {
            response = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
                    .followRedirects(HttpClient.Redirect.NEVER)
                    .connectTimeout(Duration.ofMillis(15 * 1000L))
                    .build()
                    .send(builder.build(), HttpResponse.BodyHandlers.ofByteArray());
        } catch (IOException | InterruptedException e) {
            log.debug("Http ConnectException, url=" + uri, e);
            throw new RuntimeException("Download file![" + uri + "]");
        }
        if (response.statusCode() == 206) {
            return response.body();
        }
        return new byte[0];
    }

    /**
     * 读取远端文件
     *
     * @param uri  文件URL
     * @param func 回调
     */
    public static <T> T remoteFile(String uri, Function<byte[], T> func) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .timeout(Duration.ofMillis(15 * 1000L)).GET();

        HttpResponse<byte[]> response;
        try {
            response = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).followRedirects(HttpClient.Redirect.NEVER).connectTimeout(Duration.ofMillis(10 * 1000L)).build().send(builder.build(), HttpResponse.BodyHandlers.ofByteArray());
        } catch (IOException | InterruptedException e) {
            log.debug("Http ConnectException, url=" + uri, e);
            throw new RuntimeException("Download file![" + uri + "]");
        }
        if (200 == response.statusCode()) return func.apply(response.body());

        throw new RuntimeException("Download file![" + response.statusCode() + "][" + uri + "]");
    }

}