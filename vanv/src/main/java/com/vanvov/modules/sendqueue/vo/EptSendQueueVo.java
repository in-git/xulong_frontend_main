package com.vanvov.modules.sendqueue.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.vanvov.common.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;


/**
 * 下发队列视图对象 mall_package
 *
 * @author vanv
 * @date 2021-10-12
 */
@Data
@ApiModel("下发队列视图对象")
public class EptSendQueueVo {
	private static final long serialVersionUID = 1L;

	/** Id */
	@ApiModelProperty("Id")
	private Long queueId;

	/** 价签code */
	@Excel(name = "价签code")
	@ApiModelProperty("价签code")
	private String tagCode;
	/** 价签分辨率（尺寸） */
	@Excel(name = "价签分辨率（尺寸）")
    @ApiModelProperty("价签分辨率（尺寸）")
	private Long tagResolution; //String
	/** 商品名称 */
	@Excel(name = "商品名称")
	@ApiModelProperty("商品名称")
	private String goodsName;
	/** 条形码 */
	@Excel(name = "条形码")
	@ApiModelProperty("条形码")
	private String barCode;
	/** 零售价 */
	@Excel(name = "零售价")
	@ApiModelProperty("零售价")
	private BigDecimal retailPrice;
	/** 基站编号 */
	@Excel(name = "基站编号")
	@ApiModelProperty("基站编号")
	private String stationNum;
	/**
	 * 包流号
	 * Added by zsj on Nov 09, 2022 Wed 17:23
	 * */
	@Excel(name = "包流号")
	@ApiModelProperty("包流号")
	private Integer packetSn;
	/** 下发时间 */
	@Excel(name = "下发时间" , width = 30, dateFormat = "yyyy-MM-dd")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty("下发时间")
	private Date sendTime;
	/** 完成时间 */
	@Excel(name = "完成时间" , width = 30, dateFormat = "yyyy-MM-dd")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty("完成时间")
	private Date doneTime;
	/** 刷新状态(1待更新 2更新中 3已更新 4已过期) */
	@Excel(name = "刷新状态(1待更新 2更新中 3已更新 4已过期)")
	@ApiModelProperty("刷新状态(1待更新 2更新中 3已更新 4已过期)")
	private String status;

	/**
	 * 其价签的宽度（By zsj on Nov 15，2022 Tue 9:49）
	 */
	@Excel(name = "价签宽度")
	@ApiModelProperty("采用模板的宽度")
	private int resolutionWidth;

	/**
	 * 其价签的高度（By zsj on Nov 15，2022 Tue 9:50）
	 */
	@Excel(name = "价签高度")
	@ApiModelProperty("采用模板的高度")
	private int resolutionHeight;

	/**
	 * 其价签的尺寸描述（By zsj on Nov 15，2022 Tue 9:50）
	 */
	@Excel(name = "尺寸描述")
	@ApiModelProperty("采用模板的描述")
	private String resolutionDesc;
}
