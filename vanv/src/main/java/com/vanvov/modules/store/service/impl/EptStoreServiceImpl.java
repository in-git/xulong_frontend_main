package com.vanvov.modules.store.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.store.bo.EptStoreQuery;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.mapper.EptStoreMapper;
import com.vanvov.modules.store.vo.EptStoreVo;
import com.vanvov.modules.store.service.IEptStoreService;
import org.springframework.stereotype.Service;

/**
 *@authoer: vanvov
 *@createDate: ${DATE} ${TIME}
 *@description: storeService业务层处理
 */
@Service
public class EptStoreServiceImpl extends ServiceImpl<EptStoreMapper, EptStore> implements IEptStoreService {
    /**
     * store 分页查询接口
     * @param iPage 分页信息
     * @param param 查询条件
     */
    @Override
    public IPage<EptStoreVo> listPage(IPage<EptStoreVo> iPage, EptStoreQuery param) {
        return this.baseMapper.listPage(iPage, param);
    }
}
