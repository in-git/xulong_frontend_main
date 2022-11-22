package com.vanvov.modules.sendqueue.bo;

import com.vanvov.common.core.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 下发队列分页查询对象 ept_send_queue
 *
 * @author vanv
 * @date 2021-10-12
 */

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("下发队列分页查询对象")
public class EptSendQueueQueryBo extends BaseEntity {

	/** 价签code */
	@ApiModelProperty("价签code")
	private String tagCode;
	/** 刷新状态(1待更新 2更新中 3已更新 4已过期) */
	@ApiModelProperty("刷新状态(1待更新 2更新中 3已更新 4已过期)")
	private String status;

	/**
	 * 包流号
	 * Added by zsj on Nov 09, 2022 Wed 16:08
	 * */
	@ApiModelProperty("包流号")
	private Integer packetSn;
}
