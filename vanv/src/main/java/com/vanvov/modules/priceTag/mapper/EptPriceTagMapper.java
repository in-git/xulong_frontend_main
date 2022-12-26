package com.vanvov.modules.priceTag.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.vo.EptPriceTagVo;
import org.apache.ibatis.annotations.Param;
import java.util.List;
/**
 * @description 价签Mapper接口
 * @author vanv
 * @date 2022-12-25
 * @version 1.0
 */
public interface EptPriceTagMapper extends BaseMapper<EptPriceTag> {
    /**
     * @param page 分页信息
     * @param vo 查询条件
     */
    IPage<EptPriceTagVo> mListPage(IPage<EptPriceTagVo> page, @Param("ew") EptPriceTagVo vo);

    /**
     * @param vo 查询条件
     */
    List<EptPriceTagVo> mListPage(@Param("ew") EptPriceTagVo vo);
}
