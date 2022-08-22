package com.vanvov.modules.goods.field.bo;

import com.vanvov.common.core.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 商品字段分页查询对象 ept_goods_field
 *
 * @author vanv
 * @date 2021-10-09
 */

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("商品字段分页查询对象")
public class EptGoodsFieldQueryBo extends BaseEntity {


	/** 字段code */
	@ApiModelProperty("字段代码")
	private String fieldCode;
	/** 字段名 */
	@ApiModelProperty("字段名")
	private String fieldName;
	/** 字段状态（0正常 1停用） */
	@ApiModelProperty("字段状态（0正常 1停用）")
	private String status;

}
