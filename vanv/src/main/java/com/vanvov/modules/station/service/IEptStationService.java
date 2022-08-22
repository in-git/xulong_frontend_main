package com.vanvov.modules.station.service;

import com.vanvov.common.core.page.IServicePlus;
import com.vanvov.common.core.page.TableDataInfo;
import com.vanvov.modules.station.bo.EptStationQueryBo;
import com.vanvov.modules.station.bo.StationInfo;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.vo.EptStationVo;

import java.util.List;

/**
 * 基站管理Service接口
 *
 * @author vanv
 * @date 2021-10-08
 */
public interface IEptStationService extends IServicePlus<EptStation> {

    /**
     * 查询列表
     */
    TableDataInfo<EptStationVo> queryPageList(EptStationQueryBo bo);
    /**
     * 查询列表
     */
    List<EptStationVo> queryList(EptStationQueryBo bo);

    List<StationInfo> listNews();
}
