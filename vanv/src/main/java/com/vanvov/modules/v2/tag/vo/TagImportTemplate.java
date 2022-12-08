package com.vanvov.modules.v2.tag.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.vanvov.common.annotation.Excel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/12/8 14:25
 * @description: 价签导入
 */
@Setter
@Getter
@EqualsAndHashCode
public class TagImportTemplate {

    @Excel
    @ExcelProperty(value = "所属基站")
    private String stationName;

    @Excel
    @ExcelProperty(value = "价签编码")
    private String tagCode;

    @Excel
    @ExcelProperty(value = "尺寸")
    private String resolution;

    @Excel
    @ExcelProperty(value = "颜色")
    private String color;

}
