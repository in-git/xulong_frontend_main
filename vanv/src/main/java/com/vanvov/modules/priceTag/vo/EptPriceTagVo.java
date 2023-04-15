package com.vanvov.modules.priceTag.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.vanvov.common.converter.CustomDateConverter;
import com.vanvov.common.serializer.BoolToStrDeserializer;
import com.vanvov.common.serializer.StrToBoolSerializer;
import com.vanvov.modules.common.annotation.FieldExecuteAttr;
import com.vanvov.modules.common.vo.PramsVo;
import com.vanvov.modules.resolution.vo.EptResolutionVo;
import com.vanvov.modules.station.vo.EptStationVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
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
    @ApiModelProperty("价签Id")
    private Long tagId;

    /**
     * 价签code
     */
    @Pattern(regexp = "^[1-9][0-9]{17}$", message = "tagCode incorrect format, it consists of 18 numbers！ (eg: 220729002032068101)")
    @ApiModelProperty("价签code")
    @FieldExecuteAttr(required = "tag code not be null")
    @ExcelProperty("价签编码")
    private String tagCode;

    /**
     * 商品Id
     */
    @ApiModelProperty("商品Id")
    @FieldExecuteAttr(value = 1)
    @ExcelIgnore
    private Long goodsId;

    /**
     * 模板Id
     */
    @ApiModelProperty("模板Id")
    @FieldExecuteAttr(value = 5)
    @ExcelIgnore
    private Long templateId;

    /**
     * MAC地址
     */
    @Pattern(regexp = "^([0-9a-fA-F]{2}:)+[0-9a-fA-F]{2}$", message = "MAC incorrect format! (eg: A0:80:E8:95:E5)")
    @ApiModelProperty("MAC地址")
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("MAC地址")
    private String mac;

    /**
     * 价签分辨率
     */
    @ApiModelProperty("价签分辨率")
    @FieldExecuteAttr(required = "tag size not be null")
    @ExcelIgnore
    private Long tagResolution;

    /**
     * 所属基站/网关
     */
    @ApiModelProperty("所属基站/网关")
    @FieldExecuteAttr
    @ExcelIgnore
    private Long stationId;

    /**
     * 价签颜色
     */
    @ApiModelProperty("价签颜色")
    @FieldExecuteAttr(required = "tag color not be null")
    @ExcelProperty("价签颜色")
    private String tagColor;

    /**
     * 绑定模式（0自动 1手动）
     */
    @ApiModelProperty("绑定模式")
    @ExcelProperty("绑定模式")
    @JsonSerialize(using = StrToBoolSerializer.class)
    @JsonDeserialize(using = BoolToStrDeserializer.class)
    private String bindMode;

    /**
     * 绑定时间
     */
    @ApiModelProperty("绑定时间")
    @FieldExecuteAttr(value = 1)
    @ExcelProperty(value = "绑定时间", converter = CustomDateConverter.class)
    private Date bindingTime;

    /**
     * 最近更新时间
     */
    @ApiModelProperty("最近更新时间")
    @FieldExecuteAttr(value = 1)
    @ExcelProperty(value = "最近更新时间", converter = CustomDateConverter.class)
    private Date lastUpdateTime;

    /**
     * 最后在线时间
     */
    @ApiModelProperty("最后在线时间")
    @FieldExecuteAttr(value = 1)
    @ExcelProperty(value = "最后在线时间", converter = CustomDateConverter.class)
    private Date lastOnlineTime;

    /**
     * 价签状态（0在线 1离线）
     */
    @ApiModelProperty("价签状态（0在线 1离线）")
    @FieldExecuteAttr(value = 3)
    @ExcelProperty("价签状态（0在线 1离线）")
    @ColumnWidth(15)
    private String status;

    /**
     * 此基站连接该价签的信号强度值（0-100）
     */
    @ApiModelProperty("此基站连接该价签的信号强度值（0-100）")
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("信号强度")
    private Integer rssi;

    /**
     * 此价签刷新次数
     */
    @ApiModelProperty("此价签刷新次数")
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("此价签刷新次数")
    private Integer refreshTimes;

    /**
     * 价签图片url
     */
    @ApiModelProperty("价签图片url")
    @FieldExecuteAttr(value = 1)
    @ColumnWidth(40)
    @ExcelProperty("价签图片url")
    private String imgSrc;

    /**
     * 剩余电量
     */
    @ApiModelProperty("剩余电量")
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("电量(%)")
    @ContentStyle(dataFormat = 2)
    private BigDecimal soc;

    /**
     * 摄氏温度
     */
    @ApiModelProperty("摄氏温度")
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("温度(℃)")
    @ContentStyle(dataFormat = 2)
    private BigDecimal centigrade;

    /**
     * 功率
     */
    @ApiModelProperty("功率")
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("功率")
    @ContentStyle(dataFormat = 2)
    private BigDecimal power;

    /**
     * 速率
     */
    @ApiModelProperty("速率")
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("速率")
    @ContentStyle(dataFormat = 2)
    private BigDecimal rate;

    /**
     * 固件版本
     */
    @ApiModelProperty("固件版本")
    @FieldExecuteAttr(value = 1)
    @ExcelProperty("固件版本")
    private String fwVersion;

    /**
     * 价签类型
     */
    private String type;

    /**
     * 最后刷新版本
     */
    private Integer vLast;

    /**
     * 门店
     */
    @ApiModelProperty("所属门店")
    @ExcelIgnore
    private Long deptId;

    @ApiModelProperty("基站信息")
    @ExcelIgnore
    @JsonIgnore
    private EptStationVo stationVo;
    @ApiModelProperty("价签尺寸信息")
    @ExcelIgnore
    @JsonIgnore
    private EptResolutionVo resolution;


    @ApiModelProperty("基站名称")
    @ExcelProperty("基站名称")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String stationName;

    @ApiModelProperty("基站编号")
    @ExcelProperty("基站编号")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String stationNum;

    @ApiModelProperty("商品名称")
    @ExcelProperty("商品名称")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String goodsName;

    @ApiModelProperty("模版名称")
    @ExcelProperty("模版名称")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String templateName;

    @ApiModelProperty("模板的描述")
    @ExcelProperty("描述")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String resolutionDesc;

    @ApiModelProperty("模板的宽度")
    @ExcelProperty("宽度")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private int resolutionWidth;

    @ApiModelProperty("模板的高度")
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