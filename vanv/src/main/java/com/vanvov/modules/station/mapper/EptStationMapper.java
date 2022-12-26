package com.vanvov.modules.station.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.vo.EptStationVo;
import org.apache.ibatis.annotations.Param;
import java.util.List;
/**
 * @description 基站Mapper接口
 * @author vanv
 * @date 2022-12-23
 * @version 1.0
 */
public interface EptStationMapper extends BaseMapper<EptStation> {
    /**
     * @param page 分页信息
     * @param vo 查询条件
     */
    IPage<EptStationVo> mListPage(IPage<EptStationVo> page, @Param("ew") EptStationVo vo);

    /**
     * @param vo 查询条件
     */
    List<EptStationVo> mListPage(@Param("ew") EptStationVo vo);
}
