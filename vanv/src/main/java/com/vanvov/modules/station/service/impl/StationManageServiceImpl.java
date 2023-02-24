package com.vanvov.modules.station.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.station.service.StationManageService;
import com.vanvov.modules.station.vo.EptStationTagsVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/30 15:55
 * @description:
 */
@RequiredArgsConstructor
@Service
public class StationManageServiceImpl implements StationManageService {

    private final IEptStationService stationService;

    private final IEptPriceTagService priceTagService;

    private final IEptResolutionService resolutionService;

    /**
     * @return 所有尺寸
     */
    private Map<Long, EptResolution> resolutionList() {
        return resolutionService.list().stream().collect(Collectors.toMap(EptResolution::getResolutionId, t -> t, (v1, v2) -> v1));
    }


    @Override
    public Map<String, Object> list(int pageNum, int pageSize, String isAsc, String orderByColumn, String stationNum) {
        EptStation station = findStation(stationNum);
        if (station == null) {
            throw new CustomI18nException("station.notfound.num", stationNum);
        }

        boolean asc = "asc".equalsIgnoreCase(isAsc);

        QueryWrapper<EptPriceTag> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("station_id", station.getStationId()).orderBy(StringUtils.isNotBlank(orderByColumn), asc, orderByColumn);

        IPage<EptPriceTag> page = new Page<>();
        page.setSize(pageSize);
        page.setCurrent(pageNum);

        IPage<EptPriceTag> iPage = priceTagService.page(page, queryWrapper);

        if (iPage == null || (iPage.getSize() == 0)) {
            throw new CustomI18nException("station.notfound.tag", station.getStationName());
        }

        Map<Long, EptResolution> map = resolutionList();

        List<EptStationTagsVo> collect = iPage.getRecords().stream().map(t -> {

            EptStationTagsVo target = new EptStationTagsVo();

            CglibBeanCopierUtils.copyProperties(t, target);

            target.setResolution(map.get(t.getTagResolution()));

            return target;

        }).collect(Collectors.toList());

        Map<String, Object> tags = new HashMap<>();

        tags.put("current", iPage.getCurrent());
        tags.put("size", iPage.getSize());
        tags.put("total", iPage.getTotal());
        tags.put("pages", iPage.getPages());

        tags.put("records", collect);

        return tags;
    }

    /**
     * @param stationNum 基站编号
     * @return
     */
    @Override
    public EptStation findStation(String stationNum) {
        if (StringUtils.isEmpty(stationNum)) {
            throw new CustomI18nException("station.num.invalid");
        }
        QueryWrapper<EptStation> wrapper = new QueryWrapper<>();
        wrapper.eq("station_num", stationNum);
        EptStation station = stationService.getOne(wrapper);
        if (station == null) {
            throw new CustomI18nException("station.notfound.num", stationNum);
        }
        return station;
    }

    /**
     * @param tagCode 价签编号
     * @return
     */
    @Override
    public EptPriceTag findPriceTag(String tagCode) {

        if (StringUtils.isEmpty(tagCode)) {
            throw new CustomI18nException("station.tag.invalid");
        }

        QueryWrapper<EptPriceTag> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("tag_code", tagCode);
        EptPriceTag tag = priceTagService.getOne(queryWrapper);
        if (tag == null) {
            throw new CustomI18nException("station.tag.code.notfound", tagCode);
        }
        return tag;
    }

    /**
     * @param stationNum 基站编号
     * @param tagCode    价签编号
     * @return
     */
    @Override
    public String unbind(String stationNum, String tagCode) {

        EptStation station = findStation(stationNum);

        EptPriceTag tag = findPriceTag(tagCode);

        UpdateWrapper<EptPriceTag> wrapper = new UpdateWrapper<>();
        wrapper.eq("tag_id", tag.getTagId()).eq("station_id", station.getStationId()).set("station_id", 0);

        if (!priceTagService.update(wrapper)) {
            throw new CustomI18nException("station.tag.unbind.err", tag.getTagCode());
        }
        return MessageUtils.message("station.tag.unbind.success", tagCode);
    }

    /**
     * @param stationNum 基站编号
     * @param tagCode    价签编号
     * @return
     */
    @Override
    public Object bind(String stationNum, String tagCode) {

        EptStation station = findStation(stationNum);

        EptPriceTag tag = findPriceTag(tagCode);

        UpdateWrapper<EptPriceTag> wrapper = new UpdateWrapper<>();
        wrapper.eq("tag_id", tag.getTagId()).set("station_id", station.getStationId());

        if (!priceTagService.update(wrapper)) {
            throw new CustomI18nException("station.tag.bind.err");
        }

        tag.setStationId(station.getStationId());
        return tag;
    }
}
