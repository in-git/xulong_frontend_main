package com.vanvov.modules.station.service;

import com.vanvov.modules.station.vo.EChartsLineVO;
import com.vanvov.modules.station.vo.StatisticsVO;

public interface IndexService {
    /**
     * 统计下发队列状态数量
     * @return
     */
    StatisticsVO statPullList();

    /**
     * 统计价签在线状态
     * @return
     */
    StatisticsVO statPriceTagStatus();

    /**
     * 统计基站在线状态
     * @return
     */
    StatisticsVO statStationStatus();

    /**
     * 统计7天价签跳频
     * @return
     */
    EChartsLineVO statPriceTagChange();
}
