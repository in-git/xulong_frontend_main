package com.vanvov.modules.priceTag.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.vanvov.common.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;


/**
 * 价签管理视图对象 mall_package
 *
 * @author vanv
 * @date 2021-10-12
 */
@Data
@ApiModel("价签管理视图对象")
public class EptPriceTagVo {
    private static final long serialVersionUID = 1L;

    /**
     * 价签Id
     */
    @ApiModelProperty("价签Id")
    private Long tagId;

    /**
     * 价签code
     */
    @Excel(name = "价签编码")
    @ApiModelProperty("价签编码")
    private String tagCode;

    /**
     * 商品Id
     */
    @ApiModelProperty("商品Id")
    private Long goodsId;

    /**
     * 商品名称
     */
    @Excel(name = "商品名称")
    @ApiModelProperty("商品名称")
    private String goodsName;

    /**
     * 模板Id
     */
    @ApiModelProperty("模板Id")
    private Long templateId;

    /**
     * 模板名称
     */
    @Excel(name = "模板名称")
    @ApiModelProperty("模板名称")
    private String templateName;

    /**
     * 基站Id（标识，By zsj on Nov 10，2022 Thu 12:37）
     */
    @Excel(name = "基站标识")
    @ApiModelProperty("基站Id")
    private Long stationId;

    /**
     * MAC地址
     */
    @Excel(name = "MAC地址")
    @ApiModelProperty("MAC地址")
    private String mac;

    /**
     * 价签分辨率
     */
    @Excel(name = "分辨率标识")
    @ApiModelProperty("尺寸Id")
    private Long tagResolution; //String

    /**
     * 价签颜色
     */
    @Excel(name = "价签颜色")
    @ApiModelProperty("价签颜色")
    private String tagColor;

    /**
     * 绑定时间
     */
    @Excel(name = "绑定时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("绑定时间")
    private Date bindingTime;

    /**
     * 最近更新时间
     */
    @Excel(name = "最近更新时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("最近更新时间")
    private Date lastUpdateTime;

    /**
     * 价签状态（0：在线；1：离线）
     */
    @Excel(name = "价签状态", readConverterExp = "0=在线,1=离线")
    @ApiModelProperty("价签状态（0在线 1离线）")
    private String status;

    /**
     * 价签图片（base64）
     */
    @ApiModelProperty("价签图片（base64）")
    private String tagPhoto;

    /**
     * 价签图片地址（By zsj on Sep 28，2022 Wed 10:31）
     */
    @Excel(name = "价签图片地址")
    @ApiModelProperty("价签图片地址")
    private String imgSrc;

    /**
     * 剩余电量（By zsj on Sep 28，2022 Wed 10:31）
     */
    @Excel(name = "电量")
    @ApiModelProperty("（剩余）电量")
    private float soc;

    /**
     * 摄氏温度（By zsj on Sep 28，2022 Wed 10:31）
     */
    @Excel(name = "温度")
    @ApiModelProperty("（摄氏）温度")
    private float centigrade;

    /**
     * 价签刷新次数（By zsj on Nov 11，2022 Fri 11:37）
     */
    @Excel(name = "刷新次数")
    @ApiModelProperty("刷新次数")
    private Long refreshTimes;

    /**
     * 采用模板的宽度（By zsj on Oct 12，2022 Wed 15:28）
     */
    @Excel(name = "价签宽度")
    @ApiModelProperty("价签尺寸-宽度")
    private int resolutionWidth;

    /**
     * 采用模板的高度（By zsj on Oct 12，2022 Wed 15:31）
     */
    @Excel(name = "价签高度")
    @ApiModelProperty("价签尺寸-高度")
    private int resolutionHeight;

    /**
     * 采用模板的描述（By zsj on Oct 12，2022 Wed 15:32）
     */
    @Excel(name = "尺寸描述")
    @ApiModelProperty("价签尺寸-描述")
    private String resolutionDesc;

    /**
     * 所属基站（名称）[By zsj on Nov 16，2022 Wed 8:29]
     */
    @Excel(name = "所属基站")
    @ApiModelProperty("所属基站（名称）")
    private String stationName;

    /**
     * 基站编号（By zsj on Nov 22，2022 Tue 14:22）
     */
    @Excel(name = "基站编号")
    @ApiModelProperty("基站编号")
    private String stationNum;

    /**
     * 所在基站连接此价签的信号强度（取值：0-100）[By zsj on Nov 16，2022 Wed 11:25]
     */
    @Excel(name = "信号强度")
    @ApiModelProperty("信号强度")
    private Byte rssi;

    /**
     * 价签固件的当前版本（更新自价签心跳包）[By zsj on Nov 17，2022 Thu 15:51]
     */
    @Excel(name = "当前固件版本")
    @ApiModelProperty("价签固件的当前版本")
    private String currentFwcode;

    /**
     * 上次请求升级到的固件版本（By zsj on Nov 17，2022 Thu 15:51）
     */
    @Excel(name = "升级固件版本")
    @ApiModelProperty("上次请求升级到的固件版本")
    private String requestedFwcode;

    /**
     * 固件升级的结果（0：成功；1：失败）[By zsj on Nov 17，2022 Thu 15:51]
     */
    @Excel(name = "升级结果")
    @ApiModelProperty("固件升级的结果")
    private Integer upgradeResult;

}
