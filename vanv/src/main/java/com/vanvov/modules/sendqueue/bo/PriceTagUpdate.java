package com.vanvov.modules.sendqueue.bo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

/**
 * @description: 更新价签信息
 * @author: Mao
 * @create: 2021-10-12 15:47
 */
@Data
public class PriceTagUpdate {

    private String action = "priceTagUpdate";

    private String queueId;

    private String tagCode;

    private String goodsId;

    private Long updateTime;

    /**
     * 模板图base64
     */
    private String imageStr;

    /** 商品名称 */
    private String goodsName;

    /** 条形码 */
    private String barCode;

    /** 计价单位 */
    private String salesUnit;

    /** 零售价 */
    private BigDecimal retailPrice;

    /** 会员价 */
    private BigDecimal memberPrice;

    /** 促销价 */
    private BigDecimal salePrice;

    /** 二维码URL */
    private String qrcodeUrl;

    /**
     * 扩展字段
     */
    private Map<String, Object> expand;

    /**
     * 基站编号
     * Added by zsj on Nov 09, 2022 15:04
     * */
    private String stationNum;

    /**
     * 包流号
     * Added by zsj on Nov 11, 2022 14:24
     * */
    private Integer packetSn;
}
