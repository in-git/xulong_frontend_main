package com.vanvov.modules.resolution.service.impl;

    import com.vanvov.common.utils.PageUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vanvov.common.core.page.TableDataInfo;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.resolution.bo.EptResolutionQueryBo;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.mapper.EptResolutionMapper;
import com.vanvov.modules.resolution.vo.EptResolutionVo;
import com.vanvov.modules.resolution.service.IEptResolutionService;

import java.util.List;

/**
 * resolutionService业务层处理
 *
 * @author 文龙
 * @date 2022-10-11
 */
@Service
public class EptResolutionServiceImpl extends ServiceImpl<EptResolutionMapper, EptResolution> implements IEptResolutionService {

    @Override
    public TableDataInfo<EptResolutionVo> queryPageList(EptResolutionQueryBo bo) {
        Page<EptResolutionVo> result = this.baseMapper.listPage(PageUtils.buildPage(), bo);
        return PageUtils.buildDataInfo(result);
    }

    @Override
    public List<EptResolutionVo> queryList(EptResolutionQueryBo bo) {
        Page<EptResolutionVo> result = this.baseMapper.listPage(PageUtils.buildExcelPage(), bo);
        return result.getRecords();
    }

}
