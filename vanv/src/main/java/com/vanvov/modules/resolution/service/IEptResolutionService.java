package com.vanvov.modules.resolution.service;

import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.vo.EptResolutionVo;
import com.vanvov.modules.resolution.bo.EptResolutionQueryBo;
import com.vanvov.modules.resolution.bo.EptResolutionAddBo;
import com.vanvov.modules.resolution.bo.EptResolutionEditBo;
import com.vanvov.common.core.page.IServicePlus;
import com.vanvov.common.core.page.TableDataInfo;

import java.util.Collection;
import java.util.List;

/**
 * resolutionService接口
 *
 * @author 文龙
 * @date 2022-10-14
 */
public interface IEptResolutionService extends IServicePlus<EptResolution> {

    /**
     * 查询列表
     */
    TableDataInfo<EptResolutionVo> queryPageList(EptResolutionQueryBo bo);
    /**
     * 查询列表
     */
    List<EptResolutionVo> queryList(EptResolutionQueryBo bo);

}
