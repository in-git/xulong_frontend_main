package com.vanvov.modules.common.utils;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.handler.context.CellWriteHandlerContext;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.vanvov.common.utils.poi.EasyExcelStyle;
import com.vanvov.common.utils.poi.EasyTitleHandler;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Sheet;

import javax.validation.constraints.NotNull;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author: HuangYongLang
 * @Date: 2022/12/10
 * @Description: 处理表格工具类
 * @Version: 1.0
 */
public final class EasyExcelUtils {
    /**
     * @param data     导出数据
     * @param tClass   导出对象
     * @param downList 下拉选项列表
     * @return 字节流
     */
    public static <T> byte[] exportExcel(List<T> data, @NotNull Class<T> tClass, String sheetName, Map<Integer, String[]> downList) throws IOException {
        Map<String, WriteCellStyle> styles = EasyExcelStyle.getStyles();
        // 这个策略是 头是头的样式 内容是内容的样式 其他的策略可以自己实现
        HorizontalCellStyleStrategy horizontalCellStyleStrategy = new HorizontalCellStyleStrategy(styles.get("header"), styles.get("data"));
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            EasyExcel.write(out, tClass).registerWriteHandler(horizontalCellStyleStrategy).registerWriteHandler(new EasyTitleHandler(downList)).sheet(sheetName).doWrite(data);
            return out.toByteArray();
        }
    }

    /**
     * @param header 表头
     * @param data   数据
     * @return 字节流
     */
    public static <T> byte[] exportExcel(List<List<String>> header, List<List<String>> data) throws IOException {
        Map<String, WriteCellStyle> styles = EasyExcelStyle.getStyles();
        // 这个策略是 头是头的样式 内容是内容的样式 其他的策略可以自己实现
        HorizontalCellStyleStrategy horizontalCellStyleStrategy = new HorizontalCellStyleStrategy(styles.get("header"), styles.get("data"));
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            EasyExcel.write(out).registerWriteHandler(horizontalCellStyleStrategy).registerWriteHandler(new CellWriteHandler() {
                @Override
                public void afterCellDispose(CellWriteHandlerContext context) {
                    // 当前事件会在 数据设置到poi的cell里面才会回调
                    if (context.getHead()) {
                        Cell cell = context.getCell();
                        Sheet sheet = context.getWriteSheetHolder().getSheet();
                        // 设置动态列默认宽度
                        sheet.setColumnWidth(cell.getColumnIndex(), 5000);
                    }
                }
            }).head(header).sheet("Sheet").doWrite(data);
            return out.toByteArray();
        }
    }

    /**
     * 动态模板
     *
     * @param sheetName 表名
     * @param header    表头
     */
    public static byte[] exportExcel(String sheetName, List<List<String>> header, Map<Integer, String[]> downList) throws IOException {
        Map<String, WriteCellStyle> styles = EasyExcelStyle.getStyles();
        // 这个策略是 头是头的样式 内容是内容的样式 其他的策略可以自己实现
        HorizontalCellStyleStrategy horizontalCellStyleStrategy = new HorizontalCellStyleStrategy(styles.get("header"), styles.get("data"));
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            EasyExcel.write(out).registerWriteHandler(horizontalCellStyleStrategy).registerWriteHandler(new EasyTitleHandler(downList == null ? new HashMap<>() : downList)).registerWriteHandler(new CellWriteHandler() {
                @Override
                public void afterCellDispose(CellWriteHandlerContext context) {
                    // 当前事件会在 数据设置到poi的cell里面才会回调
                    if (context.getHead()) {
                        Cell cell = context.getCell();
                        Sheet sheet = context.getWriteSheetHolder().getSheet();
                        // 设置动态列默认宽度
                        sheet.setColumnWidth(cell.getColumnIndex(), 4000);
                    }
                }
            }).head(header).sheet(sheetName).doWrite(new ArrayList<>());
            return out.toByteArray();
        }
    }

    /**
     * @param bytes  数据的字节流
     * @param tClass 导入对象
     * @return list
     */
    public static <T> List<T> parseExcel(byte[] bytes, @NotNull Class<T> tClass) throws IOException {
        if (bytes == null || bytes.length == 0) return new ArrayList<>();
        try (ByteArrayInputStream in = new ByteArrayInputStream(bytes)) {
            return EasyExcel.read(in).head(tClass).sheet().doReadSync();
        }
    }

    public static List<Map<String, String>> parseExcel(byte[] bytes) throws IOException {
        if (bytes == null || bytes.length == 0) return new ArrayList<>();

        List<Map<String, String>> list = new ArrayList<>();
        final Map<Integer, String> headerList = new HashMap<>();
        try (ByteArrayInputStream in = new ByteArrayInputStream(bytes)) {
            EasyExcel.read(in).sheet(0).registerReadListener(new AnalysisEventListener<Map<Integer, String>>() {
                @Override
                public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
                    headerList.putAll(headMap);
                }

                @Override
                public void invoke(Map<Integer, String> t, AnalysisContext context) {
                    Map<String, String> obj = new HashMap<>();
                    for (Integer i : t.keySet()) {
                        String value = t.get(i);
                        obj.put(headerList.get(i), value == null ? null : value.strip());
                    }
                    list.add(obj);
                }

                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {

                }
            }).doReadSync();
        }
        return list;
    }
}
