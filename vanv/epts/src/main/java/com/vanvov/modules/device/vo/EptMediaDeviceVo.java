package com.vanvov.modules.device.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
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
 * @createDate: ${DATE}
 * @description: LCD设备视图对象
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(10)
@Data
@ApiModel("LCD设备视图对象")
public class EptMediaDeviceVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 设备编码
     */
    @ExcelIgnore
    private String mediaId;

    /**
     * MAC地址
     */
    @FieldExecuteAttr
    @ExcelProperty("MAC地址")
    private String mac;

    /**
     * 状态（0在线 1离线）
     */
    @FieldExecuteAttr
    @ExcelProperty("状态（0在线 1离线）")
    private String status;

    /**
     * 位置
     */
    @FieldExecuteAttr
    @ExcelProperty("位置")
    private String location;

    /**
     * URL
     */
    @FieldExecuteAttr
    @ExcelProperty("URL")
    private String uri;

    /**
     * 关联模版
     */
    @ExcelIgnore
    @JSONField(name = "goodsList")
    @JsonProperty("goodsList")
    private JSONArray ref;

    /**
     * 刷新次数
     */
    @FieldExecuteAttr
    @ExcelProperty("刷新次数")
    private Integer refreshTimes;

    /**
     * 最近更新时间
     */
    @FieldExecuteAttr
    @ExcelProperty(value = "最近更新时间", converter = CustomDateConverter.class)
    private Date lastUpdateTime;

    /**
     * 最后在线时间
     */
    @FieldExecuteAttr
    @ExcelProperty(value = "最后在线时间", converter = CustomDateConverter.class)
    private Date lastOnlineTime;

    /**
     * 模板Id
     */
    @FieldExecuteAttr
    @ExcelProperty(value = "模板Id", converter = CustomLongConverter.class)
    private Long templateId;

    /**
     * 尺寸
     */
    @FieldExecuteAttr(required = "尺寸不能为空")
    @ExcelProperty(value = "尺寸", converter = CustomLongConverter.class)
    private Long resolutionId;

    /**
     * 门店ID
     */
    @FieldExecuteAttr
    @ExcelProperty(value = "门店ID", converter = CustomLongConverter.class)
    private Long deptId;

    /**
     * 已刷新版本
     */
    @FieldExecuteAttr
    @ExcelProperty(value = "已刷新版本", converter = CustomLongConverter.class)
    private Long nLast;

    /**
     * 固件版本
     */
    @FieldExecuteAttr
    @ExcelProperty("固件版本")
    private String fwVersion;
}