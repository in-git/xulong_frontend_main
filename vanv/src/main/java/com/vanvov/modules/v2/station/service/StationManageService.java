package com.vanvov.modules.v2.station.service;

import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.v2.common.param.RequestParams;

import java.util.Map;

/**
 * 基站管理价签
 */
public interface StationManageService {
    /**
     * @param param  查询条件
     * @param params 额外参数
     * @return 查询结果
     */
    Map<String, Object> list(RequestParams param, String... params);


    /**
     * 查询基站
     *
     * @param stationNum 基站编号
     * @return
     */
    EptStation findStation(String stationNum);

    /**
     * 查询价签
     *
     * @param tagCode 价签编号
     * @return
     */
    EptPriceTag findPriceTag(String tagCode);

    /**
     * 删除价签
     *
     * @param stationNum 基站编号
     * @param tagCode    价签编号
     * @return 成功消息
     */
    String unbind(String stationNum, String tagCode);

    /**
     * @param stationNum 基站编号
     * @param tagCode    价签编号
     * @return
     */
    Object bind(String stationNum, String tagCode);

}
