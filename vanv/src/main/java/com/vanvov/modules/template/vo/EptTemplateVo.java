package com.vanvov.modules.template.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.vanvov.common.annotation.Excel;
import com.vanvov.modules.goods.goods.vo.EptGoodsVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;


/**
 * 模板管理视图对象 mall_package
 *
 * @author vanv
 * @date 2022-03-11
 */
@Data
@ApiModel("模板管理视图对象")
public class EptTemplateVo {
	private static final long serialVersionUID = 1L;

	/** 主键Id */
	@ApiModelProperty("主键Id")
	private Long templateId;

	/** 模板Code */
	@Excel(name = "模板Code")
	@ApiModelProperty("模板Code")
	private String templateCode;
	/** 模板名称 */
	@Excel(name = "模板名称")
	@ApiModelProperty("模板名称")
	private String templateName;
	/** 价签分辨率 */
	@Excel(name = "价签分辨率")
	@ApiModelProperty("价签分辨率")
	private Long templateResolution; //String
	/** 价签颜色 */
	@Excel(name = "价签颜色")
	@ApiModelProperty("价签颜色")
	private String templateColor;
	/** 模板状态（0：未绘制，1：已绘制） */
	@Excel(name = "模板状态" , readConverterExp = "0=：未绘制，1：已绘制")
	@ApiModelProperty("模板状态（0：未绘制，1：已绘制）")
	private String templateStatus;
	/** 模板绘制数据 */
	@Excel(name = "模板绘制数据")
	@ApiModelProperty("模板绘制数据")
	private String templateData;
	@ApiModelProperty("模板预览图(base64)")
	private String preview;
	/** 模板使用数 */
	@Excel(name = "模板使用数")
	@ApiModelProperty("模板使用数")
	private Long useNum;
	
	/** 创建者 */
	@Excel(name = "创建者")
	@ApiModelProperty("创建者")
    private String createBy;

    /** 创建时间 */
	@Excel(name = "创建时间")
	@ApiModelProperty("创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 更新者 */
	@Excel(name = "更新者")
	@ApiModelProperty("更新者")
    private String updateBy;

    /** 更新时间 */
	@Excel(name = "更新时间")
	@ApiModelProperty("更新时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
	// 商品信息（列表）
	private List<EptGoodsVo> goodsVos;

	/** 缩放比例（By zsj on Sep 23，2022 Fri 16:53） */
	@Excel(name = "缩放比例")
	@ApiModelProperty("缩放比例")
	private String scale;

	/** 模板图片地址（By zsj on Sep 28，2022 Wed 9:55） */
	@Excel(name = "模板图片地址")
	@ApiModelProperty("模板图片地址")
	private String imgSrc;

	/**
	 * 采用模板的宽度（By zsj on Oct 13，2022 Thu 17:31）
	 */
	@Excel(name = "采用模板的宽度")
	@ApiModelProperty("采用模板的宽度")
	private int resolutionWidth;

	/**
	 * 采用模板的高度（By zsj on Oct 13，2022 Thu 17:31）
	 */
	@Excel(name = "采用模板的高度")
	@ApiModelProperty("采用模板的高度")
	private int resolutionHeight;

	/**
	 * 采用模板的描述（By zsj on Oct 13，2022 Thu 17:31）
	 */
	@Excel(name = "采用模板的描述")
	@ApiModelProperty("采用模板的描述")
	private String resolutionDesc;
}
