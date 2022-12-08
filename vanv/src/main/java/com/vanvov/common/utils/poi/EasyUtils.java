package com.vanvov.common.utils.poi;

import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/12/8 15:10
 * @description: EasyExcel 工具类
 */
@Slf4j
public class EasyUtils<T> {
    /**
     * 工作表名称
     */
    private String sheetName;

    /**
     * 样式列表
     */
    private Map<String, WriteCellStyle> styles;

    /**
     * 导入导出数据列表
     */
    private List<T> list;

    /**
     * 注解列表
     */
    private List<Object[]> fields;

    /**
     * 最大高度
     */
    private short maxHeight;
    /**
     * 统计列表
     */
    private final Map<Integer, Double> statistics = new HashMap<>();

    /**
     * 实体对象
     */
    private Class<T> clazz;

}
