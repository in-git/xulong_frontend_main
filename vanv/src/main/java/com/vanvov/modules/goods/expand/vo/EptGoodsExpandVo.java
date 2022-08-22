package com.vanvov.modules.goods.expand.vo;

import com.vanvov.common.annotation.Excel;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * 商品扩展信息视图对象 mall_package
 *
 * @author vanv
 * @date 2021-10-18
 */
@Data
@ApiModel("商品扩展信息视图对象")
public class EptGoodsExpandVo {
	private static final long serialVersionUID = 1L;

	/** 主键 */
	@ApiModelProperty("主键")
	private Long expandId;

	/** 商品Id */
	@Excel(name = "商品Id")
	@ApiModelProperty("商品Id")
	private Long goodsId;
	/** 商品字段Id */
	@Excel(name = "商品字段Id")
	@ApiModelProperty("商品字段Id")
	private Long fieldId;
	/** 扩展字段值 */
	@Excel(name = "扩展字段值")
	@ApiModelProperty("扩展字段值")
	private String value;
	/** 扩展字段Code */
	@Excel(name = "扩展字段Code")
	@ApiModelProperty("扩展字段Code")
	private String fieldCode;
	/** 扩展字段名称 */
	@Excel(name = "扩展字段名称")
	@ApiModelProperty("扩展字段名称")
	private String fieldName;
	/** 扩展字段状态 */
	@Excel(name = "扩展字段状态")
	@ApiModelProperty("扩展字段状态")
	private String status;



}
