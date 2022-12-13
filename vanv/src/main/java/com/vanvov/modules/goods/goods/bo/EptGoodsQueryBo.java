package com.vanvov.modules.goods.goods.bo;

import com.vanvov.common.core.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 商品信息分页查询对象 ept_goods
 *
 * @author vanv
 * @date 2021-10-09
 */

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("商品信息分页查询对象")
public class EptGoodsQueryBo extends BaseEntity {


    /**
     * 商品名称
     */
    @ApiModelProperty("商品名称")
    private String goodsName;
    /**
     * 条形码
     */
    @ApiModelProperty("条形码")
    private String barCode;
    /**
     * 计价单位
     */
    @ApiModelProperty("计价单位")
    private String salesUnit;
    /**
     * 零售价
     */
    @ApiModelProperty("零售价")
    private BigDecimal retailPrice;
    /**
     * 会员价
     */
    @ApiModelProperty("会员价")
    private BigDecimal memberPrice;

}
