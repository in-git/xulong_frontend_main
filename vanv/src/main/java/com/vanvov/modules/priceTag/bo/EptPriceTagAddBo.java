package com.vanvov.modules.priceTag.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;
import javax.validation.constraints.*;


import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 价签管理添加对象 ept_price_tag
 *
 * @author vanv
 * @date 2021-10-12
 */
@Data
@ApiModel("价签管理添加对象")
public class EptPriceTagAddBo {

    /** 价签code */
    @ApiModelProperty("价签code")
    @NotBlank(message = "价签code不能为空")
    private String tagCode;
    /** 价签分辨率 */
    @ApiModelProperty("价签分辨率")
    @NotBlank(message = "价签分辨率不能为空")
    private String tagResolution;
    /** 价签颜色 */
    @ApiModelProperty("价签颜色")
    @NotBlank(message = "价签颜色不能为空")
    private String tagColor;
    /** 创建者 */
    @ApiModelProperty("创建者")
    private String createBy;
    /** 创建时间 */
    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    /** 更新者 */
    @ApiModelProperty("更新者")
    private String updateBy;
    /** 更新时间 */
    @ApiModelProperty("更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
    /** 备注 */
    @ApiModelProperty("备注")
    private String remark;
}
