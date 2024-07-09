package com.vanvov.modules.goods.record.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.vanvov.common.converter.CustomLongConverter;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * @authoer: vanv
 * @createDate: 2024-05-30
 * @description: 变价记录视图对象
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(10)
@Data
@ApiModel("变价记录视图对象")
public class EptGoodsRecordVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelIgnore
    @ApiModelProperty("ID")
    private Long recordId;

    /**
     * 商品ID
     */
    @ExcelIgnore
    private Long goodsId;

    /**
     * 商品名称
     */
    @ApiModelProperty("商品名称")
    @FieldExecuteAttr
    @ExcelProperty("商品名称")
    private String goodsName;

    /**
     * 来源标识
     */
    @ApiModelProperty("来源标识")
    @FieldExecuteAttr(required = "来源标识不能为空")
    @ExcelProperty("来源标识")
    private String platform;

    /**
     * 原始数据
     */
    @ApiModelProperty("原始数据")
    @FieldExecuteAttr(required = "原始数据不能为空")
    @ExcelProperty("原始数据")
    private String rawData;

    /**
     * 提交数据
     */
    @ApiModelProperty("提交数据")
    @FieldExecuteAttr(required = "提交数据不能为空")
    @ExcelProperty("提交数据")
    private String postData;

    /**
     * 门店ID
     */
    @ApiModelProperty("门店ID")
    @FieldExecuteAttr
    @ExcelProperty(value = "门店ID", converter = CustomLongConverter.class)
    private Long deptId;

    /**
     * 账号
     */
    @ApiModelProperty("账号")
    @FieldExecuteAttr(required = "账号不能为空")
    @ExcelProperty("账号")
    private String username;

    /**
     * 创建者
     */
    private String createBy;

    /**
     * 创建时间
     */
    private Date createTime;

}
