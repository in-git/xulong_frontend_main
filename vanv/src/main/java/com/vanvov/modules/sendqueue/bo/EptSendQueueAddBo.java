package com.vanvov.modules.sendqueue.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 下发队列添加对象 ept_send_queue
 *
 * @author vanv
 * @date 2021-10-12
 */
@Data
@ApiModel("下发队列添加对象")
public class EptSendQueueAddBo {

    /** 价签code */
    @ApiModelProperty("价签code")
    private String tagCode;
    /** 价签分辨率（尺寸） */
    @ApiModelProperty("价签分辨率（尺寸）")
    private Long tagResolution; //String
    /** 商品名称 */
    @ApiModelProperty("商品名称")
    private String goodsName;
    /** 条形码 */
    @ApiModelProperty("条形码")
    private String barCode;
    /** 零售价 */
    @ApiModelProperty("零售价")
    private BigDecimal retailPrice;
    /** 基站编号 */
    @ApiModelProperty("基站编号")
    private String stationNum;
    /** 下发时间 */
    @ApiModelProperty("下发时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date sendTime;
    /** 完成时间 */
    @ApiModelProperty("完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date doneTime;
    /** 刷新状态(1待更新 2更新中 3已更新 4已过期) */
    @ApiModelProperty("刷新状态(1待更新 2更新中 3已更新 4已过期)")
    private String status;
    /** 下发的数据 */
    @ApiModelProperty("下发的数据")
    private String sendJson;

    /**
     * 包流号
     * Added by zsj on Nov 09, 2022 Wed 16:08
     * */
    @ApiModelProperty("包流号")
    private Integer packetSn;

    /** 创建者 */
    @ApiModelProperty("创建者")
    private String createBy;
    /** 创建时间 */
    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    /** 更新者 */
    @ApiModelProperty("更新者")
    private String updateBy;
    /** 更新时间 */
    @ApiModelProperty("更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
}
