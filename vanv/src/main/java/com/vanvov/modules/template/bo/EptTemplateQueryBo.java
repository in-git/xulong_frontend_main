package com.vanvov.modules.template.bo;

import com.vanvov.common.core.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 模板管理分页查询对象 ept_template
 *
 * @author vanv
 * @date 2022-03-11
 */

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("模板管理分页查询对象")
public class EptTemplateQueryBo extends BaseEntity {


	/** 模板名称或模板code */
	@ApiModelProperty("模板名称或模板code")
	private String templateName;
	/** 价签分辨率 */
	@ApiModelProperty("价签分辨率")
	private String templateResolution;
	/** 价签颜色 */
	@ApiModelProperty("价签颜色")
	private String templateColor;
	/** 模板状态（0：未绘制，1：已绘制） */
	@ApiModelProperty("模板状态（0：未绘制，1：已绘制）")
	private String templateStatus;
	/** 模板绘制数据 */
	@ApiModelProperty("模板绘制数据")
	private String templateData;

}
