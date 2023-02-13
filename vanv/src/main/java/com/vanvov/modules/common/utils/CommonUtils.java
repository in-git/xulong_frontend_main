package com.vanvov.modules.common.utils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.utils.paint.ImageDrawUtils;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.mapper.EptGoodsMapper;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @authoer: HuangYongLang
 * @createDate: 2023/2/12 下午2:06
 * @description: 公共数据处理
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class CommonUtils {
    private final IEptStationService stationService;

    private final EptGoodsMapper goodsMapper;

    private final IEptResolutionService resolutionService;

    /**
     * @param tagList 价签集合
     * @return 价签关联的基站
     */
    public Map<Long, String> stationsMap(List<EptPriceTag> tagList) {
        if (tagList == null || tagList.size() == 0) return new HashMap<>();
        List<Long> list = tagList.stream().map(EptPriceTag::getStationId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<EptStation> stations = stationService.lambdaQuery().select(EptStation::getStationId, EptStation::getStationNum).in(list.size() > 1, EptStation::getStationId, list).eq(list.size() == 1, EptStation::getStationId, list.get(0)).list();
        if (stations == null || stations.size() == 0) return new HashMap<>();
        return stations.stream().collect(Collectors.toMap(EptStation::getStationId, EptStation::getStationNum, (v1, v2) -> v1));
    }

    /**
     * @param tagList 价签集合
     * @return 价签关联的商品
     */
    public Map<Long, EptGoods> goodsMap(List<EptPriceTag> tagList) {
        if (tagList == null || tagList.size() == 0) return new HashMap<>();
        List<Long> list = tagList.stream().map(EptPriceTag::getGoodsId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<EptGoods> goods = goodsMapper.selectList(new LambdaQueryWrapper<EptGoods>().in(list.size() > 1, EptGoods::getGoodsId, list).eq(list.size() == 0, EptGoods::getGoodsId, list.get(0)));
        if (goods == null || goods.size() == 0) return new HashMap<>();
        return goods.stream().collect(Collectors.toMap(EptGoods::getGoodsId, t -> t, (v1, v2) -> v1));
    }

    /**
     * @param resolutionId 尺寸ID
     * @return 价签下发旋转的角度
     */
    public int degree(Serializable resolutionId) {
        if (resolutionId != null) {
            EptResolution resolution = resolutionService.getById(resolutionId);
            return (resolution == null || resolution.getToRotate() == 0) ? 0 : ImageDrawUtils.IMAGE_DEGREE;
        }
        return 0;
    }
}
