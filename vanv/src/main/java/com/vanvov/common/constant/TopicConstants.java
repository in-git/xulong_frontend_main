package com.vanvov.common.constant;

/**
 * @description: mqtt的topic
 * @author: Mao
 * @create: 2021-10-12 15:44
 */
public class TopicConstants {

    public static final String PRICE_TAG_UPDATE = "/epts/s2c/priceTag/update";

    public static String goodsListRsp(String stationNum) {
        return String.format("/epts/s2c/%s/goods/list", stationNum);
    }

    public static String goodsInfoRsp(String stationNum) {
        return String.format("/epts/s2c/%s/goods/info", stationNum);
    }
}
