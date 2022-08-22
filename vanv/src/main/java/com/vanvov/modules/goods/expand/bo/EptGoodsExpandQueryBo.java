package com.vanvov.modules.goods.expand.bo;

import com.vanvov.common.core.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 商品扩展信息分页查询对象 ept_goods_expand
 *
 * @author vanv
 * @date 2021-10-18
 */

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("商品扩展信息分页查询对象")
public class EptGoodsExpandQueryBo extends BaseEntity {


	/** 商品Id */
	@ApiModelProperty("商品Id")
	private Long goodsId;
	/** 商品字段Id */
	@ApiModelProperty("商品字段Id")
	private Long fieldId;
	/** 扩展字段值 */
	@ApiModelProperty("扩展字段值")
	private String value;

}
