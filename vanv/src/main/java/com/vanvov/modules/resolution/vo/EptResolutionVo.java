package com.vanvov.modules.resolution.vo;

import com.vanvov.common.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * resolution视图对象 mall_package
 *
 * @author 文龙
 * @date 2022-10-14
 */
@Data
@ApiModel("resolution视图对象")
public class EptResolutionVo {
	private static final long serialVersionUID = 1L;

	/** 主键 */
	@ApiModelProperty("主键")
	private Long resolutionId;

	/** 宽度 */
	@Excel(name = "宽度")
	@ApiModelProperty("宽度")
	private Integer width;
	/** 高度 */
	@Excel(name = "高度")
	@ApiModelProperty("高度")
	private Integer height;
	/** 尺寸描述 */
	@Excel(name = "尺寸描述")
	@ApiModelProperty("尺寸描述")
	private String description;
	/** 价签DPI */
	@Excel(name = "价签DPI")
	@ApiModelProperty("价签DPI")
	private Long dpi;
	/** 缩放尺寸 */
	@Excel(name = "缩放尺寸")
	@ApiModelProperty("缩放尺寸")
	private String scale;
	/** 是否需要翻转（0：无须；1：需要） */
	@Excel(name = "是否需要翻转" , readConverterExp = "0=：无须；1：需要")
	@ApiModelProperty("是否需要翻转（0：无须；1：需要）")
	private Integer toRotate;

}
