package com.vanvov.common.constant;

/**
 * @description: mqtt的topic
 * @author: Mao
 * @create: 2021-10-12 15:44
 */
public class TopicConstants {

    //public static final String PRICE_TAG_UPDATE = "/epts/s2c/priceTag/update";
    //public static final String PRICE_TAG_UPGRADE = "/epts/s2c/priceTag/upgrade"; //Added by zsj on Nov 17，2022 Thu 14:54

    public static String goodsListRsp(String stationNum) {
        return String.format("/epts/s2c/%s/goods/list", stationNum);
    }

    public static String goodsInfoRsp(String stationNum) {
        return String.format("/epts/s2c/%s/goods/info", stationNum);
    }

    /**
     * @param stationNum 基站编号
     * @return 发往特定基站的价签内容更新主题
     * @author zsj
     * @remark 需求变更为：将数据包发往具体的基站
     * Nov 21，2022 Mon 10:56
     */
    public static String getEPTUpdateTopicByStationNum(String stationNum) {
        return String.format("/epts/s2c/%s/priceTag/update", stationNum);
    }

    /**
     * @param stationNum 基站编号
     * @return 发往特定基站的价签固件升级主题
     * @author zsj
     * @remark 需求变更为：将数据包发往具体的基站
     * Nov 21，2022 Mon 10:58
     */
    public static String getEPTUpgradeTopicByStationNum(String stationNum) {
        return String.format("/epts/s2c/%s/priceTag/upgrade", stationNum);
    }
}
