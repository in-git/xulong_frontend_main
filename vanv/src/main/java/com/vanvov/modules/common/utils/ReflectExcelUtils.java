package com.vanvov.modules.common.utils;

import com.alibaba.excel.annotation.ExcelProperty;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.EasyRewrite;
import com.vanvov.modules.common.annotation.I18n;
import com.vanvov.modules.common.annotation.ResourceURL;
import com.vanvov.modules.common.annotation.TimeZone;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import lombok.SneakyThrows;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/10/18
 */
@SuppressWarnings({"unchecked"})
public final class ReflectExcelUtils {
    @SneakyThrows
    public static <T> Class<T> reflectField(Class<T> tClass) {
        final Locale locale = SpringUtils.getBean(TokenService.class).getBrowseLocale();
        for (Field field : tClass.getDeclaredFields()) {
            if (field.isAnnotationPresent(ExcelProperty.class) && field.isAnnotationPresent(I18n.class)) {
                ExcelProperty property = field.getAnnotation(ExcelProperty.class);
                // 代理处理器
                InvocationHandler invocationHandler = Proxy.getInvocationHandler(property);
                // 私有 memberValues 属性
                Field f = invocationHandler.getClass().getDeclaredField("memberValues");
                f.setAccessible(true);
                I18n i18n = field.getAnnotation(I18n.class);
                // 获取实例的属性map
                Map<String, Object> memberValues = (Map<String, Object>) f.get(invocationHandler);
                memberValues.put("value", new String[]{MessageUtils.message(locale, i18n.value())});
            }
        }
        return tClass;
    }

    @SneakyThrows
    public static <T> void makeFieldValue(Class<T> tClass, List<T> list) {
        if (list == null) return;
        final String baseUrl = VanvConfig.getHttpPre();
        // 时区
        String timeZone = ServletUtils.getRequest().getHeader("Timezone");
        ZoneId zoneId = Optional.ofNullable(timeZone).filter(t -> ZoneId.getAvailableZoneIds().contains(t)).map(ZoneId::of).orElse(ZoneId.systemDefault());

        List<Field> resource = new ArrayList<>();
        List<Field> timezone = new ArrayList<>();
        List<Field> transform = new ArrayList<>();

        for (Field field : tClass.getDeclaredFields()) {
            if (field.isAnnotationPresent(ResourceURL.class)) {
                resource.add(field);
            } else if (field.isAnnotationPresent(TimeZone.class)) {
                timezone.add(field);
            } else if (field.isAnnotationPresent(EasyRewrite.class)) {
                transform.add(field);
            }
        }

        final Locale locale = SpringUtils.getBean(TokenService.class).getBrowseLocale();
        for (T t : list) {
            for (Field field : resource) {
                field.setAccessible(true);
                String string = (String) field.get(t);
                if (string == null) continue;
                if (string.isEmpty() || "#".equals(string)) {
                    field.set(t, null);
                } else {
                    field.set(t, StrUtils.preUrlReplace(baseUrl, string));
                }
            }
            for (Field field : timezone) {
                field.setAccessible(true);
                if (null == field.get(t)) continue;
                LocalDateTime dateTime = DateTimeUtils.dateToDateTime((Date) field.get(t));
                LocalDateTime time = DateTimeUtils.browseTime(dateTime, zoneId);
                field.set(t, DateTimeUtils.dateTimeToDate(time));
            }
            for (Field field : transform) {
                field.setAccessible(true);
                Object value = field.get(t);
                if (null == value) continue;
                String tValue = field.getAnnotation(EasyRewrite.class).value();
                if ("soc".equals(tValue)) {
                    IEptPriceTagService tagService = SpringUtils.getBean(IEptPriceTagService.class);
                    field.set(t, tagService.computeSoc((Integer) value, 0L));
                } else if ("color".equals(tValue)) {
                    if ("黑白".equals(value) || "0".equals(value)) {
                        field.set(t, MessageUtils.message(locale, "poi.transform.bw"));
                    } else if ("黑白红".equals(value) || "1".equals(value)) {
                        field.set(t, MessageUtils.message(locale, "poi.transform.bwr"));
                    } else if ("黑白黄".equals(value) || "2".equals(value)) {
                        field.set(t, MessageUtils.message(locale, "poi.transform.bwy"));
                    } else if ("黑白红黄".equals(value) || "3".equals(value)) {
                        field.set(t, MessageUtils.message(locale, "poi.transform.bwry"));
                    }
                } else if ("mode".equals(tValue)) {
                    if ("0".equals(value)) {
                        field.set(t, MessageUtils.message(locale, "poi.transform.auto"));
                    } else if ("1".equals(value)) {
                        field.set(t, MessageUtils.message(locale, "poi.transform.manual"));
                    }
                } else if ("share".equals(tValue) || "major".equals(tValue)) {
                    if ("0".equals(value)) {
                        field.set(t, MessageUtils.message(locale, "poi.cell.yes"));
                    } else {
                        field.set(t, MessageUtils.message(locale, "poi.cell.no"));
                    }
                }
            }
        }
    }
}