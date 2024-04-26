package com.vanvov.modules.resolution.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.vo.EptResolutionVo;

import java.util.Map;

/**
 * @author vanv
 * @version 1.0
 * @description 尺寸业务层接口
 * @date 2022-12-29
 */
public interface IEptResolutionService extends ICommonService<EptResolution, EptResolutionVo> {
    /**
     * 尺寸表
     *
     * @param wrapper 查询条件
     */
    Map<String, EptResolution> tables(LambdaQueryWrapper<EptResolution> wrapper, boolean desc);

    /**
     * 尺寸表
     *
     * @param wrapper 查询条件
     */
    Map<Long, EptResolution> tables(LambdaQueryWrapper<EptResolution> wrapper);
}
