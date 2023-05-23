package com.vanvov.common.utils;

import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.manager.StartManager;
import org.springframework.context.MessageSource;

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
        MessageSource messageSource = SpringUtils.getBean(MessageSource.class);
        return messageSource.getMessage(code, args, StartManager.LOCALE);
    }
}
