package com.vanvov.modules.resolution.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * resolution编辑对象 ept_resolution
 *
 * @author 文龙
 * @date 2022-10-14
 */
@Data
@ApiModel("resolution编辑对象")
public class EptResolutionEditBo {


    /** 主键 */
    @ApiModelProperty("主键")
    private Long resolutionId;

    /** 宽度 */
    @ApiModelProperty("宽度")
    @NotNull(message = "宽度不能为空")
    private Integer width;

    /** 高度 */
    @ApiModelProperty("高度")
    @NotNull(message = "高度不能为空")
    private Integer height;

    /** 尺寸描述 */
    @ApiModelProperty("尺寸描述")
    private String description;

    /** 价签DPI */
    @ApiModelProperty("价签DPI")
    private Long dpi;

    /** 缩放尺寸 */
    @ApiModelProperty("缩放尺寸")
    @NotBlank(message = "缩放尺寸不能为空")
    private String scale;

    /** 是否需要翻转（0：无须；1：需要） */
    @ApiModelProperty("是否需要翻转（0：无须；1：需要）")
    @NotNull(message = "是否需要翻转（0：无须；1：需要）不能为空")
    private Integer toRotate;
}
