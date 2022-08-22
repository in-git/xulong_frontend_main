package com.vanvov.modules.goods.field.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;
import javax.validation.constraints.*;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 商品字段编辑对象 ept_goods_field
 *
 * @author vanv
 * @date 2021-10-09
 */
@Data
@ApiModel("商品字段编辑对象")
public class EptGoodsFieldEditBo {


    /** Id */
    @ApiModelProperty("Id")
    private Long fieldId;

    /** 字段code */
    @ApiModelProperty("字段code")
    private String fieldCode;

    /** 字段名 */
    @ApiModelProperty("字段名")
    private String fieldName;

    /** 备注 */
    @ApiModelProperty("备注")
    private String remark;
}
