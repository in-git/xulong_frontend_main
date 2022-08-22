package com.vanvov.modules.priceTag.vo;

import com.vanvov.common.annotation.Excel;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 价签管理视图对象 mall_package
 *
 * @author vanv
 * @date 2021-10-12
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("价签管理视图对象")
public class EptPriceTagImportVo {
	private static final long serialVersionUID = 1L;

	/** 价签code */
	@Excel(name = "价签code")
	@ApiModelProperty("价签code")
	private String tagCode;
	
	/** 价签分辨率 */
	@Excel(name = "价签分辨率（尺寸）", dictType = "tag_resolution", combo = {"0"})
	@ApiModelProperty("价签分辨率（尺寸）")
	private String tagResolution;
	
	/** 价签颜色 */
	@Excel(name = "价签颜色", dictType = "tag_color", combo = {"0"})
	@ApiModelProperty("价签颜色")
	private String tagColor;

}
