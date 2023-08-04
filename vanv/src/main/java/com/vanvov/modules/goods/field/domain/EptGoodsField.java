package com.vanvov.modules.goods.field.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 商品字段对象 ept_goods_field
 *
 * @author vanv
 * @date 2022-12-23
 */
@Data
@NoArgsConstructor
@TableName("ept_goods_field")
public class EptGoodsField implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * Id
     */
    @TableId(value = "field_id")
    private Long fieldId;

    /**
     * 字段code
     */
    private String fieldCode;

    /**
     * 字段名
     */
    private String fieldName;

    /**
     * 类型
     */
    @JsonProperty("fieldType")
    private String type;

    /**
     * 状态（0正常 1停用）
     */
    private String status;

    /**
     * 可删除（N代表不可删 Y代表可删）
     */
    private String isDel;

    /**
     * 门店
     */
    private Long deptId;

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

    /**
     * 备注
     */
    private String remark;

}
