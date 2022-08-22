package com.vanvov.modules.goods.expand.service.impl;

    import cn.hutool.core.bean.BeanUtil;
    import com.vanvov.common.utils.PageUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vanvov.common.core.page.TableDataInfo;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.modules.goods.expand.bo.EptGoodsExpandQueryBo;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.expand.mapper.EptGoodsExpandMapper;
import com.vanvov.modules.goods.expand.vo.EptGoodsExpandVo;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;

    import java.util.ArrayList;
    import java.util.List;

/**
 * 商品扩展信息Service业务层处理
 *
 * @author vanv
 * @date 2021-10-18
 */
@Service
public class EptGoodsExpandServiceImpl extends ServiceImpl<EptGoodsExpandMapper, EptGoodsExpand> implements IEptGoodsExpandService {

    @Override
    public TableDataInfo<EptGoodsExpandVo> queryPageList(EptGoodsExpandQueryBo bo) {
        Page<EptGoodsExpandVo> result = this.baseMapper.listPage(PageUtils.buildPage(), bo);
        return PageUtils.buildDataInfo(result);
    }

    @Override
    public List<EptGoodsExpandVo> queryList(EptGoodsExpandQueryBo bo) {
        Page<EptGoodsExpandVo> result = this.baseMapper.listPage(PageUtils.buildExcelPage(), bo);
        return result.getRecords();
    }

    @Override
    public List<EptGoodsExpandVo> findExpandGoodsId(Long goodsId, boolean unionAll) {
        return this.baseMapper.findExpandGoodsId(goodsId,unionAll);
    }

}
