package com.vanvov.modules.light.vo;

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
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @authoer: vanv
 * @createDate: ${DATE}
 * @description: 闪灯记录视图对象
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(10)
@Data
@ApiModel("闪灯记录视图对象")
public class EptQueueLightVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelIgnore
    private Long queueId;

    /**
     * 编码
     */
    @FieldExecuteAttr(required = "编码不能为空")
    @ExcelProperty("编码")
    private String tagCode;

    /**
     * 基站编号
     */
    @FieldExecuteAttr
    @ExcelProperty("基站编号")
    private String stationNum;

    /**
     * 闪灯次数
     */
    @FieldExecuteAttr
    @ExcelProperty("闪灯次数")
    @ContentStyle(dataFormat = 2)
    private BigDecimal lightTimes;

    /**
     * 下发时间
     */
    @FieldExecuteAttr
    @ExcelProperty(value = "下发时间", converter = CustomDateConverter.class)
    private Date sendTime;

    /**
     * 完成时间
     */
    @FieldExecuteAttr
    @ExcelProperty(value = "完成时间", converter = CustomDateConverter.class)
    private Date doneTime;

    /**
     * 重试次数
     */
    @FieldExecuteAttr
    @ExcelProperty("重试次数")
    @ContentStyle(dataFormat = 2)
    private BigDecimal retryTimes;

    /**
     * 刷新状态(1指令待发送 2指令发送中 3指令已完成 4指令已超时)
     */
    @FieldExecuteAttr
    @ExcelProperty("刷新状态(1指令待发送 2指令发送中 3指令已完成 4指令已超时)")
    private String status;

    /**
     * 门店ID
     */
    @FieldExecuteAttr
    @ExcelProperty(value = "门店ID", converter = CustomLongConverter.class)
    private Long deptId;
}