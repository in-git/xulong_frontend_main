package com.vanvov.modules.resolution.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 尺寸对象 ept_resolution
 *
 * @author vanv
 * @date 2022-12-29
 */
@Data
@Accessors
@NoArgsConstructor
@TableName("ept_resolution")
public class EptResolution implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 主键
     */
    @TableId(value = "resolution_id")
    private Long resolutionId;

    /**
     * 宽度
     */
    private Integer width;

    /**
     * 高度
     */
    private Integer height;

    /**
     * 型号代码
     */
    private String code;

    /**
     * 颜色
     */
    private String color;

    /**
     * 缩放比例（%）
     */
    private BigDecimal scale;

    /**
     * 价签DPI
     */
    private Integer dpi;

    /**
     * 颜色模式
     */
    private String mode;

    /**
     * 尺寸描述
     */
    private String description;

    /**
     * 是否需要翻转（0：无须；1：需要）
     */
    @TableField("rotate")
    private Integer toRotate;

    /**
     * 创建者
     */
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 更新者
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}
