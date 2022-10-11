package com.vanvov.modules.area.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.vanvov.common.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;


/**
 * area视图对象 mall_package
 *
 * @author 吴文龙
 * @date 2022-10-11
 */
@Data
@ApiModel("area视图对象")
public class EptAreaVo {
	private static final long serialVersionUID = 1L;



	/** ID */
	@Excel(name = "ID")
	@ApiModelProperty("ID")
	private Long id;
	/** 区域名称 */
	@Excel(name = "区域名称")
	@ApiModelProperty("区域名称")
	private String areaName;
	/** 区域基站数量 */
	@Excel(name = "区域基站数量")
	@ApiModelProperty("区域基站数量")
	private Long areaStationCount;
	/** 区域备注 */
	@Excel(name = "区域备注")
	@ApiModelProperty("区域备注")
	private String areaRemark;
	/** 区域价签数量 */
	@Excel(name = "区域价签数量")
	@ApiModelProperty("区域价签数量")
	private Long areaTagEquipmentCount;
	/** 区域商品数量 */
	@Excel(name = "区域商品数量")
	@ApiModelProperty("区域商品数量")
	private Long areaGoodsCount;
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
