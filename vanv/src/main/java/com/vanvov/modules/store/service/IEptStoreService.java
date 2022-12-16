package com.vanvov.modules.store.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.vo.EptStoreVo;
import com.vanvov.modules.store.bo.EptStoreQuery;


import java.util.Collection;
import java.util.List;

/**
 *@authoer: vanvov
 *@createDate: ${DATE} ${TIME}
 *@description: storeService接口
 */
public interface IEptStoreService extends IService<EptStore> {
    /**
     * store 分页查询接口
     * @param iPage 分页信息
     * @param param 查询条件
     */
    IPage<EptStoreVo> listPage(IPage<EptStoreVo> iPage, EptStoreQuery param);

}
