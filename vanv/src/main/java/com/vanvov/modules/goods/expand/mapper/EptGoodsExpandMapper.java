package com.vanvov.modules.goods.expand.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vanvov.common.constant.Constants;
import com.vanvov.modules.goods.expand.bo.EptGoodsExpandQueryBo;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.common.core.page.BaseMapperPlus;
import com.vanvov.modules.goods.expand.vo.EptGoodsExpandVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品扩展信息Mapper接口
 *
 * @author vanv
 * @date 2021-10-18
 */
public interface EptGoodsExpandMapper extends BaseMapperPlus<EptGoodsExpand> {

    Page<EptGoodsExpandVo> listPage(Page<EptGoodsExpandVo> page, @Param(Constants.QB) EptGoodsExpandQueryBo bo);

    /**
     * 查询商品扩展字段
     * @param goodsId 商品Id
     * @param unionAll 是否查询新增字段
     * @return
     */
    List<EptGoodsExpandVo> findExpandGoodsId(@Param("goodsId")Long goodsId, @Param("unionAll")boolean unionAll);
}
