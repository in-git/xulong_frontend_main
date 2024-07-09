package com.vanvov.modules.library.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * @authoer: vanv
 * @createDate: 2024-05-30
 * @description: 素材尺寸视图对象
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(10)
@Data
@ApiModel("素材尺寸视图对象")
public class EptResourceSizeVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelIgnore
    private Long sizeId;

    /**
     * 描述
     */
    @FieldExecuteAttr
    @ExcelProperty("描述")
    private String sizeDesc;

    /**
     * 宽度
     */
    @FieldExecuteAttr(required = "宽度不能为空")
    @ExcelProperty("宽度")
    private Integer width;

    /**
     * 高度
     */
    @FieldExecuteAttr(required = "高度不能为空")
    @ExcelProperty("高度")
    private Integer height;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}