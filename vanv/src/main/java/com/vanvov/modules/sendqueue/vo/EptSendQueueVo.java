package com.vanvov.modules.sendqueue.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.format.NumberFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.annotation.TimeZone;
import com.vanvov.modules.common.vo.PramsVo;
import com.vanvov.modules.resolution.vo.EptResolutionVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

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
@Getter
@Setter
@ToString(callSuper = true)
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
    private String tagCode;

    /**
     * 商品ID
     */
    @ApiModelProperty("商品ID")
    @FieldExecuteAttr(value = 1)
    private Long goodsId;

    /**
     * 商品名称
     */
    @ApiModelProperty("商品名称")
    private String goodsName;

    /**
     * 条形码
     */
    @ApiModelProperty("条形码")
    private String barCode;

    /**
     * 零售价
     */
    @ApiModelProperty("零售价")
    @NumberFormat("##.##")
    private BigDecimal retailPrice;

    /**
     * 基站编号
     */
    @ApiModelProperty("基站编号")
    private String stationNum;

    /**
     * 下发时间
     */
    @ApiModelProperty("下发时间")
    @TimeZone
    private Date sendTime;

    /**
     * 完成时间
     */
    @ApiModelProperty("完成时间")
    @TimeZone
    private Date doneTime;

    /**
     * 任务标识
     */
    @ApiModelProperty("任务标识")
    @FieldExecuteAttr(value = 1)
    private Integer packetSn;

    /**
     * 刷新状态(1待更新 2更新中 3已更新 4已过期)
     */
    @ApiModelProperty("刷新状态(1待更新 2更新中 3已更新 4已过期)")
    private String status;

    /**
     * 触发类型(0绑定下发 1模版更新 2商品更新 3计划任务 4解绑下发)
     */
    @ApiModelProperty("触发类型(0绑定下发 1模版更新 2商品更新 3计划任务 4解绑下发)")
    private String triggerType;

    /**
     * 重试次数
     */
    @ApiModelProperty("重试次数")
    @FieldExecuteAttr(value = 1)
    private Integer retryTimes;

    /**
     * 价签尺寸
     */
    @ApiModelProperty("价签尺寸")
    @FieldExecuteAttr(value = 1)
    private Long resolutionId;

    /**
     * 门店
     */
    @ApiModelProperty("所属门店")
    private Long deptId;

    @ApiModelProperty("状态描述")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String statusDesc;

    @ApiModelProperty("错误原因")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String err;

    @ApiModelProperty("价签尺寸信息")
    @ExcelIgnore
    @JsonIgnore
    private EptResolutionVo resolution;

    /**
     * 尺寸描述
     */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String resolutionDesc;

    public String getResolutionDesc() {
        return resolution == null ? "" : resolution.getDescription();
    }
}