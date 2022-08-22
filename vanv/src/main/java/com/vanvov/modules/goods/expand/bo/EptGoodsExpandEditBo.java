package com.vanvov.modules.goods.expand.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;
import javax.validation.constraints.*;


/**
 * 商品扩展信息编辑对象 ept_goods_expand
 *
 * @author vanv
 * @date 2021-10-18
 */
@Data
@ApiModel("商品扩展信息编辑对象")
public class EptGoodsExpandEditBo {


    /** 主键 */
    @ApiModelProperty("主键")
    private Long expandId;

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
