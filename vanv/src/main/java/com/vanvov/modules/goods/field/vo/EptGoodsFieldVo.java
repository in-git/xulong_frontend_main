package com.vanvov.modules.goods.field.vo;

import com.vanvov.common.annotation.Excel;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * 商品字段视图对象 mall_package
 *
 * @author vanv
 * @date 2021-10-09
 */
@Data
@ApiModel("商品字段视图对象")
public class EptGoodsFieldVo {
	private static final long serialVersionUID = 1L;

	/** Id */
	@ApiModelProperty("Id")
	private Long fieldId;

	/** 字段code */
	@Excel(name = "字段code")
	@ApiModelProperty("字段code")
	private String fieldCode;
	/** 字段名 */
	@Excel(name = "字段名")
	@ApiModelProperty("字段名")
	private String fieldName;
	/** 帐号状态（0正常 1停用） */
	@Excel(name = "帐号状态" , readConverterExp = "0=正常,1=停用")
	@ApiModelProperty("帐号状态（0正常 1停用）")
	private String status;
	/** 可删除（N代表不可删 Y代表可删） */
	@Excel(name = "可删除" , readConverterExp = "N=代表不可删,Y=代表可删")
	@ApiModelProperty("可删除（N代表不可删 Y代表可删）")
	private String isDel;
	/** 备注 */
	@Excel(name = "备注")
	@ApiModelProperty("备注")
	private String remark;

}
