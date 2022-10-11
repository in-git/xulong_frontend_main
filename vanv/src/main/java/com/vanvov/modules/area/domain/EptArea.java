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
 * @author 吴文龙
 * @date 2022-10-11
 */
@Data
@NoArgsConstructor
@Accessors(chain = true)
@TableName("ept_area")
public class EptArea implements Serializable {

private static final long serialVersionUID=1L;


    /** ID */
    @TableId(value = "id")
    private Long id;

    /** 区域名称 */
    private String areaName;

    /** 区域基站数量 */
    private Long areaStationCount;

    /** 区域备注 */
    private String areaRemark;

    /** 区域价签数量 */
    private Long areaTagEquipmentCount;

    /** 区域商品数量 */
    private Long areaGoodsCount;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

}
