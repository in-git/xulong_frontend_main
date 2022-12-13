package com.vanvov.modules.store.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.modules.store.bo.EptStoreQuery;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.vo.EptStoreVo;
import org.apache.ibatis.annotations.Param;

/**
 *@authoer: vanvov
 *@createDate: ${DATE} ${TIME}
 *@description: storeMapper接口
 */
public interface EptStoreMapper extends BaseMapper<EptStore> {
    /**
     * store 分页查询接口
     * @param iPage 分页信息
     * @param param 查询条件
     */
    IPage<EptStoreVo> listPage(IPage<EptStoreVo> iPage, @Param("ew") EptStoreQuery param);

}
