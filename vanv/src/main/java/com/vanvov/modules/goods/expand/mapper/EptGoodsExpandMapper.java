package com.vanvov.modules.goods.expand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.vo.EptGoodsExpandVo;
import org.apache.ibatis.annotations.Param;
import java.util.List;
/**
 * @description 商品扩展属性Mapper接口
 * @author vanv
 * @date 2022-12-23
 * @version 1.0
 */
public interface EptGoodsExpandMapper extends BaseMapper<EptGoodsExpand> {
    /**
     * @param page 分页信息
     * @param vo 查询条件
     */
    IPage<EptGoodsExpandVo> mListPage(IPage<EptGoodsExpandVo> page, @Param("ew") EptGoodsExpandVo vo);

    /**
     * @param vo 查询条件
     */
    List<EptGoodsExpandVo> mListPage(@Param("ew") EptGoodsExpandVo vo);
}
