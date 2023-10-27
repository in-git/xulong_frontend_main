package com.vanvov.common.enums;

import com.baomidou.mybatisplus.annotation.IEnum;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.web.service.TokenService;
import lombok.Getter;
import lombok.ToString;

import java.util.Locale;

/**
 * @authoer: HuangYongLang
 * @createDate: 2023/2/9 下午9:56
 * @description:
 */
@Getter
@ToString
public enum QueueStatus implements IEnum<String> {
    // 待下发、已下发、更新中、已更新、任务超时、已取消
    READY("0", "queue.state.ready"), SENDING("1", "queue.state.send"), UPDATING("2", "queue.state.updating"), UPDATED("3", "queue.state.updated"), TIMEOUT("4", "queue.state.timeout"), CANCEL("5", "queue.state.cancel");

    private final String value;
    @Getter
    private final String i18n;

    QueueStatus(String value, String i18n) {
        this.value = value;
        this.i18n = i18n;
    }

    @Override
    public String getValue() {
        return value;
    }

    /**
     * @param value 类型
     */
    public static String findDesc(String value) {
        if (value == null) return MessageUtils.message("queue.state.unknown");

        final Locale locale = SpringUtils.getBean(TokenService.class).getBrowseLocale();
        for (QueueStatus status : QueueStatus.values()) {
            if (status.getValue().equals(value)) return MessageUtils.message(locale, status.getI18n());
        }
        return MessageUtils.message(locale, "queue.state.unknown");
    }
}