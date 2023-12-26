package com.vanvov.modules.priceTag.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.vanvov.common.converter.CustomDateConverter;
import com.vanvov.modules.common.annotation.*;
import com.vanvov.modules.common.vo.PramsVo;
import com.vanvov.modules.goods.goods.vo.EptGoodsVo;
import com.vanvov.modules.resolution.vo.EptResolutionVo;
import com.vanvov.modules.station.vo.EptStationVo;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.Pattern;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;


/**
 * @author vanv
 * @version 1.0
 * @description 价签视图对象
 * @date 2022-12-25
 */
@EqualsAndHashCode(callSuper = false)
@HeadRowHeight(20)
@ContentRowHeight(18)
@ColumnWidth(10)
@Data
@ApiModel("价签视图对象")
public class EptPriceTagVo extends PramsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 价签Id
     */
    @ExcelIgnore
    private Long tagId;

    /**
     * 价签code
     */
    @Pattern(regexp = "^(([0-9]{16})|([0-9]{18}))$", message = "tag.code.invalid")
    @Manifest
    @Relations
    @ExcelProperty
    @I18n("poi.head.tag.code")
    @ColumnWidth(20)
    private String tagCode;

    /**
     * 商品Id
     */
    @FieldExecuteAttr(value = 1)
    @ExcelIgnore
    private Long goodsId;

    /**
     * 模板Id
     */
    @FieldExecuteAttr(value = 5)
    @Relations(3)
    @ExcelIgnore
    @I18n("poi.head.template.id")
    @ColumnWidth(20)
    private Long templateId;

    /**
     * MAC地址
     */
    @Pattern(regexp = "^([0-9a-fA-F]{2}:)+[0-9a-fA-F]{2}$", message = "sunlux.mac.invalid")
    @FieldExecuteAttr(value = 1)
    @ExcelProperty
    @I18n("poi.head.mac")
    @ColumnWidth(15)
    private String mac;

    /**
     * 价签分辨率
     */
    @ExcelIgnore
    private Long resolutionId;

    /**
     * 所属基站/网关
     */
    @ExcelIgnore
    private Long stationId;

    /**
     * 价签颜色
     */
    @Manifest(2)
    @ExcelProperty
    @I18n("poi.head.color")
    @EasyRewrite(value = "color")
    private String tagColor;

    /**
     * 价签型号
     */
    @ExcelProperty
    @I18n("poi.head.tag.model")
    private String tagModel;

    /**
     * 绑定模式（0自动 1手动）
     */
    @ExcelProperty
    @I18n("poi.head.tag.bind.mode")
    @EasyRewrite(value = "mode")
    @ColumnWidth(25)
    private String bindMode;

    /**
     * 绑定时间
     */
    @TimeZone
    @FieldExecuteAttr(value = 1)
    @ExcelProperty(converter = CustomDateConverter.class)
    @I18n("poi.head.tag.bind.time")
    @ColumnWidth(25)
    private Date bindingTime;

    /**
     * 最近更新时间
     */
    @TimeZone
    @FieldExecuteAttr(value = 1)
    @ExcelProperty(converter = CustomDateConverter.class)
    @I18n("poi.head.tag.last.update.time")
    @ColumnWidth(25)
    private Date lastUpdateTime;

    /**
     * 最后在线时间
     */
    @TimeZone
    @FieldExecuteAttr(value = 1)
    @ExcelProperty(converter = CustomDateConverter.class)
    @I18n("poi.head.tag.last.online.time")
    @ColumnWidth(25)
    private Date lastOnlineTime;

    /**
     * 价签状态（0在线 1离线）
     */
    @FieldExecuteAttr(value = 3)
    @ExcelIgnore
    private String status;

    /**
     * 此基站连接该价签的信号强度值（0-100）
     */
    @FieldExecuteAttr(value = 1)
    @ExcelIgnore
    private Integer rssi;

    /**
     * 此价签刷新次数
     */
    @FieldExecuteAttr(value = 1)
    @ExcelProperty
    @I18n("poi.head.refreshTimes")
    private Integer refreshTimes;

    /**
     * 价签图片url
     */
    @ResourceURL
    @FieldExecuteAttr(value = 1)
    @ExcelProperty
    @I18n("poi.head.preview.uri")
    @ColumnWidth(80)
    private String imgSrc;

    /**
     * 剩余电量
     */
    @FieldExecuteAttr(value = 1)
    @ExcelProperty
    @I18n("poi.head.tag.soc")
    @EasyRewrite(value = "soc")
    @ColumnWidth(20)
    @ContentStyle(dataFormat = 2)
    private Integer soc;

    /**
     * 摄氏温度
     */
    @FieldExecuteAttr(value = 1)
    @ExcelProperty
    @I18n("poi.head.tag.centigrade")
    @ContentStyle(dataFormat = 2)
    private BigDecimal centigrade;

    /**
     * 功率
     */
    @FieldExecuteAttr(value = 1)
    @ExcelProperty
    @I18n("poi.head.tag.power")
    @ContentStyle(dataFormat = 2)
    private BigDecimal power;

    /**
     * 速率
     */
    @FieldExecuteAttr(value = 1)
    @ExcelProperty
    @I18n("poi.head.tag.rate")
    @ContentStyle(dataFormat = 2)
    private BigDecimal rate;

    /**
     * 固件版本
     */
    @FieldExecuteAttr(value = 1)
    @ExcelProperty
    @I18n("poi.head.firmware")
    @ColumnWidth(15)
    private String fwVersion;

    /**
     * 升级版本
     */
    @FieldExecuteAttr(value = 1)
    @ExcelIgnore
    private String fwTarget;

    /**
     * 位置
     */
    @ExcelProperty
    @I18n("poi.head.tag.location")
    @ColumnWidth(20)
    private String location;

    /**
     * 关联模版
     */
    @ExcelIgnore
    @JSONField(name = "goodsList")
    @JsonProperty("goodsList")
    private JSONArray ref;

    /**
     * 最后刷新版本
     */
    @ExcelIgnore
    private Integer nLast;

    /**
     * 门店
     */
    @ExcelIgnore
    private Long deptId;

    @ExcelProperty
    @I18n("poi.head.store")
    @ColumnWidth(20)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String storeName;

    /**
     * 是否已更新
     */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @ExcelIgnore
    private String upgraded;

    @ExcelIgnore
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String mType;

    @ExcelIgnore
    @JsonIgnore
    private EptStationVo stationVo;

    @ExcelIgnore
    @JsonIgnore
    private EptResolutionVo resolution;

    @ExcelIgnore
    @JsonIgnore
    private EptGoodsVo goodsVo;


    @ExcelProperty
    @I18n("poi.head.station.name")
    @ColumnWidth(20)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String stationName;

    @Relations(4)
    @ExcelProperty
    @I18n("poi.head.station.num")
    @ColumnWidth(15)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String stationNum;

    @ExcelProperty
    @I18n("poi.head.goods.name")
    @ColumnWidth(20)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String goodsName;

    @Relations(5)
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

    @Deprecated
    public String getTagColor() {
        if ("黑白".equals(tagColor)) {
            return "0";
        }
        if ("黑白红".equals(tagColor)) {
            return "1";
        }
        if ("黑白黄".equals(tagColor)) {
            return "2";
        }
        if ("黑白红黄".equals(tagColor)) {
            return "3";
        }
        return tagColor;
    }

    public String getStationName() {
        return stationName == null ? (stationVo == null ? "" : stationVo.getStationName()) : stationName;
    }

    public String getStationNum() {
        return stationNum == null ? stationVo == null ? "" : stationVo.getStationNum() : stationNum;
    }

    public String getGoodsName() {
        return goodsName == null ? goodsVo == null ? "" : goodsVo.getGoodsName() : goodsName;
    }

    public String getBarcode() {
        return barcode == null ? goodsVo == null ? "" : goodsVo.getBarCode() : barcode;
    }

    public String getShare() {
        if ("Y".equals(share)) return share;
        if (goodsVo != null && !Objects.equals(goodsVo.getDeptId(), getDeptId()) && "1".equals(goodsVo.getShare()))
            return "Y";
        return "";
    }

    public String getResolutionDesc() {
        return resolutionDesc == null ? resolution == null ? "" : resolution.getDescription() : resolutionDesc;
    }

    public int getResolutionWidth() {
        return resolution == null ? 0 : resolution.getWidth();
    }

    public int getResolutionHeight() {
        return resolution == null ? 0 : resolution.getHeight();
    }
}