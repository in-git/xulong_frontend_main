package com.vanvov.modules.area.service;

import com.vanvov.modules.area.domain.EptArea;
import com.vanvov.modules.area.vo.EptAreaVo;
import com.vanvov.modules.area.bo.EptAreaQueryBo;
import com.vanvov.modules.area.bo.EptAreaAddBo;
import com.vanvov.modules.area.bo.EptAreaEditBo;
import com.vanvov.common.core.page.IServicePlus;
import com.vanvov.common.core.page.TableDataInfo;

import java.util.Collection;
import java.util.List;

/**
 * areaService接口
 *
 * @author 吴文龙
 * @date 2022-10-11
 */
public interface IEptAreaService extends IServicePlus<EptArea> {

    /**
     * 查询列表
     */
    TableDataInfo<EptAreaVo> queryPageList(EptAreaQueryBo bo);
    /**
     * 查询列表
     */
    List<EptAreaVo> queryList(EptAreaQueryBo bo);

}
