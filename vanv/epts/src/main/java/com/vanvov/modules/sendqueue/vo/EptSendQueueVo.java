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
    private Long queueId;

    /**
     * 价签code
     */
    @FieldExecuteAttr(value = 1)
    private String tagCode;

    /**
     * 商品ID
     */
    @FieldExecuteAttr(value = 1)
    private Long goodsId;

    /**
     * 商品名称
     */
    @FieldExecuteAttr(value = 1)
    private String goodsName;

    /**
     * 条形码
     */
    @FieldExecuteAttr(value = 1)
    private String barCode;

    /**
     * 零售价
     */
    @FieldExecuteAttr(value = 1)
    @NumberFormat("##.##")
    private BigDecimal retailPrice;

    /**
     * 基站编号
     */
    @FieldExecuteAttr(value = 1)
    private String stationNum;

    /**
     * 下发时间
     */
    @FieldExecuteAttr(value = 1)
    @TimeZone
    private Date sendTime;

    /**
     * 完成时间
     */
    @FieldExecuteAttr(value = 1)
    @TimeZone
    private Date doneTime;

    /**
     * 任务标识
     */
    @FieldExecuteAttr(value = 1)
    private Integer packetSn;

    /**
     * 刷新状态(1待更新 2更新中 3已更新 4已过期)
     */
    @FieldExecuteAttr(value = 1)
    private String status;

    /**
     * 下发类型(0绑定下发 1模版更新 2商品更新 3计划任务 4解绑下发)
     */
    @FieldExecuteAttr(value = 1)
    private String triggerType;

    /**
     * 重试次数
     */
    @FieldExecuteAttr(value = 1)
    private Integer retryTimes;

    /**
     * 次数
     */
    @FieldExecuteAttr(value = 1)
    private Integer times;

    /**
     * 下发批次
     */
    @FieldExecuteAttr(value = 1)
    private String batchName;

    /**
     * 队列类型（0推送 1下拉 2升级 3闪灯）
     */
    @FieldExecuteAttr(value = 1)
    private String type;

    /**
     * 价签尺寸
     */
    @FieldExecuteAttr(value = 1)
    private Long resolutionId;

    /**
     * 门店
     */
    @FieldExecuteAttr(value = 1)
    private Long deptId;


    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String err;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String errDesc;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String statusDesc;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String triggerDesc;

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