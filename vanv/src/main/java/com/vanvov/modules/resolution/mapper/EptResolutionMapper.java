package com.vanvov.modules.resolution.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vanvov.common.constant.Constants;
import com.vanvov.modules.resolution.bo.EptResolutionQueryBo;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.common.core.page.BaseMapperPlus;
import com.vanvov.modules.resolution.vo.EptResolutionVo;
import org.apache.ibatis.annotations.Param;

/**
 * resolutionMapper接口
 *
 * @author 文龙
 * @date 2022-10-14
 */
public interface EptResolutionMapper extends BaseMapperPlus<EptResolution> {

    Page<EptResolutionVo> listPage(Page<EptResolutionVo> page, @Param(Constants.QB) EptResolutionQueryBo bo);

}
