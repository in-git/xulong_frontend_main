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
import com.vanvov.modules.common.annotation.I18n;
import com.vanvov.modules.common.annotation.Manifest;
import com.vanvov.modules.common.annotation.Relations;
import com.vanvov.modules.common.vo.PramsVo;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * @authoer: vanv
 * @createDate: 2024-05-30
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
    @I18n("poi.head.lcd.code")
    @Manifest
    @Relations
    @ExcelProperty
    private String mediaId;

    /**
     * MAC地址
     */
    @I18n("poi.head.mac")
    @FieldExecuteAttr
    private String mac;

    /**
     * 状态（0在线 1离线）
     */
    @FieldExecuteAttr
    @ExcelIgnore
    private String status;

    /**
     * 位置
     */
    @I18n("poi.head.tag.location")
    @FieldExecuteAttr
    @ExcelProperty
    private String location;

    /**
     * URL
     */
    @I18n("poi.head.preview.uri")
    @FieldExecuteAttr
    @ExcelProperty
    private String uri;

    /**
     * 关联模版
     */
    @ExcelIgnore
    @JSONField(name = "goodsList")
    @JsonProperty("goodsList")
    private JSONArray ref;

    /**
     * 标签
     */
    @ExcelIgnore
    @FieldExecuteAttr
    private String label;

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
    @I18n("poi.head.template.id")
    @Relations(3)
    @FieldExecuteAttr
    @ExcelProperty(value = "模板Id", converter = CustomLongConverter.class)
    private Long templateId;

    /**
     * 响应报文
     */
    @ExcelIgnore
    private JSONArray resp;

    /**
     * 广告
     */
    @ExcelIgnore
    private String publish;

    /**
     * 空闲
     */
    @ExcelIgnore
    private String idle;

    /**
     * 尺寸
     */
    @FieldExecuteAttr(required = "尺寸不能为空")
    @ExcelProperty(value = "尺寸", converter = CustomLongConverter.class)
    private Long resolutionId;

    /**
     * 门店ID
     */
    @ExcelIgnore
    private Long deptId;

    /**
     * 已刷新版本
     */
    @FieldExecuteAttr
    @ExcelProperty(value = "已刷新版本")
    private Integer nLast;

    /**
     * 固件版本
     */
    @FieldExecuteAttr
    @ExcelProperty("固件版本")
    private String fwVersion;

    /**
     * 升级版本
     */
    @FieldExecuteAttr
    @ExcelProperty("升级版本")
    private String fwTarget;

    @ExcelProperty
    @I18n("poi.head.store")
    @ColumnWidth(20)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String storeName;

    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String mType;

    @ExcelProperty
    @I18n("poi.head.goods.name")
    @ColumnWidth(20)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String goodsName;

    @Relations(4)
    @ExcelProperty
    @I18n("poi.head.goods.share")
    @ColumnWidth(10)
    private String share;

    @Relations(1)
    @ExcelProperty
    @I18n("poi.head.goods.barcode")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String barcode;

    @Relations(2)
    @ExcelProperty
    @I18n("poi.head.template.name")
    @ColumnWidth(20)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String templateName;

    @Manifest(1)
    @ExcelProperty
    @I18n("poi.head.size")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String resolutionDesc;

    @ExcelProperty
    @I18n("poi.head.template.width")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private int resolutionWidth;

    @ExcelProperty
    @I18n("poi.head.template.height")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private int resolutionHeight;
}