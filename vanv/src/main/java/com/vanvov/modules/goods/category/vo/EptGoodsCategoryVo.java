package com.vanvov.modules.goods.category.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.vanvov.modules.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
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
    @ApiModelProperty("Id")
    private Long categoryId;

    /**
     * 类别名
     */
    @ApiModelProperty("类别")
    private String categoryName;

    /**
     * 状态（0正常 1停用）
     */
    @ApiModelProperty("使用状态（0正常 1停用）")
    private String status;


    @ApiModelProperty("所属门店")
    @ExcelIgnore
    private Long deptId;

    /**
     * 创建者
     */
    @ApiModelProperty("创建者")
    @ExcelIgnore
    private String createBy;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @ExcelIgnore
    private Date createTime;

    /**
     * 更新者
     */
    @ApiModelProperty("更新者")
    @ExcelIgnore
    private String updateBy;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    @ExcelIgnore
    private Date updateTime;
}