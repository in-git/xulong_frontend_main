package com.vanvov.modules.station.bo;

import com.vanvov.common.core.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 基站管理分页查询对象 ept_station
 *
 * @author vanv
 * @date 2021-10-08
 */

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("基站管理分页查询对象")
public class EptStationQueryBo extends BaseEntity {


	/** 基站名称 */
	@ApiModelProperty("基站名称")
	private String stationName;
	/** 状态（0在线 1离线） */
	@ApiModelProperty("状态（0在线 1离线）")
	private String status;

}
