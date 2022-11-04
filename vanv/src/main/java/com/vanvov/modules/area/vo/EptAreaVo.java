package com.vanvov.modules.area.vo;

import com.vanvov.common.annotation.Excel;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * area视图对象 mall_package
 *
 * @author zsj
 * @date 2022-11-04
 */
@Data
@ApiModel("area视图对象")
public class EptAreaVo {
	private static final long serialVersionUID = 1L;

	/** 主键 */
	@ApiModelProperty("主键")
	private Long areaId;

	/** 主键 */
	@Excel(name = "主键")
	@ApiModelProperty("主键")
	private Long areaId;
	/** 区域名称 */
	@Excel(name = "区域名称")
	@ApiModelProperty("区域名称")
	private String areaName;
	/** 基站标识 */
	@Excel(name = "基站标识")
	@ApiModelProperty("基站标识")
	private Long areaStation;
	/** 价签标识 */
	@Excel(name = "价签标识")
	@ApiModelProperty("价签标识")
	private Long areaPricetag;
	/** 备注 */
	@Excel(name = "备注")
	@ApiModelProperty("备注")
	private String memo;
	/** 创建时间 */
	@Excel(name = "创建时间" , width = 30, dateFormat = "yyyy-MM-dd")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty("创建时间")
	private Date createTime;
	/** 更新时间 */
	@Excel(name = "更新时间" , width = 30, dateFormat = "yyyy-MM-dd")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty("更新时间")
	private Date updateTime;

}
