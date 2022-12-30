package com.vanvov.modules.store.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.vo.EptStoreVo;
import org.apache.ibatis.annotations.Param;
import java.util.List;
/**
 * @description 门店Mapper接口
 * @author vanv
 * @date 2022-12-27
 * @version 1.0
 */
public interface EptStoreMapper extends BaseMapper<EptStore> {
    /**
     * @param page 分页信息
     * @param vo 查询条件
     */
    IPage<EptStoreVo> mListPage(IPage<EptStoreVo> page, @Param("ew") EptStoreVo vo);

    /**
     * @param vo 查询条件
     */
    List<EptStoreVo> mListPage(@Param("ew") EptStoreVo vo);
}
