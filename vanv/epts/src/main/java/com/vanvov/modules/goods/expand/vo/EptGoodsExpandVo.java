package com.vanvov.modules.goods.expand.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.vanvov.modules.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;


/**
 * @author vanv
 * @version 1.0
 * @description 商品扩展属性视图对象
 * @date 2022-12-23
 */
@EqualsAndHashCode(callSuper = false)
@Data
@ApiModel("商品扩展属性视图对象")
public class EptGoodsExpandVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long expandId;

    /**
     * 商品Id
     */
    private Long goodsId;

    /**
     * 商品字段Id
     */
    private Long fieldId;

    /**
     * 扩展字段值
     */
    private String value;

    /**
     * 扩展字段Code
     */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String fieldCode;
    /**
     * 扩展字段名称
     */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String fieldName;
    /**
     * 扩展字段状态
     */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String status;
}
