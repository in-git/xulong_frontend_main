package com.vanvov.modules.resolution.bo;

import com.vanvov.common.core.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * resolution分页查询对象 ept_resolution
 *
 * @author 文龙
 * @date 2022-10-11
 */

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("resolution分页查询对象")
public class EptResolutionQueryBo extends BaseEntity {


	/** 宽度 */
	@ApiModelProperty("宽度")
	private Integer width;
	/** 高度 */
	@ApiModelProperty("高度")
	private Integer height;
	/** 尺寸描述 */
	@ApiModelProperty("尺寸描述")
	private String description;
	/** 价签DPI */
	@ApiModelProperty("价签DPI")
	private Long dpi;
	/** 缩放尺寸 */
	@ApiModelProperty("缩放尺寸")
	private String scale;

}
