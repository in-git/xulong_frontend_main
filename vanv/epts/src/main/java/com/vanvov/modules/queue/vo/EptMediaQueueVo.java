package com.vanvov.modules.queue.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.vanvov.common.converter.CustomDateConverter;
import com.vanvov.common.converter.CustomLongConverter;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @authoer: vanv
 * @createDate: ${DATE}
 * @description: LCD下发记录视图对象
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(10)
@Data
@ApiModel("LCD下发记录视图对象")
public class EptMediaQueueVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelIgnore
    @ApiModelProperty("ID")
    private Long queueId;

    /**
     * 编码
     */
    @ApiModelProperty("编码")
    @FieldExecuteAttr(required = "编码不能为空")
    @ExcelProperty("编码")
    private String mediaId;

    /**
     * 分辨率
     */
    @ApiModelProperty("分辨率")
    @FieldExecuteAttr(required = "分辨率不能为空")
    @ExcelProperty(value = "分辨率", converter = CustomLongConverter.class)
    private Long resolutionId;

    /**
     * 商品id
     */
    @ApiModelProperty("商品id")
    @FieldExecuteAttr
    @ExcelProperty(value = "商品id", converter = CustomLongConverter.class)
    private Long goodsId;

    /**
     * 商品名称
     */
    @ApiModelProperty("商品名称")
    @FieldExecuteAttr
    @ExcelProperty("商品名称")
    private String goodsName;

    /**
     * 条形码
     */
    @ApiModelProperty("条形码")
    @FieldExecuteAttr
    @ExcelProperty("条形码")
    private String barCode;

    /**
     * 零售价
     */
    @ApiModelProperty("零售价")
    @FieldExecuteAttr
    @ExcelProperty("零售价")
    @ContentStyle(dataFormat = 2)
    private BigDecimal retailPrice;

    /**
     * 会员价
     */
    @ApiModelProperty("会员价")
    @FieldExecuteAttr
    @ExcelProperty("会员价")
    @ContentStyle(dataFormat = 2)
    private BigDecimal memberPrice;

    /**
     * 促销价
     */
    @ApiModelProperty("促销价")
    @FieldExecuteAttr
    @ExcelProperty("促销价")
    @ContentStyle(dataFormat = 2)
    private BigDecimal salePrice;

    /**
     * 下发时间
     */
    @ApiModelProperty("下发时间")
    @FieldExecuteAttr
    @ExcelProperty(value = "下发时间", converter = CustomDateConverter.class)
    private Date sendTime;

    /**
     * 完成时间
     */
    @ApiModelProperty("完成时间")
    @FieldExecuteAttr
    @ExcelProperty(value = "完成时间", converter = CustomDateConverter.class)
    private Date doneTime;

    /**
     * 重试次数
     */
    @ApiModelProperty("重试次数")
    @FieldExecuteAttr
    @ExcelProperty("重试次数")
    @ContentStyle(dataFormat = 2)
    private BigDecimal retryTimes;

    /**
     * 刷新状态(1更新中 2已完成 4已超时)
     */
    @ApiModelProperty("刷新状态(1更新中 2已完成 4已超时)")
    @FieldExecuteAttr
    @ExcelProperty("刷新状态(1更新中 2已完成 4已超时)")
    private String status;

    /**
     * 触发类型(0绑定下发 1模版更新 2商品更新 3计划任务 4解绑下发)
     */
    @ApiModelProperty("触发类型(0绑定下发 1模版更新 2商品更新 3计划任务 4解绑下发)")
    @FieldExecuteAttr
    @ExcelProperty("触发类型(0绑定下发 1模版更新 2商品更新 3计划任务 4解绑下发)")
    private String triggerType;

    /**
     * 数据版本
     */
    @ApiModelProperty("数据版本")
    @FieldExecuteAttr(1)
    @ExcelIgnore
    private Integer nLast;

    /**
     * 门店ID
     */
    @ApiModelProperty("门店ID")
    @FieldExecuteAttr
    @ExcelProperty(value = "门店ID", converter = CustomLongConverter.class)
    private Long deptId;
}