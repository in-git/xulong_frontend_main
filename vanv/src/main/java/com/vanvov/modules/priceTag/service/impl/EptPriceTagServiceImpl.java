package com.vanvov.modules.priceTag.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.enums.TargetColor;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.mqtt.topic.FlashLight;
import com.vanvov.modules.common.service.ExcelCommonService;
import com.vanvov.modules.common.service.IModuleService;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.mapper.EptPriceTagMapper;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.priceTag.vo.EptPriceTagBindVo;
import com.vanvov.modules.priceTag.vo.EptPriceTagInsertVo;
import com.vanvov.modules.priceTag.vo.EptPriceTagVo;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.mqtt.client.MqttService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 价签业务层处理
 * @date 2022-12-25
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class EptPriceTagServiceImpl extends ServiceImpl<EptPriceTagMapper, EptPriceTag> implements IEptPriceTagService {
    private final IEptResolutionService iEptResolutionService;
    private final IEptStationService iEptStationService;
    private final IEptTemplateService iEptTemplateService;
    private final IEptGoodsService goodsService;
    private final IModuleService iModuleService;
    private final ExcelCommonService excelCommonService;
    private final MqttService mqttService;

    /**
     * 价签 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue(scope = true)
    @Override
    public IPage<EptPriceTagVo> mListPage(EptPriceTagVo vo) {
        IPage<EptPriceTagVo> page = new Page<>();
        if (vo == null) {
            vo = new EptPriceTagVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptPriceTagVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @GenParamValue(scope = true)
    @Override
    public List<EptPriceTagVo> mList(EptPriceTagVo vo) {
        if (vo == null) new EptPriceTagVo();
        List<EptPriceTagVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    @Override
    public boolean addVo(EptPriceTagVo vo, Class<EptPriceTag> eptPriceTagClass) {
        EptResolution r;
        if (StrUtils.isNewCodeRule(vo.getTagCode())) {
            Map<String, EptResolution> mMap = iEptResolutionService.list().stream().filter(t -> StringUtils.isNotBlank(t.getCode())).collect(Collectors.toMap(EptResolution::getCode, t -> t, (v1, v2) -> v1));
            String key = vo.getTagCode().substring(4, 6);
            r = mMap.get(key);
            if (r == null) throw new CustomI18nException("tag.parse.mode.failed", key);
        } else {
            r = iEptResolutionService.getById(vo.getTagResolution());
            if (r == null) throw new CustomI18nException("tag.size.unset", ktUpdate());
        }
        // 尺寸
        vo.setTagResolution(r.getResolutionId());
        // 型号
        vo.setTagModel(r.getCode());
        // 颜色
        vo.setTagColor(TargetColor.findColor(r.getColor()));

        return IEptPriceTagService.super.addVo(vo, eptPriceTagClass);
    }

    @Override
    public EptPriceTag parseTagRule(String key, EptPriceTag target, Map<String, EptResolution> mMap) {
        if (!mMap.containsKey(key)) return null;

        EptResolution r = mMap.get(key);
        // 尺寸
        target.setTagResolution(r.getResolutionId());
        // 型号
        target.setTagModel(r.getCode());
        // 颜色
        target.setTagColor(TargetColor.findColor(r.getColor()));

        return target;
    }

    /**
     * @param vo 操作的价签
     */
    @Override
    public void bind(EptPriceTagVo vo) {
        EptPriceTag tag = getById(vo.getTagId());
        if (tag == null) {
            throw new CustomI18nException("data.queue.empty", vo.getTagId());
        }
        if (iEptTemplateService.lambdaQuery().eq(EptTemplate::getTemplateId, vo.getTemplateId()).count() == 0) {
            throw new CustomI18nException("tag.template.bind.failed", vo.getTagCode());
        }
        if (!lambdaUpdate().set(EptPriceTag::getGoodsId, vo.getGoodsId()).set(EptPriceTag::getTemplateId, vo.getTemplateId()).set(EptPriceTag::getBindingTime, LocalDateTime.now()).eq(EptPriceTag::getTagId, vo.getTagId()).update()) {
            throw new CustomI18nException("tag.goods.bind.failed");
        }
        iModuleService.renderBachBind(vo.getTagId());
    }

    @Override
    public void bachWrite(byte[] bytes, Long deptId) {
        List<EptPriceTagInsertVo> list = excelCommonService.parseExcelData(bytes, EptPriceTagInsertVo.class, "价签批量新增");
        if (list.size() == 0) return;
        // 已有价签
        Map<String, EptPriceTag> mPriceTag = lambdaQuery().eq(EptPriceTag::getDeptId, deptId).list().stream().collect(Collectors.toMap(EptPriceTag::getTagCode, t -> t, (v1, v2) -> v1));
        // 基站
        Map<String, Long> mStation = iEptStationService.lambdaQuery().eq(EptStation::getDeptId, deptId).list().stream().collect(Collectors.toMap(EptStation::getStationNum, EptStation::getStationId, (v1, v2) -> v1));
        // TODO 尺寸
        List<EptResolution> resolutions = iEptResolutionService.list();
        Map<String, EptResolution> mResolution = resolutions.stream().collect(Collectors.toMap(t -> String.format("%s(%d*%d)", t.getDescription(), t.getWidth(), t.getHeight()), t -> t, (v1, v2) -> v2));
        Map<String, EptResolution> mResolutionObj = resolutions.stream().filter(t -> StringUtils.isNotBlank(t.getCode())).collect(Collectors.toMap(EptResolution::getCode, t -> t, (v1, v2) -> v1));
        mResolution.putAll(mResolutionObj);

        // 过滤掉无效的数据,留下待新增的价签
        List<EptPriceTag> tagList = list.stream().filter(t -> StringUtils.isNotBlank(t.getTagCode()))/*.filter(t -> mResolution.containsKey(t.getResolution()))*/.map(t -> {
            EptPriceTag target = new EptPriceTag();
            target.setTagCode(t.getTagCode());
            if (mPriceTag.containsKey(t.getTagCode())) {
                CglibBeanCopierUtils.copyProperties(mPriceTag.get(t.getTagCode()), target);
            }
            // 基站
            Long id = mStation.get(t.getStationNum());
            target.setStationId(id == null ? -1L : id);

            String key;
            if (StrUtils.isNewCodeRule(t.getTagCode())) {
                key = t.getTagCode().substring(4, 6);
            } else {
                key = t.getResolution();
            }

            target = parseTagRule(key, target, mResolution);
            if (target == null) return null;
            // 绑定模式
            target.setBindMode(id == null ? "0" : "1");
            // 设置所属店铺
            target.setDeptId(deptId);

            return target;
        }).filter(Objects::nonNull).collect(Collectors.toList());

        if (tagList.size() == 0) return;

        if (!saveOrUpdateBatch(tagList)) {
            throw new CustomI18nException("data.parse.error");
        }
    }

    /**
     * @param mByte 字节流
     */
    @Override
    public int bachBind(byte[] mByte, Long deptId, String originalFilename) {
        List<EptPriceTagBindVo> list = excelCommonService.parseExcelData(mByte, EptPriceTagBindVo.class, "价签批量绑定").stream().filter(t -> StringUtils.isNotBlank(t.getTagCode())).distinct().collect(Collectors.toList());
        // 没有数据
        if (list.size() == 0) {
            log.warn("表格中没有任何数据. {}", originalFilename);
            return 0;
        }
        // 查询模板
        String[] templates = list.stream().map(EptPriceTagBindVo::getTemplateName).filter(Objects::nonNull).distinct().toArray(String[]::new);
        if (templates.length == 0) {
            log.warn("缺少绑定模版. {}", originalFilename);
            return 0;
        }
        Map<String, Long> mTemplate = iEptTemplateService.lambdaQuery().select(EptTemplate::getTemplateId, EptTemplate::getTemplateName).eq(EptTemplate::getDeptId, deptId).eq(templates.length == 1, EptTemplate::getTemplateName, templates[0]).in(templates.length > 1, EptTemplate::getTemplateName, Arrays.asList(templates)).list().stream().collect(Collectors.toMap(EptTemplate::getTemplateName, EptTemplate::getTemplateId, (v1, v2) -> v1));
        if (mTemplate.size() == 0) {
            log.warn("模版名称均无效. {}", originalFilename);
            return 0;
        }
        // 查询商品
        Map<String, Long> mGoods;
        String[] goods = list.stream().map(EptPriceTagBindVo::getGoodLineCode).filter(Objects::nonNull).distinct().toArray(String[]::new);
        if (goods.length > 0) {
            mGoods = goodsService.lambdaQuery().select(EptGoods::getGoodsId, EptGoods::getBarCode).eq(EptGoods::getDeptId, deptId).eq(goods.length == 1, EptGoods::getBarCode, goods[0]).in(goods.length > 1, EptGoods::getBarCode, Arrays.asList(goods)).list().stream().collect(Collectors.toMap(EptGoods::getBarCode, EptGoods::getGoodsId, (v1, v2) -> v1));
        } else {
            mGoods = new HashMap<>();
        }
        Long[] tags = list.parallelStream().map(t -> {
            Long id = lambdaQuery().select(EptPriceTag::getTagId).eq(EptPriceTag::getDeptId, deptId).eq(EptPriceTag::getTagCode, t.getTagCode()).oneOpt().map(EptPriceTag::getTagId).orElse(null);
            if (id == null) return null;
            LambdaUpdateChainWrapper<EptPriceTag> wrapper = lambdaUpdate().set(EptPriceTag::getGoodsId, mGoods.get(t.getGoodLineCode())).set(EptPriceTag::getTemplateId, mTemplate.get(t.getTemplateName())).set(EptPriceTag::getBindingTime, LocalDateTime.now()).eq(EptPriceTag::getTagId, id);
            if (wrapper.update()) {
                return id;
            }
            return null;
        }).filter(Objects::nonNull).distinct().toArray(Long[]::new);

        iModuleService.renderBachBind(tags);

        return tags.length;
    }

    /**
     * 电量提醒
     *
     * @param t 参数集
     */
    @GenParamValue(scope = true)
    @Override
    public List<Map<String, Object>> powerState(EptPriceTag t) {
        List<EptPriceTag> list = lambdaQuery().select(EptPriceTag::getTagCode, EptPriceTag::getStatus, EptPriceTag::getPower, EptPriceTag::getLastOnlineTime).eq(EptPriceTag::getDeptId, t.getDeptId()).lt(EptPriceTag::getPower, 30).list();
        if (list.size() > 0) {
            return list.stream().map(tag -> {
                Map<String, Object> m = new HashMap<>();
                m.put("tagCode", tag.getTagCode());
                m.put("power", tag.getPower());
                m.put("status", tag.getStatus());
                m.put("lastOnlineTime", tag.getLastOnlineTime());
                return m;
            }).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

    /**
     * @param column       模版或商品ID
     * @param serializable 关联的ID
     */
    @Override
    public void refObject(SFunction<EptPriceTag, ?> column, Serializable[] serializable) {
        if (serializable == null || serializable.length == 0) return;
        LambdaUpdateWrapper<EptPriceTag> wrapper = new LambdaUpdateWrapper<>();
        // 置空解绑
        wrapper.set(column, null).eq(serializable.length == 1, column, serializable[0]).in(serializable.length > 1, column, Arrays.asList(serializable));
        update(wrapper);
    }

    /**
     * @param color   颜色
     * @param times   次数
     * @param tagCode 价签编号
     */
    @Override
    public void light(int color, int times, String[] tagCode) {
        List<EptPriceTag> tags = lambdaQuery().select(EptPriceTag::getTagCode, EptPriceTag::getStationId).eq(tagCode.length == 1, EptPriceTag::getTagCode, tagCode[0]).in(tagCode.length > 1, EptPriceTag::getTagCode, Arrays.asList(tagCode)).list();
        if (tags.size() == 0) {
            throw new CustomI18nException("data.queue.empty", Arrays.asList(tagCode));
        }
        // 基站
        Map<Long, String> mStation = iEptStationService.lambdaQuery().eq(tags.size() == 1, EptStation::getStationId, tags.get(0).getStationId()).in(tags.size() > 1, EptStation::getStationId, tags.stream().map(EptPriceTag::getStationId).collect(Collectors.toSet())).list().stream().collect(Collectors.toMap(EptStation::getStationId, EptStation::getStationNum, (v1, v2) -> v1));
        if (mStation.size() == 0) {
            throw new CustomI18nException("tag.gateway.not.found", Arrays.asList(tagCode));
        }
        for (EptPriceTag t : tags) {
            FlashLight light = new FlashLight(t.getTagCode());
            light.setStationNum(mStation.get(t.getStationId()));
            light.setQueueId("" + StrUtils.snowId());
            light.setColorLight(color);
            light.setFlashTimes(times);
            light.setPacketSn(StrUtils.shortId());
            log.info("主题：{}  内容:{}", light.sendAddr(), JSON.toJSONString(light, SerializerFeature.NotWriteDefaultValue));
            // TODO 记录闪灯
            mqttService.send(light.sendAddr(), JSON.toJSONBytes(light));
        }
    }
}