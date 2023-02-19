package com.vanvov.common.filter;

import cn.hutool.core.util.StrUtil;
import org.apache.commons.io.output.StringBuilderWriter;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.jsoup.Jsoup;
import org.jsoup.safety.Whitelist;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import javax.servlet.ReadListener;
import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * XSS过滤处理
 *
 * @author vanv
 */
public class XssHttpServletRequestWrapper extends HttpServletRequestWrapper {
    public XssHttpServletRequestWrapper(HttpServletRequest request) {
        super(request);
    }

    private String[] escapeValues(@NotNull String[] values) {
        int length = values.length;
        String[] escapeValues = new String[length];
        for (int i = 0; i < length; i++) {
            // 防xss攻击和过滤前后空格
            escapeValues[i] = Jsoup.clean(values[i], Whitelist.relaxed()).trim();
        }
        return escapeValues;
    }

    @Override
    public String[] getParameterValues(String name) {
        String[] values = super.getParameterValues(name);
        return values == null ? super.getParameterValues(name) : escapeValues(values);
    }

    @Override
    public ServletInputStream getInputStream() throws IOException {
        // 非json类型，直接返回
        if (!isJsonRequest()) {
            return super.getInputStream();
        }
        try (InputStreamReader in = new InputStreamReader(super.getInputStream(), StandardCharsets.UTF_8); StringBuilderWriter writer = new StringBuilderWriter()) {
            char[] chars = new char[2048];
            int len;
            while ((len = in.read(chars)) != -1) {
                writer.write(chars, 0, len);
            }
            String string = writer.getBuilder().toString();
            if (StringUtils.isBlank(string)) return super.getInputStream();

            String json = Jsoup.clean(string, Whitelist.relaxed()).trim();
            final ByteArrayInputStream bis = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

            return new ServletInputStream() {
                @Override
                public boolean isFinished() {
                    return true;
                }

                @Override
                public boolean isReady() {
                    return true;
                }

                @Override
                public void setReadListener(ReadListener readListener) {
                }

                @Override
                public int read() {
                    return bis.read();
                }
            };
        }
    }

    /**
     * 是否是Json请求
     */
    public boolean isJsonRequest() {
        String header = super.getHeader(HttpHeaders.CONTENT_TYPE);
        return StrUtil.startWithIgnoreCase(header, MediaType.APPLICATION_JSON_VALUE);
    }
}
