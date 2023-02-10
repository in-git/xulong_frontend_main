package com.vanvov.modules.sendqueue.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.NumberFormat;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.vanvov.common.converter.CustomDateConverter;
import com.vanvov.modules.resolution.vo.EptResolutionVo;
import com.vanvov.modules.v2.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.v2.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


/**
 * @author vanv
 * @version 1.0
 * @description 下发队列视图对象
 * @date 2022-12-23
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(25)
@Data
@ApiModel("下发队列视图对象")
public class EptSendQueueVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @ExcelIgnore
    @ApiModelProperty("Id")
    private Long queueId;

    /**
     * 价签code
     */
    @ApiModelProperty("价签code")
    @FieldExecuteAttr
    @ExcelProperty("价签code")
    private String tagCode;

    /**
     * 商品ID
     */
    @ApiModelProperty("商品ID")
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("商品ID")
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
    @NumberFormat("##.##")
    private BigDecimal retailPrice;

    /**
     * 基站编号
     */
    @ApiModelProperty("基站编号")
    @FieldExecuteAttr
    @ExcelProperty("基站编号")
    private String stationNum;

    /**
     * 下发时间
     */
    @ApiModelProperty("下发时间")
    @FieldExecuteAttr
    @ColumnWidth(30)
    @ExcelProperty(value = "下发时间", converter = CustomDateConverter.class)
    private Date sendTime;

    /**
     * 完成时间
     */
    @ApiModelProperty("完成时间")
    @FieldExecuteAttr
    @ColumnWidth(30)
    @ExcelProperty(value = "完成时间", converter = CustomDateConverter.class)
    private Date doneTime;

    /**
     * 任务标识
     */
    @ApiModelProperty("任务标识")
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("任务标识")
    private Integer packetSn;

    /**
     * 刷新状态(1待更新 2更新中 3已更新 4已过期)
     */
    @ApiModelProperty("刷新状态(1待更新 2更新中 3已更新 4已过期)")
    @FieldExecuteAttr
    @ExcelProperty("刷新状态(1待更新 2更新中 3已更新 4已过期)")
    private String status;

    /**
     * 重试次数
     */
    @ApiModelProperty("重试次数")
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("重试次数")
    private Integer retryTimes;

    /**
     * 价签尺寸
     */
    @ApiModelProperty("价签尺寸")
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("价签尺寸")
    private Long resolutionId;

    /**
     * 门店
     */
    @ApiModelProperty("所属门店")
    @ExcelProperty("所属门店")
    private Long deptId;

    /**
     * 错误原因
     */
    @ApiModelProperty("错误原因")
    @ExcelProperty("错误原因")
    private String errReason;

    @ApiModelProperty("价签尺寸信息")
    @ExcelIgnore
    @JsonIgnore
    private EptResolutionVo resolution;

    // 兼容旧方式
    /**
     * 尺寸描述
     */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String resolutionDesc;

    public String getResolutionDesc() {
        return resolution == null ? "" : resolution.getDescription();
    }
}
