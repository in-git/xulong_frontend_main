package com.vanvov.modules.station.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;
import javax.validation.constraints.*;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 基站管理编辑对象 ept_station
 *
 * @author vanv
 * @date 2021-10-08
 */
@Data
@ApiModel("基站管理编辑对象")
public class EptStationEditBo {


    /** Id */
    @ApiModelProperty("Id")
    private Long stationId;

    /** 基站编号 */
    @ApiModelProperty("基站编号")
    @NotBlank(message = "基站编号不能为空")
    private String stationNum;

    /** 基站名称 */
    @ApiModelProperty("基站名称")
    @NotBlank(message = "基站名称不能为空")
    private String stationName;

    /** 基站IP */
    @ApiModelProperty("基站IP")
    private String stationIp;

    /** MAC地址 */
    @ApiModelProperty("MAC地址")
    private String mac;

    /** 更新者 */
    @ApiModelProperty("更新者")
    private String updateBy;

    /** 更新时间 */
    @ApiModelProperty("更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
}
