package com.vanvov.system.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @authoer: vanv
 * @createDate: ${DATE}
 * @description: 字典数据视图对象
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(10)
@Data
@ApiModel("字典数据视图对象")
public class SysDictDataVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 字典编码
     */
    @ExcelIgnore
    @ApiModelProperty("字典编码")
    private Long dictId;

    /**
     * 字典键值
     */
    @ApiModelProperty("字典键值")
    @FieldExecuteAttr
    @ExcelProperty("字典键值")
    private String dictValue;

    /**
     * 字典标签
     */
    @ApiModelProperty("字典标签")
    @FieldExecuteAttr
    @ExcelProperty("字典标签")
    private String dictName;

    /**
     * 字典类型
     */
    @ApiModelProperty("字典类型")
    @FieldExecuteAttr
    @ExcelProperty("字典类型")
    private String dictType;

    /**
     * 字典排序
     */
    @ApiModelProperty("字典排序")
    @FieldExecuteAttr
    @ExcelProperty("字典排序")
    private Integer dictSort;

    /**
     * 状态（0正常 1停用）
     */
    @ApiModelProperty("状态（0正常 1停用）")
    @FieldExecuteAttr
    @ExcelProperty("状态（0正常 1停用）")
    private String status;

}
