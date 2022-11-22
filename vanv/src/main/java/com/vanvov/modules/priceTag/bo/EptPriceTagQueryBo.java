package com.vanvov.modules.priceTag.bo;

import com.vanvov.common.core.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 价签管理分页查询对象 ept_price_tag
 *
 * @author vanv
 * @date 2021-10-12
 */

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("价签管理分页查询对象")
public class EptPriceTagQueryBo extends BaseEntity {

	/** 价签code */
	@ApiModelProperty("价签code")
	private String tagCode;
	/** 价签分辨率(尺寸) */
	@ApiModelProperty("价签分辨率（尺寸）")
	private Long tagResolution; //String
	/** 价签状态（0在线 1离线） */
	@ApiModelProperty("价签状态（0在线 1离线）")
	private String status;

	/**
	 * 价签图片地址（By zsj on Sep 28，2022 Wed 10:56）
	 */
	@ApiModelProperty("价签图片地址")
	private String imgSrc;

	/**
	 * 剩余电量（By zsj on Sep 28，2022 Wed 10:56）
	 */
	@ApiModelProperty("剩余电量")
	private float soc;

	/**
	 * 摄氏温度（By zsj on Sep 28，2022 Wed 10:56）
	 */
	@ApiModelProperty("摄氏温度")
	private float centigrade;

	/**
	 * （列表时的）排序字段（By zsj on Nov 07，2022 Mon 15:55）
	 * 前端新增需求：列表展示的时候，须有排序功能
	 * @Remark 超类已有此属性
	 */
	//@ApiModelProperty("排序字段（名称）")
	//private String orderByColumn;

	/**
	 * 价签所属基站（标识，By zsj on Nov 09，2022 Wed 9:21）
	 */
	@ApiModelProperty("所属基站")
	private Long stationId;

	/**
	 * 价签刷新次数（By zsj on Nov 11，2022 Fri 11:34）
	 */
	@ApiModelProperty("刷新次数")
	private Long refreshTimes;

	/**
	 * 所在基站连接此价签的信号强度（取值：0-100）[By zsj on Nov 16，2022 Wed 11:21]
	 */
	@ApiModelProperty("信号强度")
	private Byte rssi;

	/**
	 * 价签固件的当前版本（更新自价签心跳包）[By zsj on Nov 17，2022 Thu 15:48]
	 */
	@ApiModelProperty("价签固件的当前版本")
	private String currentFwcode;

	/**
	 * 上次请求升级到的固件版本（By zsj on Nov 17，2022 Thu 15:48）
	 */
	@ApiModelProperty("上次请求升级到的固件版本")
	private String requestedFwcode;

	/**
	 * 固件升级的结果（0：成功；1：失败）[By zsj on Nov 17，2022 Thu 15:48]
	 */
	@ApiModelProperty("固件升级的结果")
	private Integer upgradeResult;
}
