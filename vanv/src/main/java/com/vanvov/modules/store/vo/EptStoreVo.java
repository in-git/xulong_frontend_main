package com.vanvov.modules.store.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.vanvov.modules.v2.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.v2.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;


/**
 * @author vanv
 * @version 1.0
 * @description 门店视图对象
 * @date 2022-12-27
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(25)
@Data
@ApiModel("门店视图对象")
public class EptStoreVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelIgnore
    @ApiModelProperty("ID")
    private Long id;

    /**
     * 门店名称
     */
    @ApiModelProperty("门店名称")
    @FieldExecuteAttr(required = "门店名称不能为空")
    @ExcelProperty("门店名称")
    private String storeName;

    /**
     * 门店管理者
     */
    @ApiModelProperty("门店管理者")
    @FieldExecuteAttr
    @ExcelProperty("门店管理者")
    private String storeManager;

    /**
     * 联系电话
     */
    @ApiModelProperty("联系电话")
    @FieldExecuteAttr
    @ExcelProperty("联系电话")
    private String telephone;

    /**
     * 门店设备数
     */
    @ApiModelProperty("门店设备数")
    @FieldExecuteAttr
    @ExcelProperty("门店设备数")
    private Integer equipmentCount;

    /**
     * 关联账号
     */
    @ApiModelProperty("关联账号")
    @FieldExecuteAttr(value = 5)
    @ExcelProperty("关联账号")
    private Long userId;

    /**
     * 账号
     */
    @ApiModelProperty("账号")
    @FieldExecuteAttr
    @ExcelProperty("关联账号")
    private String username;

    /**
     * 密码
     */
    @ApiModelProperty("密码")
    @FieldExecuteAttr
    @ExcelProperty("密码")
    private String password;

}
