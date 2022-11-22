package com.vanvov.modules.priceTag.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vanvov.common.constant.Constants;
import com.vanvov.modules.priceTag.bo.EptPriceTagQueryBo;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.common.core.page.BaseMapperPlus;
import com.vanvov.modules.priceTag.vo.EptPriceTagVo;
import com.vanvov.modules.priceTag.bo.PriceTag;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 价签管理Mapper接口
 *
 * @author vanv
 * @date 2021-10-12
 */
public interface EptPriceTagMapper extends BaseMapperPlus<EptPriceTag> {

    Page<EptPriceTagVo> listPage(Page<EptPriceTagVo> page, @Param(Constants.QB) EptPriceTagQueryBo bo);

    void updateTagStatus(List<PriceTag> collect);

    void updateTimesAdd(String tagCode);

    // 更新价签刷新次数（By zsj on Nov 11, 2022 Fri 11:28）
    void refreshTimesAdd(String tagCode);

    // 价签的更新时间和刷新次数，一同更新（合并上述二功能，By zsj on Nov 15, 2022 Tue 15:25）
    void refreshTimeAndTimes(String tagCode);
}
