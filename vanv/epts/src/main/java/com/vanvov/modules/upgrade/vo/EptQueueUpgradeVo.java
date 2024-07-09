package com.vanvov.modules.upgrade.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.vanvov.common.converter.CustomDateConverter;
import com.vanvov.common.converter.CustomLongConverter;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * @authoer: vanv
 * @createDate: 2024-05-30
 * @description: 升级记录视图对象
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(10)
@Data
@ApiModel("升级记录视图对象")
public class EptQueueUpgradeVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelIgnore
    private Long queueId;

    /**
     * 编码
     */
    @FieldExecuteAttr(required = "编码不能为空")
    @ExcelProperty("编码")
    private String tagCode;

    /**
     * 基站编号
     */
    @FieldExecuteAttr
    @ExcelProperty("基站编号")
    private String stationNum;

    /**
     * 下发时间
     */
    @FieldExecuteAttr
    @ExcelProperty(value = "下发时间", converter = CustomDateConverter.class)
    private Date sendTime;

    /**
     * 完成时间
     */
    @FieldExecuteAttr
    @ExcelProperty(value = "完成时间", converter = CustomDateConverter.class)
    private Date doneTime;

    /**
     * 重试次数
     */
    @FieldExecuteAttr
    @ExcelProperty("重试次数")
    private Integer retryTimes;

    /**
     * 固件版本
     */
    @FieldExecuteAttr(required = "固件版本不能为空")
    @ExcelProperty("固件版本")
    private String fwVersion;

    /**
     * 升级版本
     */
    @FieldExecuteAttr
    @ExcelProperty("升级版本")
    private String fwTarget;

    /**
     * 刷新状态(1待升级 2升级中 3已升级 4已超时)
     */
    @FieldExecuteAttr
    @ExcelProperty("刷新状态(1待升级 2升级中 3已升级 4已超时)")
    private String status;

    /**
     * 用户名
     */
    @FieldExecuteAttr
    @ExcelProperty("用户名")
    private String username;

    /**
     * 操作人
     */
    @FieldExecuteAttr
    @ExcelProperty("操作人")
    private String operator;

    /**
     * 门店ID
     */
    @FieldExecuteAttr
    @ExcelProperty(value = "门店ID", converter = CustomLongConverter.class)
    private Long deptId;
}