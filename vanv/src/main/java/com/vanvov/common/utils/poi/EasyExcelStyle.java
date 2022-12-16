package com.vanvov.common.utils.poi;

import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import org.apache.poi.ss.usermodel.*;

import java.util.HashMap;
import java.util.Map;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/12/8 15:10
 * @description: EasyExcel 工具类
 */
public final class EasyExcelStyle {
    /**
     * 样式
     */
    private final Map<String, WriteCellStyle> styles = new HashMap<>();

    private static volatile EasyExcelStyle instance = null;

    private EasyExcelStyle() {
        // 单元格样式
        WriteCellStyle style = new WriteCellStyle();
        style.setHorizontalAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderRight(BorderStyle.THIN);
        style.setRightBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());
        style.setBorderLeft(BorderStyle.THIN);
        style.setLeftBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());
        style.setBorderTop(BorderStyle.THIN);
        style.setTopBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());
        style.setBorderBottom(BorderStyle.THIN);
        style.setBottomBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());
        // 设置字体
        WriteFont dataFont = new WriteFont();
        dataFont.setFontName("Arial");
        dataFont.setFontHeightInPoints((short) 10);
        style.setWriteFont(dataFont);
        styles.put("data", style);

        style = new WriteCellStyle();
        // 拷贝样式
        WriteCellStyle.merge(styles.get("data"), style);
        style.setFillForegroundColor(IndexedColors.GREY_50_PERCENT.getIndex());
        style.setFillPatternType(FillPatternType.SOLID_FOREGROUND);

        WriteFont headerFont = new WriteFont();
        // 拷贝字体
        WriteFont.merge(dataFont, headerFont);
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        style.setWriteFont(headerFont);
        styles.put("header", style);
        // 居左
        style = new WriteCellStyle();
        WriteCellStyle.merge(styles.get("data"), style);
        style.setHorizontalAlignment(HorizontalAlignment.LEFT);
        styles.put("data1", style);

        // 居右
        style = new WriteCellStyle();
        WriteCellStyle.merge(styles.get("data"), style);
        style.setHorizontalAlignment(HorizontalAlignment.RIGHT);
        styles.put("data2", style);
    }

    /**
     * @return 获取样式
     */
    public static Map<String, WriteCellStyle> getStyles() {

        if (instance == null) {
            synchronized (EasyExcelStyle.class) {
                if (instance == null) {
                    instance = new EasyExcelStyle();
                }
            }
        }
        return instance.styles;

    }
}
