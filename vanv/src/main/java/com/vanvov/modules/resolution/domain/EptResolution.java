package com.vanvov.modules.resolution.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import java.io.Serializable;
import java.util.Date;

/**
 * resolution对象 ept_resolution
 *
 * @author 文龙
 * @date 2022-10-14
 */
@Data
@NoArgsConstructor
@Accessors(chain = true)
@TableName("ept_resolution")
public class EptResolution implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键 */
    @TableId(value = "resolution_id")
    private Long resolutionId;

    /** 宽度 */
    private Integer width;

    /** 高度 */
    private Integer height;

    /** 尺寸描述 */
    private String description;

    /** 创建者 */
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    /** 价签DPI */
    private Long dpi;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /** 缩放尺寸 */
    private String scale;

    /** 更新者 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    /** 是否需要翻转（0：无须；1：需要） */
    private Integer toRotate;

}
