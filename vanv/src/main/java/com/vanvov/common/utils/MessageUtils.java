package com.vanvov.common.utils;

import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.web.service.TokenService;
import org.springframework.context.MessageSource;

import java.util.Locale;

/**
 * 获取i18n资源文件
 *
 * @author vanv
 */
public class MessageUtils {
    /**
     * 指定语言输出国际化
     *
     * @param locale 国家
     * @param i18n   消息名
     * @param args   参数
     */
    public static String message(Locale locale, String i18n, Object... args) {
        MessageSource source = SpringUtils.getBean(MessageSource.class);
        return source.getMessage(i18n, args, locale);
    }

    /**
     * 根据消息键和参数 获取消息 委托给spring messageSource
     *
     * @param i18n 消息名
     * @param args 参数
     * @return 获取国际化翻译值
     */
    public static String message(String i18n, Object... args) {
        TokenService tokenService = SpringUtils.getBean(TokenService.class);
        return message(tokenService.getBrowseLocale(), i18n, args);
    }
}