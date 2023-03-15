package com.vanvov.modules.station.service;


import java.util.List;
import java.util.Map;

@Deprecated
public interface IndexService {
    /**
     * 统计下发队列状态数量
     */
    Map<String, Long> statPullList();

    /**
     * 统计价签在线状态
     */
    Map<String, Long> statPriceTagStatus();

    /**
     * 统计基站在线状态
     */
    Map<String, Long> statStationStatus();

    /**
     * 统计7天价签跳频
     */
    Map<String, List<String>> statPriceTagChange();
}
