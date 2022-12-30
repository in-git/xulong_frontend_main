package com.vanvov.modules.v2.common.mqtt.topic;

import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 回应设备最新的商品详情
 * @date 2022/12/15
 */

@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@Getter
@Setter
@ToString
public class GoodsDetails extends Topic {
    /**
     * 商品名称
     */
    private String goodsName;
    /**
     * 商品条码
     */
    private String barCode;
    /**
     * 计价单位
     */
    private String salesUnit;
    /**
     * 零售价
     */
    private double retailPrice;
    /**
     * 会员价
     */
    private double memberPrice;
    /**
     * 促销价
     */
    private double salePrice;
    /**
     * 二维码
     */
    private String qrcodeUrl;
    /**
     * 商品扩展字段
     */
    private Map<String, String> expand;
    /**
     * 商品ID
     */
    private String goodsId;
    /**
     * 最后修改时间
     */
    private long updateTime;
    /**
     * 商品绑定的价签
     */
    private List<GoodsTags> tags;

    @Override
    public void setAction(String action) {
        super.setAction(action);
    }

    @Override
    public String getAction() {
        return "goodsInfoRsp";
    }

    @Override
    public String sendAddr() {
        return "/epts/s2c/" + getStationNum() + "/goods/info";
    }


    @NoArgsConstructor
    @Getter
    @Setter
    @ToString
    public static class GoodsTags {
        /**
         * 价签编码
         */
        private String tagCode;
        /**
         * 图片URL
         */
        private String imageStr;
    }
}
