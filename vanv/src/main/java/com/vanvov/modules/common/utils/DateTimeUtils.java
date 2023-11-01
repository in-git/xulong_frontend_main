package com.vanvov.modules.common.utils;

import java.text.ParseException;
import java.time.*;
import java.util.Date;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 时间处理
 * @date 2023/8/24
 */
public final class DateTimeUtils extends org.apache.commons.lang3.time.DateUtils {
    private static final String[] PARSE_PATTERNS = {"yyyy-MM-dd", "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm", "yyyy-MM", "yyyy/MM/dd", "yyyy/MM/dd HH:mm:ss", "yyyy/MM/dd HH:mm", "yyyy/MM", "yyyy.MM.dd", "yyyy.MM.dd HH:mm:ss", "yyyy.MM.dd HH:mm", "yyyy.MM"};

    /**
     * 客户端时区转服务器时区
     *
     * @param dateTime 日期时间
     * @param tZone    时区
     */
    public static LocalDateTime serverTime(LocalDateTime dateTime, ZoneId tZone) {
        return dateTime.atZone(tZone).withZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
    }

    /**
     * 服务器时区转客户端时区
     *
     * @param dateTime 日期时间
     * @param tZone    时区
     */
    public static LocalDateTime browseTime(LocalDateTime dateTime, ZoneId tZone) {
        return dateTime.atZone(ZoneId.systemDefault()).withZoneSameInstant(tZone).toLocalDateTime();
    }

    /**
     * @param dateTime 时间
     */
    public static Date dateTimeToDate(LocalDateTime dateTime) {
        ZoneOffset offset = OffsetDateTime.now().getOffset();
        long time = dateTime.toInstant(offset).toEpochMilli();
        return new Date(time);
    }

    /**
     * @param date 日期时间
     */
    public static LocalDateTime dateToDateTime(Date date) {
        if (date == null) date = new Date(908496001000L);

        Instant instant = Instant.ofEpochMilli(date.getTime());
        ZonedDateTime atZone = instant.atZone(ZoneId.systemDefault());
        return atZone.toLocalDateTime();
    }

    /**
     * 日期型字符串转化为日期 格式
     */
    public static Date parseDate(Object str) throws ParseException {
        if (str == null) return null;

        return parseDate(str.toString(), PARSE_PATTERNS);
    }
}