package com.vanvov.modules.area.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;
import javax.validation.constraints.*;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * area编辑对象 ept_area
 *
 * @author zsj
 * @date 2022-11-04
 */
@Data
@ApiModel("area编辑对象")
public class EptAreaEditBo {


    /** 主键 */
    @ApiModelProperty("主键")
    private Long areaId;

    /** 区域名称 */
    @ApiModelProperty("区域名称")
    private String areaName;

    /** 基站标识 */
    @ApiModelProperty("基站标识")
    private Long areaStation;

    /** 价签标识 */
    @ApiModelProperty("价签标识")
    private Long areaPricetag;

    /** 备注 */
    @ApiModelProperty("备注")
    private String memo;
}
