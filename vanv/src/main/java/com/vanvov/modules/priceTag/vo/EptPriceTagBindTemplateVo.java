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
@ApiModel("价签批量绑定模板")
public class EptPriceTagBindTemplateVo {

    private static final long serialVersionUID = 1L;

    @Excel(name = "模板名称")
    @ApiModelProperty("模板名称")
    private String templateName;

    @Excel(name = "商品条形码")
    @ApiModelProperty("商品条形码")
    private String goodLineCode;

    @Excel(name = "价签ID")
    @ApiModelProperty("价签ID")
    private String tagId;


}
