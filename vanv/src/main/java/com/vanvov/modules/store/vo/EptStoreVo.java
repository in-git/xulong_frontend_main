package com.vanvov.modules.store.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.vanvov.common.converter.CustomDateConverter;
import com.vanvov.common.converter.CustomLongConverter;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;


/**
 * @author vanv
 * @version 1.0
 * @description 门店视图对象
 * @date 2022-12-27
 */

@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(10)
@Data
@ApiModel("门店视图对象")
public class EptStoreVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 门店ID
     */
    @ApiModelProperty("门店ID")
    @ExcelProperty(value = "门店ID", converter = CustomLongConverter.class)
    private Long id;

    /**
     * 总店ID
     */
    @ApiModelProperty("总店ID")
    @FieldExecuteAttr
    @ExcelProperty(value = "总店ID", converter = CustomLongConverter.class)
    private Long parentId;

    /**
     * 门店名称
     */
    @ApiModelProperty("门店名称")
    @FieldExecuteAttr(required = "store.data.input.name.empty")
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
     * 状态（0正常 1过期）
     */
    @ApiModelProperty("状态")
    @FieldExecuteAttr(1)
    @ExcelProperty("状态")
    private String status;

    /**
     * 续费日期
     */
    @ApiModelProperty("续费日期")
    @FieldExecuteAttr(1)
    @ExcelProperty("续费日期")
    private Date renew;

    /**
     * 到期日期
     */
    @ApiModelProperty("到期日期")
    @FieldExecuteAttr(1)
    @ExcelProperty("到期日期")
    private Date expire;

    /**
     * 自定义参数
     */
    @ApiModelProperty("自定义参数")
    @FieldExecuteAttr
    @ExcelProperty("自定义参数")
    private String details;

    /**
     * 门店设备数
     */
    @ApiModelProperty("门店设备数")
    @FieldExecuteAttr
    @ExcelProperty("门店设备数")
    private Integer equipmentCount;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @FieldExecuteAttr(value = 1)
    @ExcelProperty(value = "创建时间", converter = CustomDateConverter.class)
    private Date createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    @FieldExecuteAttr(value = 1)
    @ExcelProperty(value = "更新时间", converter = CustomDateConverter.class)
    private Date updateTime;

    /**
     * 账号
     */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @ApiModelProperty("账号")
    @FieldExecuteAttr(required = "store.data.input.username.empty")
    @ExcelIgnore
    private String username;

    /**
     * 密码
     */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @ApiModelProperty("密码")
    @FieldExecuteAttr
    @ExcelIgnore
    private String password;

    /**
     * userId
     */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @ApiModelProperty("userId")
    @FieldExecuteAttr(5)
    @ExcelIgnore
    private Long userId;
    /**
     * 账号信息
     */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @ExcelIgnore
    private Map<String, Object> user;
}