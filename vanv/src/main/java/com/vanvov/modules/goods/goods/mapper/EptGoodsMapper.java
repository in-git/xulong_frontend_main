package com.vanvov.modules.goods.goods.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.vo.EptGoodsVo;
import org.apache.ibatis.annotations.Param;
import java.util.List;
/**
 * @description 商品Mapper接口
 * @author vanv
 * @date 2022-12-23
 * @version 1.0
 */
public interface EptGoodsMapper extends BaseMapper<EptGoods> {
    /**
     * @param page 分页信息
     * @param vo 查询条件
     */
    IPage<EptGoodsVo> mListPage(IPage<EptGoodsVo> page, @Param("ew") EptGoodsVo vo);

    /**
     * @param vo 查询条件
     */
    List<EptGoodsVo> mListPage(@Param("ew") EptGoodsVo vo);
}
