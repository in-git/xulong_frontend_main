package com.vanvov.modules.goods.category.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 商品类别对象 ept_goods_field
 *
 * @author vanv
 * @date 2023-10-09
 */
@Data
@NoArgsConstructor
@TableName("ept_goods_category")
public class EptGoodsCategory implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "category_id")
    private Long categoryId;

    /**
     * 类别
     */
    private String categoryName;

    /**
     * 类型（0私有 1拷贝 2共享）
     */
    private String share;

    /**
     * （N代表不可删 Y代表可删）
     */
    private String isDel;

    /**
     * 状态（0正常 1停用）
     */
    private String status;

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
}