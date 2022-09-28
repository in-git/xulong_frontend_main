package com.vanvov.modules.priceTag.bo;

import com.vanvov.common.core.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 价签管理分页查询对象 ept_price_tag
 *
 * @author vanv
 * @date 2021-10-12
 */

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("价签管理分页查询对象")
public class EptPriceTagQueryBo extends BaseEntity {

	/** 价签code */
	@ApiModelProperty("价签code")
	private String tagCode;
	/** 价签分辨率(尺寸) */
	@ApiModelProperty("价签分辨率(尺寸)")
	private String tagResolution;
	/** 价签状态（0在线 1离线） */
	@ApiModelProperty("价签状态（0在线 1离线）")
	private String status;

	/**
	 * 价签图片地址（By zsj on Sep 28，2022 Wed 10:56）
	 */
	@ApiModelProperty("价签图片地址")
	//@TableField(value = "imgSrc")
	private String imgSrc;

	/**
	 * 剩余电量（By zsj on Sep 28，2022 Wed 10:56）
	 */
	@ApiModelProperty("剩余电量")
	private float soc;

	/**
	 * 摄氏温度（By zsj on Sep 28，2022 Wed 10:56）
	 */
	@ApiModelProperty("摄氏温度")
	private float centigrade;
}
