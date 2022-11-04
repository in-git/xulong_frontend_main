package com.vanvov.modules.area.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import java.io.Serializable;
import java.util.Date;

/**
 * area对象 ept_area
 *
 * @author zsj
 * @date 2022-11-04
 */
@Data
@NoArgsConstructor
@Accessors(chain = true)
@TableName("ept_area")
public class EptArea implements Serializable {

private static final long serialVersionUID=1L;


    /** 主键 */
    @TableId(value = "area_id")
    private Long areaId;

    /** 区域名称 */
    private String areaName;

    /** 基站标识 */
    private Long areaStation;

    /** 价签标识 */
    private Long areaPricetag;

    /** 备注 */
    private String memo;

    /** 创建者 */
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    /** 更新者 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

}
