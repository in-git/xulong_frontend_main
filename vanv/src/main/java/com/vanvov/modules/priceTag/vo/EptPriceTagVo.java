package com.vanvov.modules.priceTag.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.vanvov.common.converter.CustomDateConverter;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.annotation.ResourceURL;
import com.vanvov.modules.common.annotation.TimeZone;
import com.vanvov.modules.common.vo.PramsVo;
import com.vanvov.modules.resolution.vo.EptResolutionVo;
import com.vanvov.modules.station.vo.EptStationVo;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.Pattern;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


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
    @ExcelProperty("价签编码")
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
    @ExcelIgnore
    private Long templateId;

    /**
     * MAC地址
     */
    @Pattern(regexp = "^([0-9a-fA-F]{2}:)+[0-9a-fA-F]{2}$", message = "sunlux.mac.invalid")
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("MAC地址")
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
    @ExcelProperty("价签颜色")
    private String tagColor;

    /**
     * 价签型号
     */
    @ExcelProperty("价签型号")
    private String tagModel;

    /**
     * 绑定模式（0自动 1手动）
     */
    @ExcelProperty("绑定模式")
    private String bindMode;

    /**
     * 绑定时间
     */
    @TimeZone
    @FieldExecuteAttr(value = 1)
    @ExcelProperty(value = "绑定时间", converter = CustomDateConverter.class)
    private Date bindingTime;

    /**
     * 最近更新时间
     */
    @TimeZone
    @FieldExecuteAttr(value = 1)
    @ExcelProperty(value = "最近更新时间", converter = CustomDateConverter.class)
    private Date lastUpdateTime;

    /**
     * 最后在线时间
     */
    @TimeZone
    @FieldExecuteAttr(value = 1)
    @ExcelProperty(value = "最后在线时间", converter = CustomDateConverter.class)
    private Date lastOnlineTime;

    /**
     * 价签状态（0在线 1离线）
     */
    @FieldExecuteAttr(value = 3)
    @ExcelProperty("价签状态（0在线 1离线）")
    @ColumnWidth(15)
    private String status;

    /**
     * 此基站连接该价签的信号强度值（0-100）
     */
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("信号强度")
    private Integer rssi;

    /**
     * 此价签刷新次数
     */
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("此价签刷新次数")
    private Integer refreshTimes;

    /**
     * 价签图片url
     */
    @ResourceURL
    @FieldExecuteAttr(value = 1)
    @ColumnWidth(40)
    @ExcelProperty("价签图片url")
    private String imgSrc;

    /**
     * 剩余电量
     */
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("电量(%)")
    @ContentStyle(dataFormat = 2)
    private Integer soc;

    /**
     * 摄氏温度
     */
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("温度(℃)")
    @ContentStyle(dataFormat = 2)
    private BigDecimal centigrade;

    /**
     * 功率
     */
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("功率")
    @ContentStyle(dataFormat = 2)
    private BigDecimal power;

    /**
     * 速率
     */
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("速率")
    @ContentStyle(dataFormat = 2)
    private BigDecimal rate;

    /**
     * 固件版本
     */
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("固件版本")
    private String fwVersion;

    /**
     * 升级版本
     */
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("升级版本")
    private String fwTarget;

    /**
     * 位置
     */
    @ExcelProperty("位置")
    @ColumnWidth(40)
    private String location;

    /**
     * 最后刷新版本
     */
    private Integer nLast;

    /**
     * 门店
     */
    @ExcelIgnore
    private Long deptId;

    @ExcelIgnore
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

    @ExcelProperty("基站名称")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String stationName;

    @ExcelProperty("基站编号")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String stationNum;

    @ExcelProperty("商品名称")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String goodsName;

    @ExcelProperty("模版名称")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String templateName;

    @ExcelProperty("描述")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String resolutionDesc;

    @ExcelProperty("宽度")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private int resolutionWidth;

    @ExcelProperty("高度")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private int resolutionHeight;

    public String getStationName() {
        return stationVo == null ? null : stationVo.getStationName();
    }

    public String getStationNum() {
        return stationVo == null ? null : stationVo.getStationNum();
    }


    public String getResolutionDesc() {
        return resolution == null ? "" : resolution.getDescription();
    }

    public int getResolutionWidth() {
        return resolution == null ? 0 : resolution.getWidth();
    }

    public int getResolutionHeight() {
        return resolution == null ? 0 : resolution.getHeight();
    }
}