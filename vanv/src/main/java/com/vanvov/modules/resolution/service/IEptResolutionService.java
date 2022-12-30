package com.vanvov.modules.resolution.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.vo.EptResolutionVo;

import java.util.List;

/**
 * @description 尺寸业务层接口
 * @author vanv
 * @date 2022-12-23
 * @version 1.0
 */
public interface IEptResolutionService extends IService<EptResolution> {
    /**
     * @param vo 查询条件
     */
    IPage<EptResolutionVo> mListPage(EptResolutionVo vo);

    /**
     * @param vo 查询条件
     */
    List<EptResolutionVo> mList(EptResolutionVo vo);
}
