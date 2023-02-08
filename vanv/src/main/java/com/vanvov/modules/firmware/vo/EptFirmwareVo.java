package com.vanvov.modules.firmware.vo;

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
 * @description 固件版本视图对象
 * @date 2023-02-06
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(25)
@Data
@ApiModel("固件版本视图对象")
public class EptFirmwareVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;
    /**
     * ID
     */
    @ExcelIgnore
    @ApiModelProperty("ID")
    private Long firmwareId;

    /**
     * 固件名称
     */
    @ApiModelProperty("固件名称")
    @FieldExecuteAttr(required = "固件名称不能为空")
    @ExcelProperty("固件名称")
    private String fileName;

    /**
     * 固件版本
     */
    @ApiModelProperty("固件版本")
    @FieldExecuteAttr(required = "固件版本不能为空")
    @ExcelProperty("固件版本")
    private String fwVersion;

    /**
     * 尺寸ID
     */
    @ApiModelProperty("尺寸ID")
    @FieldExecuteAttr(required = "尺寸ID不能为空")
    @ExcelProperty("尺寸ID")
    private Long resolutionId;

    /**
     * 门店ID
     */
    @ApiModelProperty("门店ID")
    @FieldExecuteAttr
    @ExcelProperty("门店ID")
    private Long deptId;

}
