package com.vanvov.modules.station.vo;

import com.vanvov.common.annotation.Excel;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * 基站管理视图对象 mall_package
 *
 * @author vanv
 * @date 2021-10-08
 */
@Data
@ApiModel("基站管理视图对象")
public class EptStationVo {
	private static final long serialVersionUID = 1L;

	/** Id */
	@ApiModelProperty("Id")
	private Long stationId;

	/** 基站编号 */
	@Excel(name = "基站编号")
	@ApiModelProperty("基站编号")
	private String stationNum;
	/** 基站名称 */
	@Excel(name = "基站名称")
	@ApiModelProperty("基站名称")
	private String stationName;
	/** 基站IP */
	@Excel(name = "基站IP")
	@ApiModelProperty("基站IP")
	private String stationIp;
	/** MAC地址 */
	@Excel(name = "MAC地址")
	@ApiModelProperty("MAC地址")
	private String mac;
	/** 状态（0在线 1离线） */
	@Excel(name = "状态" , readConverterExp = "0=在线,1=离线")
	@ApiModelProperty("状态（0在线 1离线）")
	private String status;
	/** 信号范围内价签 */
	@Excel(name = "信号范围内价签")
	@ApiModelProperty("信号范围内价签")
	private Integer rangeTag;
	/** 下发次数 */
	@Excel(name = "下发次数")
	@ApiModelProperty("下发次数")
	private Integer sendTimes;
	/** 创建时间 */
	@Excel(name = "创建时间" , width = 30, dateFormat = "yyyy-MM-dd")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty("创建时间")
	private Date createTime;

	private Integer retainSend;
}
