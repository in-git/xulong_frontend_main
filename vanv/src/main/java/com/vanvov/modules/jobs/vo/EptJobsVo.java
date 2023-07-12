package com.vanvov.modules.jobs.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.vanvov.common.converter.CustomLocalTimeConverter;
import com.vanvov.common.converter.CustomLongConverter;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalTime;

/**
 * @authoer: vanv
 * @createDate: ${DATE}
 * @description: 计划任务视图对象
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(10)
@Data
@ApiModel("计划任务视图对象")
public class EptJobsVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelIgnore
    @ApiModelProperty("ID")
    private Long id;

    /**
     * 计划名称
     */
    @ApiModelProperty("计划名称")
    @FieldExecuteAttr(required = "jobs.name.empty")
    @ExcelProperty("计划名称")
    private String name;

    /**
     * 计划类型(0单次 1每天 2自定义日期 3星期)
     */
    @ApiModelProperty("计划类型(0单次 1每天 2自定义日期 3星期)")
    @FieldExecuteAttr
    @ExcelProperty("计划类型(0单次 1每天 2自定义日期 3星期)")
    private String type;

    /**
     * 开始时间
     */
    @ApiModelProperty("开始时间")
    @FieldExecuteAttr
    @ExcelProperty(value = "开始时间", converter = CustomLocalTimeConverter.class)
    private LocalTime start;

    /**
     * 结束时间
     */
    @ApiModelProperty("结束时间")
    @FieldExecuteAttr
    @ExcelProperty(value = "结束时间", converter = CustomLocalTimeConverter.class)
    private LocalTime stop;

    /**
     * 自定义参数
     */
    @ApiModelProperty("自定义参数")
    @FieldExecuteAttr
    @ExcelProperty("自定义参数")
    private String details;

    /**
     * 状态(0生效 1停用)
     */
    @ApiModelProperty("状态(0生效 1停用)")
    @FieldExecuteAttr
    @ExcelProperty("状态(0生效 1停用)")
    private String status;

    /**
     * 门店ID
     */
    @ApiModelProperty("门店ID")
    @FieldExecuteAttr(required = "sunlux.dept.id.empty")
    @ExcelProperty(value = "门店ID", converter = CustomLongConverter.class)
    private Long deptId;

}
