package com.vanvov.modules.priceTag.bo;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 价签管理编辑对象 ept_price_tag
 *
 * @author vanv
 * @date 2021-10-12
 */
@Data
@ApiModel("价签管理编辑对象")
public class EptPriceTagEditBo {

    /** 价签Id */
    @ApiModelProperty("价签Id")
    private Long tagId;

    /** 价签code */
    @ApiModelProperty("价签code")
    @NotBlank(message = "价签code不能为空")
    private String tagCode;

    /** 价签分辨率 */
    @ApiModelProperty("价签分辨率")
    @NotNull(message = "价签分辨率不能为空")
    private Long tagResolution; //String

    /** 价签颜色 */
    @ApiModelProperty("价签颜色")
    @NotBlank(message = "价签颜色不能为空")
    private String tagColor;

    /** 更新者 */
    @ApiModelProperty("更新者")
    private String updateBy;

    /** 更新时间 */
    @ApiModelProperty("更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
    
    /** 商品Id */
    @ApiModelProperty("商品Id")
    private Long goodsId;
    
    /** 模板Id */
    @ApiModelProperty("模板Id")
    private Long templateId;
    
    /**价签图片（base64）*/
    @ApiModelProperty("价签图片（base64）")
    private String tagPhoto;

    /** 备注 */
    @ApiModelProperty("备注")
    private String remark;

     /** 是否商品绑定 */
    @ApiModelProperty("是否商品绑定")
    private boolean bindGoods;

    /**
     * 价签图片地址（By zsj on Sep 28，2022 Wed 10:30）
     */
    @ApiModelProperty("价签图片地址")
    @TableField(value = "imgSrc", fill = FieldFill.INSERT_UPDATE)
    private String imgSrc;

    /**
     * 剩余电量（By zsj on Sep 28，2022 Wed 10:30）
     */
    @ApiModelProperty("剩余电量")
    private float soc;

    /**
     * 摄氏温度（By zsj on Sep 28，2022 Wed 10:30）
     */
    @ApiModelProperty("摄氏温度")
    private float centigrade;

    /**
     * 价签所属基站（标识，By zsj on Nov 09，2022 Wed 9:20）
     */
    @ApiModelProperty("所属基站")
    private Long stationId;
}
