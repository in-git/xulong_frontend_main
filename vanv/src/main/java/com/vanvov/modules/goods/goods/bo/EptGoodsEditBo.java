package com.vanvov.modules.goods.goods.bo;

import com.vanvov.modules.goods.expand.vo.EptGoodsExpandVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商品信息编辑对象 ept_goods
 *
 * @author vanv
 * @date 2021-10-09
 */
@Data
@ApiModel("商品信息编辑对象")
public class EptGoodsEditBo {


    /**
     * 商品Id
     */
    @ApiModelProperty("商品Id")
    private Long goodsId;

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

    /**
     * 促销价
     */
    @ApiModelProperty("促销价")
    private BigDecimal salePrice;

    /**
     * 二维码URL
     */
    @ApiModelProperty("二维码URL")
    private String qrcodeUrl;

    /**
     * 刷新次数
     */
    @ApiModelProperty("刷新次数")
    private Long refreshTimes;

    /**
     * 商品图片(多张用分号隔开)
     */
    @ApiModelProperty("商品图片(（base64）多张用分号隔开)")
    private String goodsPhoto;

    /**
     * 扩展信息
     */
    @ApiModelProperty("扩展信息")
    private List<EptGoodsExpandVo> expands;
}
