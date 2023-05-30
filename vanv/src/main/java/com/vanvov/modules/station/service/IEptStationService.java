package com.vanvov.modules.station.service;

import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.modules.common.mqtt.domain.MQStationInfo;
import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.vo.EptStationVo;

import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 基站业务层接口
 * @date 2022-12-23
 */
public interface IEptStationService extends ICommonService<EptStation, EptStationVo> {
    /**
     * 基站缓存
     */
    List<MQStationInfo> listNews();

    /**
     * @param num    基站编号
     * @param status 状态
     */
    void listen(String num, OnlineStatus status);
}
