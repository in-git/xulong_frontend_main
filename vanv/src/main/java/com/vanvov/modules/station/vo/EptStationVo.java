package com.vanvov.modules.station.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.vanvov.common.converter.CustomDateConverter;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.annotation.I18n;
import com.vanvov.modules.common.annotation.TimeZone;
import com.vanvov.modules.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.Pattern;
import java.io.Serializable;
import java.util.Date;


/**
 * @author vanv
 * @version 1.0
 * @description 基站视图对象
 * @date 2022-12-23
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(10)
@Data
@ApiModel("基站视图对象")
public class EptStationVo extends PramsVo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @ExcelIgnore
    @ApiModelProperty("Id")
    private Long stationId;

    /**
     * 基站编号
     */
    @ApiModelProperty("基站编号")
    @FieldExecuteAttr(required = "station.num.empty")
    @ExcelProperty
    @I18n("poi.head.station.num")
    @ColumnWidth(15)
    private String stationNum;

    /**
     * 基站名称
     */
    @ApiModelProperty("基站名称")
    @FieldExecuteAttr(required = "station.name.empty")
    @ExcelProperty
    @I18n("poi.head.station.name")
    @ColumnWidth(20)
    private String stationName;

    /**
     * 基站IP
     */
    @Pattern(regexp = "^[1-9][0-9]{0,2}(.[0-9]{1,3}){3}$", message = "station.ip.format")
    @ApiModelProperty("基站IP")
    @ExcelProperty
    @I18n("poi.head.station.ip")
    @ColumnWidth(20)
    private String stationIp;

    /**
     * MAC地址
     */
    @Pattern(regexp = "^([0-9a-fA-F]{2}:)+[0-9a-fA-F]{2}$", message = "station.mac.format")
    @ApiModelProperty("MAC地址")
    @ExcelProperty
    @I18n("poi.head.mac")
    @ColumnWidth(20)
    private String mac;

    /**
     * 固件版本
     */
    @FieldExecuteAttr(value = 1)
    @ApiModelProperty("固件版本")
    @ExcelProperty
    @I18n("poi.head.firmware")
    @ColumnWidth(40)
    private String fwVersion;

    /**
     * 状态（0在线 1离线）
     */
    @ApiModelProperty("状态（0在线 1离线）")
    @FieldExecuteAttr(value = 1)
    @ExcelIgnore
    private String status;

    /**
     * 门店
     */
    @ApiModelProperty("所属门店")
    @ExcelIgnore
    private Long deptId;

    /**
     * 信号范围内价签
     */
    @ApiModelProperty("信号范围内价签")
    @FieldExecuteAttr(value = 1)
    @ExcelIgnore
    private Integer rangeTag;

    /**
     * 下发次数
     */
    @ApiModelProperty("下发次数")
    @FieldExecuteAttr(value = 1)
    @ExcelProperty
    @I18n("poi.head.station.send")
    private Integer sendTimes;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @TimeZone
    @FieldExecuteAttr(value = 3)
    @ExcelProperty(converter = CustomDateConverter.class)
    @I18n("poi.head.create.time")
    @ColumnWidth(25)
    private Date createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    @TimeZone
    @FieldExecuteAttr(value = 3)
    @ExcelProperty(converter = CustomDateConverter.class)
    @I18n("poi.head.update.time")
    @ColumnWidth(25)
    private Date updateTime;

    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Integer retainSend;

    @ExcelProperty
    @I18n(value = "poi.head.store")
    @ColumnWidth(20)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String storeName;
}