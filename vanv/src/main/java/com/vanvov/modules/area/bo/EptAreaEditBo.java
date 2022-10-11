package com.vanvov.modules.area.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * area编辑对象 ept_area
 *
 * @author 吴文龙
 * @date 2022-10-11
 */
@Data
@ApiModel("area编辑对象")
public class EptAreaEditBo {


    /** ID */
    @ApiModelProperty("ID")
    private Long id;

    /** 区域名称 */
    @ApiModelProperty("区域名称")
    private String areaName;

    /** 区域基站数量 */
    @ApiModelProperty("区域基站数量")
    private Long areaStationCount;

    /** 区域备注 */
    @ApiModelProperty("区域备注")
    private String areaRemark;
}
