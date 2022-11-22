package com.vanvov.modules.area.service.impl;

    import com.vanvov.common.utils.PageUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vanvov.common.core.page.TableDataInfo;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.area.bo.EptAreaQueryBo;
import com.vanvov.modules.area.domain.EptArea;
import com.vanvov.modules.area.mapper.EptAreaMapper;
import com.vanvov.modules.area.vo.EptAreaVo;
import com.vanvov.modules.area.service.IEptAreaService;

import java.util.List;

/**
 * areaService业务层处理
 *
 * @author zsj
 * @date 2022-11-04
 */
@Service
public class EptAreaServiceImpl extends ServiceImpl<EptAreaMapper, EptArea> implements IEptAreaService {

    @Override
    public TableDataInfo<EptAreaVo> queryPageList(EptAreaQueryBo bo) {
        Page<EptAreaVo> result = this.baseMapper.listPage(PageUtils.buildPage(), bo);
        return PageUtils.buildDataInfo(result);
    }

    @Override
    public List<EptAreaVo> queryList(EptAreaQueryBo bo) {
        Page<EptAreaVo> result = this.baseMapper.listPage(PageUtils.buildExcelPage(), bo);
        return result.getRecords();
    }

}
