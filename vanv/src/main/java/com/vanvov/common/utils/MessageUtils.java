package com.vanvov.common.utils;

import com.vanvov.common.core.domain.model.LoginUser;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.web.service.TokenService;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.Locale;
import java.util.Optional;

/**
 * 获取i18n资源文件
 *
 * @author vanv
 */
public class MessageUtils {
    /**
     * 根据消息键和参数 获取消息 委托给spring messageSource
     *
     * @param code 消息键
     * @param args 参数
     * @return 获取国际化翻译值
     */
    public static String message(String code, Object... args) {
        LoginUser loginUser = SpringUtils.getBean(TokenService.class).getLoginUser(ServletUtils.getRequest());

        MessageSource source = SpringUtils.getBean(MessageSource.class);
        if (loginUser != null) {
            String lang = Optional.ofNullable(loginUser.getUser().getLang()).orElse("en");
            if ("en".equals(lang)) {
                return source.getMessage(code, args, Locale.US);
            }
            if ("zh".equals(lang)) {
                return source.getMessage(code, args, Locale.CHINA);
            }
        }
        return source.getMessage(code, args, LocaleContextHolder.getLocale());
    }
}
