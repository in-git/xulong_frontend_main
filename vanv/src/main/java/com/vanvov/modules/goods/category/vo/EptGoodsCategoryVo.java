package com.vanvov.modules.goods.category.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.vanvov.modules.common.annotation.Disable;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;


/**
 * @author vanv
 * @version 1.0
 * @description 商品类别视图对象
 * @date 2023-10-09
 */
@EqualsAndHashCode(callSuper = false)
@Data
@ApiModel("商品类别视图对象")
public class EptGoodsCategoryVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    private Long categoryId;

    /**
     * 类别名
     */
    private String categoryName;

    /**
     * 类型（0私有 1共享）
     */
    private String share;

    /**
     * （N代表不可删 Y代表可删）
     */
    @FieldExecuteAttr(value = 1)
    private String isDel;


    /**
     * 状态（0正常 1停用）
     */
    private String status;


    @ExcelIgnore
    private Long deptId;

    /**
     * 创建者
     */
    @ExcelIgnore
    private String createBy;

    /**
     * 创建时间
     */
    @ExcelIgnore
    private Date createTime;

    /**
     * 更新者
     */
    @ExcelIgnore
    private String updateBy;

    /**
     * 更新时间
     */
    @ExcelIgnore
    private Date updateTime;

    /**
     * 禁止编辑
     */
    @Disable
    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private boolean disable;
}