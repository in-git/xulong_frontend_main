package com.vanvov.modules.priceTag.vo;

import com.vanvov.common.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @authoer: HuangYongLang
 * @createDate:2022/11/21
 * @description:
 */

@Data
@ApiModel("价签批量新增模板")
public class EptPriceTagTemplateVo {

    private static final long serialVersionUID = 1L;

    @Excel(name = "所属基站")
    @ApiModelProperty("所属基站")
    private String stationName;

    @Excel(name = "价签ID")
    @ApiModelProperty("价签ID")
    private String tagCode;

    @Excel(name = "尺寸")
    @ApiModelProperty("尺寸")
    private String resolution;

    @Excel(name = "颜色")
    @ApiModelProperty("颜色")
    private String color;

}
