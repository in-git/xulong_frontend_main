package com.vanvov.modules.store.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.vo.EptStoreVo;

import java.util.List;

/**
 * @description 门店业务层接口
 * @author vanv
 * @date 2022-12-27
 * @version 1.0
 */
public interface IEptStoreService extends IService<EptStore> {
    /**
     * @param vo 查询条件
     */
    IPage<EptStoreVo> mListPage(EptStoreVo vo);

    /**
     * @param vo 查询条件
     */
    List<EptStoreVo> mList(EptStoreVo vo);
}
