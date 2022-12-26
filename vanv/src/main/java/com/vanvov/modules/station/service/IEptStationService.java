package com.vanvov.modules.station.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.vo.EptStationVo;
import com.vanvov.modules.v2.common.mqtt.domain.MQStationInfo;

import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 基站业务层接口
 * @date 2022-12-23
 */
public interface IEptStationService extends IService<EptStation> {
    /**
     * @param vo 查询条件
     */
    IPage<EptStationVo> mListPage(EptStationVo vo);

    /**
     * @param vo 查询条件
     */
    List<EptStationVo> mList(EptStationVo vo);

    /**
     * 基站缓存
     */
    List<MQStationInfo> listNews();
}
