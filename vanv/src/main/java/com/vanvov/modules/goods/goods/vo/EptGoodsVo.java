package com.vanvov.modules.goods.goods.vo;

import com.vanvov.common.annotation.Excel;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import com.vanvov.modules.goods.expand.vo.EptGoodsExpandVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * 商品信息视图对象 mall_package
 *
 * @author vanv
 * @date 2021-10-09
 */
@Data
@ApiModel("商品信息视图对象")
public class EptGoodsVo {
	private static final long serialVersionUID = 1L;

	/** 商品Id */
	@ApiModelProperty("商品Id")
	private Long goodsId;

	/** 商品名称 */
	@Excel(name = "商品名称")
	@ApiModelProperty("商品名称")
	private String goodsName;
	/** 条形码 */
	@Excel(name = "条形码")
	@ApiModelProperty("条形码")
	private String barCode;
	/** 计价单位 */
	@Excel(name = "计价单位")
	@ApiModelProperty("计价单位")
	private String salesUnit;
	/** 零售价 */
	@Excel(name = "零售价")
	@ApiModelProperty("零售价")
	private BigDecimal retailPrice;
	/** 会员价 */
	@Excel(name = "会员价")
	@ApiModelProperty("会员价")
	private BigDecimal memberPrice;
	/** 促销价 */
	@Excel(name = "促销价")
	@ApiModelProperty("促销价")
	private BigDecimal salePrice;
	/** 二维码URL */
	@Excel(name = "二维码URL")
	@ApiModelProperty("二维码URL")
	private String qrcodeUrl;
	/** 刷新次数 */
	@Excel(name = "刷新次数")
	@ApiModelProperty("刷新次数")
	private Long refreshTimes;
	/** 商品图片(多张用分号隔开) */
	@ApiModelProperty("商品图片(多张用分号隔开)")
	private String goodsPhoto;
	/** 扩展信息（json） */
	@Excel(name = "扩展信息")
	@ApiModelProperty("扩展信息")
	private List<EptGoodsExpandVo> expands;
	/** 创建时间 */
	@Excel(name = "创建时间" , width = 30, dateFormat = "yyyy-MM-dd")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty("创建时间")
	private Date createTime;
	//价签Id
	private Long tagId;

}
