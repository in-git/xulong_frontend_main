package com.vanvov.modules.area.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * area添加对象 ept_area
 *
 * @author 吴文龙
 * @date 2022-10-11
 */
@Data
@ApiModel("area添加对象")
public class EptAreaAddBo {

    /** 区域名称 */
    @ApiModelProperty("区域名称")
    private String areaName;
    /** 区域基站数量 */
    @ApiModelProperty("区域基站数量")
    private Long areaStationCount;
    /** 区域备注 */
    @ApiModelProperty("区域备注")
    private String areaRemark;
    /** 区域价签数量 */
    @ApiModelProperty("区域价签数量")
    private Long areaTagEquipmentCount;
    /** 区域商品数量 */
    @ApiModelProperty("区域商品数量")
    private Long areaGoodsCount;
    /** 创建时间 */
    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    /** 更新时间 */
    @ApiModelProperty("更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
}
