package com.vanvov.modules.area.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vanvov.common.constant.Constants;
import com.vanvov.modules.area.bo.EptAreaQueryBo;
import com.vanvov.modules.area.domain.EptArea;
import com.vanvov.common.core.page.BaseMapperPlus;
import com.vanvov.modules.area.vo.EptAreaVo;
import org.apache.ibatis.annotations.Param;

/**
 * areaMapper接口
 *
 * @author zsj
 * @date 2022-11-04
 */
public interface EptAreaMapper extends BaseMapperPlus<EptArea> {

    Page<EptAreaVo> listPage(Page<EptAreaVo> page, @Param(Constants.QB) EptAreaQueryBo bo);

}
