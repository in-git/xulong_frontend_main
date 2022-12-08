package com.vanvov.modules.v2.tag.vo;

import com.vanvov.common.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @authoer: HuangYongLang
 * @createDate:2022/11/21
 * @description:
 */

@Data
@ApiModel("价签批量绑定模板")
public class EptPriceTagBindTemplateVo implements Serializable {

    @Excel(name = "模板名称")
    @ApiModelProperty("模板名称")
    private String templateName;

    @Excel(name = "商品条形码")
    @ApiModelProperty("商品条形码")
    private String goodLineCode;

    @Excel(name = "价签编码")
    @ApiModelProperty("价签编码")
    private String tagCode;


}
