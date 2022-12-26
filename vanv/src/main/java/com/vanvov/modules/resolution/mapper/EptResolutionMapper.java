package com.vanvov.modules.resolution.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.vo.EptResolutionVo;
import org.apache.ibatis.annotations.Param;
import java.util.List;
/**
 * @description 尺寸Mapper接口
 * @author vanv
 * @date 2022-12-23
 * @version 1.0
 */
public interface EptResolutionMapper extends BaseMapper<EptResolution> {
    /**
     * @param page 分页信息
     * @param vo 查询条件
     */
    IPage<EptResolutionVo> mListPage(IPage<EptResolutionVo> page, @Param("ew") EptResolutionVo vo);

    /**
     * @param vo 查询条件
     */
    List<EptResolutionVo> mListPage(@Param("ew") EptResolutionVo vo);
}
