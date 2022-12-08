package com.vanvov.modules.v2.station.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vanvov.common.exception.CustomException;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.modules.v2.common.service.ICommonService;
import com.vanvov.modules.v2.common.param.RequestParams;
import com.vanvov.modules.v2.station.vo.StationTagsVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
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
public class StationManageServiceImpl implements ICommonService, StationManageService {

    private final IEptStationService stationService;

    private final IEptPriceTagService priceTagService;

    private final IEptTemplateService templateService;

    private final IEptResolutionService resolutionService;

    /**
     * @return 所有尺寸
     */
    private Map<Long, EptResolution> resolutionList() {
        return resolutionService.list().stream().collect(Collectors.toMap(EptResolution::getResolutionId, t -> t, (v1, v2) -> v1));
    }

    /**
     * @return 所有模板
     */
    private Map<Long, EptTemplate> templateList() {
        return templateService.list().stream().collect(Collectors.toMap(EptTemplate::getTemplateId, t -> t, (v1, v2) -> v1));
    }

    /**
     * @param param  查询条件
     * @param params 额外参数
     * @return
     */
    @Override
    public Object list(RequestParams param, String... params) {
        EptStation station = findStation(params[0]);
        if (station == null) {
            throw new CustomException("没有找到编号为[" + params[0] + "]的基站");
        }

        String column = param.getOrderByColumn();
        boolean asc = "asc".equalsIgnoreCase(param.getIsAsc());

        QueryWrapper<EptPriceTag> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("station_id", station.getStationId()).orderBy(true, asc, column);

        IPage<EptPriceTag> page = new Page<>();
        page.setSize(param.getPageSize());
        page.setCurrent(param.getPageNum());

        IPage<EptPriceTag> iPage = priceTagService.page(page, queryWrapper);

        if (iPage == null || (iPage.getSize() == 0)) {
            throw new CustomException("没有找到基站[" + station.getStationName() + "]相关的价签");
        }

        Map<Long, EptResolution> map = resolutionList();

        List<StationTagsVo> collect = iPage.getRecords().stream().map(t -> {

            StationTagsVo target = new StationTagsVo();

            BeanUtils.copyProperties(t, target);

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
            throw new CustomException("基站编号不能为空");
        }

        QueryWrapper<EptStation> wrapper = new QueryWrapper<>();
        wrapper.eq("station_num", stationNum);
        EptStation station = stationService.getOne(wrapper);
        if (station == null) {
            throw new CustomException("没有找到编号为[" + stationNum + "]的基站");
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
            throw new CustomException("价签编号不能为空");
        }

        QueryWrapper<EptPriceTag> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("tag_code", tagCode);
        EptPriceTag tag = priceTagService.getOne(queryWrapper);
        if (tag == null) {
            throw new CustomException("没有找到编号为[" + tagCode + "]的价签");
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
            throw new CustomException("价签[" + tag.getTagCode() + "]解绑失败,请检查价签是否归属当前基站");
        }
        return "价签[" + tag.getTagCode() + "]解绑成功";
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
            throw new CustomException("价签[" + tag.getTagCode() + "]绑定失败");
        }

        tag.setStationId(station.getStationId());
        return tag;
    }
}
