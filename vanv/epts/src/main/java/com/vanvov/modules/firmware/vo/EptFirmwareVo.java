package com.vanvov.modules.firmware.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.vanvov.common.converter.CustomDateConverter;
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
    private Long id;

    /**
     * 尺寸ID
     */
    @FieldExecuteAttr(required = "firmware.size.empty")
    @ExcelProperty("尺寸ID")
    private Long resolutionId;

    /**
     * 固件版本
     */
    @FieldExecuteAttr(required = "firmware.version.empty")
    @ExcelProperty("固件版本")
    private String fwVersion;

    /**
     * 文件路径
     */
    @FieldExecuteAttr(required = "firmware.file.path.empty")
    @ExcelProperty("文件路径")
    private String fwFile;

    @FieldExecuteAttr(value = 1)
    @ExcelProperty("文件MD5")
    private String fwMd5;

    /**
     * 创建者
     */
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("创建者")
    private String createBy;

    /**
     * 创建时间
     */
    @FieldExecuteAttr(value = 1)
    @ColumnWidth(30)
    @ExcelProperty(value = "创建时间", converter = CustomDateConverter.class)
    private Date createTime;

    /**
     * 更新者
     */
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("更新者")
    private String updateBy;

    /**
     * 更新时间
     */
    @FieldExecuteAttr(value = 1)
    @ColumnWidth(30)
    @ExcelProperty(value = "更新时间", converter = CustomDateConverter.class)
    private Date updateTime;
}
