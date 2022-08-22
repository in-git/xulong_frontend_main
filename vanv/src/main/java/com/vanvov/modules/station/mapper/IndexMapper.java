package com.vanvov.modules.station.mapper;

import com.vanvov.modules.station.vo.StatisticsVO;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

public interface IndexMapper {
    StatisticsVO statPullList();

    StatisticsVO statPriceTagStatus();

    StatisticsVO statStationStatus();

    String statPriceTagChange(@Param("start") Date beginOfDay, @Param("end") Date endOfDay);
}
