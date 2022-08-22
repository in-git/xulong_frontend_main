package com.vanvov.modules.station.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vanvov.common.constant.Constants;
import com.vanvov.modules.station.bo.EptStationQueryBo;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.common.core.page.BaseMapperPlus;
import com.vanvov.modules.station.vo.EptStationVo;
import org.apache.ibatis.annotations.Param;

/**
 * 基站管理Mapper接口
 *
 * @author vanv
 * @date 2021-10-08
 */
public interface EptStationMapper extends BaseMapperPlus<EptStation> {

    Page<EptStationVo> listPage(Page<EptStationVo> page, @Param(Constants.QB) EptStationQueryBo bo);

    void updateTimesAdd(String stationNum);
}
