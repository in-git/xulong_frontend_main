package com.vanvov.modules.priceTag.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * @author: HuangYongLang
 * @Date: 2022/12/11
 * @Description:
 * @Version: 1.0
 */
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(20)
@Setter
@Getter
@EqualsAndHashCode
public class EptPriceTagInsertVo {

    @ExcelProperty(value = "所属基站")
    private String stationNum;

    @ExcelProperty(value = "价签编码")
    private String tagCode;

    @ExcelProperty(value = "尺寸")
    private String resolution;

    @ExcelProperty(value = "颜色")
    private String color;

}
