package com.vanvov.framework.config.properties;

import com.google.code.kaptcha.text.impl.DefaultTextCreator;

import java.util.Random;

/**
 * @authoer: HuangYongLang
 * @createDate: 2023/2/18 下午6:23
 * @description:
 */
public class CaptchaTextCreator extends DefaultTextCreator {
    private final String[] STRINGS = new String[]{"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "0"};

    @Override
    public String getText() {
        Integer result;
        Random random = new Random();
        int x = random.nextInt(10);
        int y = random.nextInt(10);
        StringBuilder suChinese = new StringBuilder();
        int randomOperands = (int) Math.round(Math.random() * 2);
        if (randomOperands == 0) {
            result = x * y;
            suChinese.append(STRINGS[x]);
            suChinese.append("*");
            suChinese.append(STRINGS[y]);
        } else if (randomOperands == 1) {
            if (!(x == 0) && y % x == 0) {
                result = y / x;
                suChinese.append(STRINGS[y]);
                suChinese.append("/");
                suChinese.append(STRINGS[x]);
            } else {
                result = x + y;
                suChinese.append(STRINGS[x]);
                suChinese.append("+");
                suChinese.append(STRINGS[y]);
            }
        } else if (randomOperands == 2) {
            if (x >= y) {
                result = x - y;
                suChinese.append(STRINGS[x]);
                suChinese.append("-");
                suChinese.append(STRINGS[y]);
            } else {
                result = y - x;
                suChinese.append(STRINGS[y]);
                suChinese.append("-");
                suChinese.append(STRINGS[x]);
            }
        } else {
            result = x + y;
            suChinese.append(STRINGS[x]);
            suChinese.append("+");
            suChinese.append(STRINGS[y]);
        }
        suChinese.append("=?@").append(result);
        return suChinese.toString();
    }
}
