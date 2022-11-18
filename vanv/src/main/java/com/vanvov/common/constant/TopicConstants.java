package com.vanvov.common.constant;

/**
 * @description: mqtt的topic
 * @author: Mao
 * @create: 2021-10-12 15:44
 */
public class TopicConstants {

    public static final String PRICE_TAG_UPDATE = "/epts/s2c/priceTag/update";
    public static final String PRICE_TAG_UPGRADE = "/epts/s2c/priceTag/upgrade"; //Added by zsj on Nov 17，2022 Thu 14:54

    public static String goodsListRsp(String stationNum) {
        return String.format("/epts/s2c/%s/goods/list", stationNum);
    }

    public static String goodsInfoRsp(String stationNum) {
        return String.format("/epts/s2c/%s/goods/info", stationNum);
    }
}
