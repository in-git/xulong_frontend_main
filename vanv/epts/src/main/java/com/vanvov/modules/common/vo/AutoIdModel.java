package com.vanvov.modules.common.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/11/22
 */
@NoArgsConstructor
@Setter
@Getter
@ToString
public class AutoIdModel {
    /**
     * 价签号
     */
    @ExcelProperty("价签编码")
    @ColumnWidth(25)
    private String tagCode;
}
