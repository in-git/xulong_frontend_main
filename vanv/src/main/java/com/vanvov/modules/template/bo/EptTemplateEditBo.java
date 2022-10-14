package com.vanvov.modules.template.bo;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.vanvov.modules.template.vo.TagPhotoVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 模板管理编辑对象 ept_template
 *
 * @author vanv
 * @date 2022-03-11
 */
@Data
@ApiModel("模板管理编辑对象")
public class EptTemplateEditBo {

    /** 主键 */
    @ApiModelProperty("主键")
    private Long templateId;

    /** 模板Code */
    @ApiModelProperty("模板Code")
    private String templateCode;

    /** 模板名称 */
    @ApiModelProperty("模板名称")
    @NotBlank(message = "模板名称不能为空")
    private String templateName;

    /** 价签分辨率 */
    @ApiModelProperty("价签分辨率")
    @NotNull(message = "价签分辨率不能为空")
    private Long templateResolution; //String

    /** 价签颜色 */
    @ApiModelProperty("价签颜色")
    @NotBlank(message = "价签颜色不能为空")
    private String templateColor;

    /** 模板状态（0：未绘制，1：已绘制） */
    @ApiModelProperty("模板状态（0：未绘制，1：已绘制）")
    private String templateStatus;

    /** 模板绘制数据 */
    @ApiModelProperty("模板绘制数据")
    @NotBlank(message = "模板绘制数据不能为空")
    private String templateData;
    
    /** 模板预览图(base64) */
    @ApiModelProperty("模板预览图(base64)")
	private String preview;

    /** 更新者 */
    @ApiModelProperty("更新者")
    private String updateBy;

    /** 更新时间 */
    @ApiModelProperty("更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
    //价签图片数组
    private List<TagPhotoVo> tagPhotos;

    /** 缩放比例（By zsj on Sep 23，2022 Fri 16:53） */
    @ApiModelProperty("缩放比例")
    private String scale;

    /** 模板图片地址（By zsj on Sep 28，2022 Wed 9:57） */
    @ApiModelProperty("模板图片地址")
    @TableField(value = "imgSrc", fill = FieldFill.INSERT_UPDATE)
    private String imgSrc;
}
