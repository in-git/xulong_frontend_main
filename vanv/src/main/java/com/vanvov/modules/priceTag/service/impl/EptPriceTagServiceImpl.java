package com.vanvov.modules.priceTag.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.enums.TargetColor;
import com.vanvov.common.enums.TriggerType;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.annotation.I18n;
import com.vanvov.modules.common.domain.ModuleConfigure;
import com.vanvov.modules.common.mqtt.topic.FlashLight;
import com.vanvov.modules.common.service.IModuleService;
import com.vanvov.modules.common.utils.EasyExcelUtils;
import com.vanvov.modules.common.utils.RefUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.mapper.EptPriceTagMapper;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.priceTag.vo.EptPriceTagVo;
import com.vanvov.modules.priceTag.vo.TagBatchBindVo;
import com.vanvov.modules.priceTag.vo.TagBatchVo;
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

import java.io.IOException;
import java.lang.reflect.Field;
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
    private final MqttService mqttService;

    /**
     * 价签 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue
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
    @GenParamValue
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
            r = iEptResolutionService.getById(vo.getResolutionId());
            if (r == null) throw new CustomI18nException("tag.size.unset", vo.getTagCode());
        }
        // 尺寸
        vo.setResolutionId(r.getResolutionId());
        // 型号
        vo.setTagModel(r.getCode());
        // 颜色
        vo.setTagColor(TargetColor.findColor(r.getColor()));

        return IEptPriceTagService.super.addVo(vo, eptPriceTagClass);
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
        iModuleService.renderBachBySearch(new ModuleConfigure(TriggerType.BIND), EptPriceTag::getTagId, vo.getTagId());
    }

    /**
     * @param to           目标
     * @param serializable 数据
     */
    @Override
    public int refModify(Long to, Long[] serializable) {
        if (serializable == null) return 0;
        if (RefUtils.refObject(this, EptPriceTag::getDeptId, to, EptPriceTag::getTagId, serializable)) {
            // 解除商品绑定
            RefUtils.refObject(this, EptPriceTag::getGoodsId, null, EptPriceTag::getTagId, serializable);
            // 解除模版绑定
            RefUtils.refObject(this, EptPriceTag::getTemplateId, null, EptPriceTag::getTagId, serializable);
            // 解除基站绑定
            RefUtils.refObject(this, EptPriceTag::getStationId, null, EptPriceTag::getTagId, serializable);
            return serializable.length;
        }
        return 0;
    }

    /**
     * @param from 数据来源
     * @param to   目标
     */
    @Override
    public int refModify(Long from, Long to) {
        LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptPriceTag::getDeptId, from);
        return refModify(to, list(wrapper).stream().map(EptPriceTag::getTagId).toArray(Long[]::new));
    }

    /**
     * @param tClass 模版类
     */
    @Override
    public <T, R> R excelTitle(Class<T> tClass, SFunction<Map<String, String>, R> func) {
        Map<String, String> mMap = new LinkedHashMap<>();
        // 所有属性
        Field[] fields = tClass.getDeclaredFields();
        for (Field field : fields) {
            I18n i18n = field.getAnnotation(I18n.class);
            if (i18n == null) {
                continue;
            }
            mMap.put(field.getName(), i18n.value());
        }
        return func.apply(mMap);
    }

    @Override
    public Map<String, EptResolution> mSizeList() {
        return iEptResolutionService.lambdaQuery().list().stream().collect(Collectors.toMap(t -> t.getDescription() + "(" + t.getWidth() + "x" + t.getHeight() + ")", t -> t));
    }


    @Override
    public int bachWrite(byte[] bytes, Long deptId) throws IOException {
        List<Map<String, String>> mList = EasyExcelUtils.parseExcel(bytes);
        if (mList.isEmpty()) {
            throw new CustomI18nException("poi.read.invalid");
        }
        // 字段映射
        Map<String, String> mMap = excelTitle(TagBatchVo.class, t -> {
            Set<Map.Entry<String, String>> entries = t.entrySet();
            return entries.stream().collect(Collectors.toMap(t1 -> MessageUtils.message(t1.getValue()), Map.Entry::getKey, (v1, v2) -> v1));
        });
        // 转换实体
        List<TagBatchVo> list = mList.stream().map(t -> {
            Set<Map.Entry<String, String>> entries = t.entrySet();
            Map<String, String> tMap = entries.stream().filter(t1 -> mMap.containsKey(t1.getKey())).collect(Collectors.toMap(t1 -> mMap.get(t1.getKey()), t1 -> t1.getValue() == null ? "" : t1.getValue(), (v1, v2) -> v1));
            return JSON.<TagBatchVo>parseObject(JSON.toJSONBytes(tMap), TagBatchVo.class);
        }).collect(Collectors.toList());
        // 所有价签
        List<EptPriceTag> priceTags = lambdaQuery().select(EptPriceTag::getTagId, EptPriceTag::getTagCode).list();
        // 其他账号价签
        Set<String> hashSet = priceTags.stream().filter(t -> !Objects.equals(t.getDeptId(), deptId)).map(EptPriceTag::getTagCode).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
        // 当前门店价签
        Map<String, Long> mTags = priceTags.stream().filter(t -> Objects.equals(t.getDeptId(), deptId)).collect(Collectors.toMap(EptPriceTag::getTagCode, EptPriceTag::getTagId, (v1, v2) -> v1));
        // 基站
        Map<String, Long> mStation = iEptStationService.lambdaQuery().eq(EptStation::getDeptId, deptId).list().stream().collect(Collectors.toMap(EptStation::getStationNum, EptStation::getStationId, (v1, v2) -> v1));
        // 尺寸
        Map<String, EptResolution> mResolution = mSizeList();
        // 型号匹配
        mResolution.putAll(mResolution.values().stream().filter(t -> StringUtils.isNotBlank(t.getCode())).collect(Collectors.toMap(EptResolution::getCode, t -> t, (v1, v2) -> v1)));

        // 过滤掉无效的数据,留下待新增的价签
        List<EptPriceTag> tagList = list.stream().filter(t -> StringUtils.isNotBlank(t.getTagCode())).filter(t -> !hashSet.contains(t.getTagCode())).map(t -> {
            EptPriceTag target = new EptPriceTag();
            target.setTagId(mTags.get(t.getTagCode()));
            target.setTagCode(t.getTagCode());
            // 基站
            Long id = mStation.get(t.getStationNum());
            target.setStationId(id);
            // 绑定模式
            target.setBindMode(id == null ? "0" : "1");
            // 设置所属店铺
            target.setDeptId(deptId);

            // 判断尺寸
            String key;
            if (StrUtils.isNewCodeRule(t.getTagCode())) {
                key = t.getTagCode().substring(4, 6);
            } else {
                key = t.getResolution();
            }
            EptResolution r = mResolution.get(key);
            if (r == null) return null;

            // 尺寸
            target.setResolutionId(r.getResolutionId());
            // 型号
            target.setTagModel(r.getCode());
            // 颜色
            target.setTagColor(TargetColor.findColor(r.getColor()));

            return target;
        }).filter(Objects::nonNull).collect(Collectors.toList());

        if (tagList.isEmpty()) return 0;

        if (!saveOrUpdateBatch(tagList)) {
            throw new CustomI18nException("data.parse.error");
        }
        return tagList.size();
    }

    /**
     * @param bytes 字节流
     */
    @Override
    public int bachBind(byte[] bytes, Long deptId, String originalFilename) throws IOException {
        List<Map<String, String>> mList = EasyExcelUtils.parseExcel(bytes);
        if (mList.isEmpty()) {
            throw new CustomI18nException("poi.read.invalid");
        }
        // 字段映射
        Map<String, String> mMap = excelTitle(TagBatchBindVo.class, t -> {
            Set<Map.Entry<String, String>> entries = t.entrySet();
            return entries.stream().collect(Collectors.toMap(t1 -> MessageUtils.message(t1.getValue()), Map.Entry::getKey, (v1, v2) -> v1));
        });
        // 转换实体
        List<TagBatchBindVo> list = mList.stream().map(t -> {
            Set<Map.Entry<String, String>> entries = t.entrySet();
            Map<String, String> tMap = entries.stream().filter(t1 -> mMap.containsKey(t1.getKey())).collect(Collectors.toMap(t1 -> mMap.get(t1.getKey()), t1 -> t1.getValue() == null ? "" : t1.getValue(), (v1, v2) -> v1));
            return JSON.<TagBatchBindVo>parseObject(JSON.toJSONBytes(tMap), TagBatchBindVo.class);
        }).collect(Collectors.toList());

        // 查询模板
        String[] templates = list.stream().map(TagBatchBindVo::getTemplateName).filter(Objects::nonNull).distinct().toArray(String[]::new);
        if (templates.length == 0) {
            log.warn("缺少绑定模版. {}", originalFilename);
            return 0;
        }
        Map<String, Long> mTemplate = iEptTemplateService.lambdaQuery().select(EptTemplate::getTemplateId, EptTemplate::getTemplateName).eq(EptTemplate::getDeptId, deptId).eq(templates.length == 1, EptTemplate::getTemplateName, templates[0]).in(templates.length > 1, EptTemplate::getTemplateName, Arrays.asList(templates)).list().stream().collect(Collectors.toMap(t -> t.getTemplateName().strip(), EptTemplate::getTemplateId, (v1, v2) -> v1));
        if (mTemplate.isEmpty()) {
            log.warn("模版名称均无效. {}", originalFilename);
            return 0;
        }
        // 查询商品
        Map<String, Long> mGoods;
        String[] goods = list.stream().map(TagBatchBindVo::getGoodLineCode).filter(Objects::nonNull).distinct().toArray(String[]::new);
        if (goods.length > 0) {
            mGoods = goodsService.lambdaQuery().select(EptGoods::getGoodsId, EptGoods::getBarCode).eq(EptGoods::getDeptId, deptId).eq(goods.length == 1, EptGoods::getBarCode, goods[0]).in(goods.length > 1, EptGoods::getBarCode, Arrays.asList(goods)).list().stream().collect(Collectors.toMap(EptGoods::getBarCode, EptGoods::getGoodsId, (v1, v2) -> v1));
        } else {
            mGoods = new HashMap<>();
        }
        // 门店所有价签
        Map<String, Long> mTags = lambdaQuery().select(EptPriceTag::getTagId, EptPriceTag::getTagCode).eq(EptPriceTag::getDeptId, deptId).list().stream().collect(Collectors.toMap(EptPriceTag::getTagCode, EptPriceTag::getTagId, (v1, v2) -> v1));

        Object[] tags = list.parallelStream().filter(t -> mTags.containsKey(t.getTagCode())).map(t -> {
            Long id = mTags.get(t.getTagCode());
            LambdaUpdateChainWrapper<EptPriceTag> wrapper = lambdaUpdate().set(EptPriceTag::getGoodsId, mGoods.get(t.getGoodLineCode())).set(EptPriceTag::getTemplateId, mTemplate.get(t.getTemplateName().strip())).set(EptPriceTag::getBindingTime, LocalDateTime.now()).eq(EptPriceTag::getTagId, id);
            return wrapper.update() ? id : null;
        }).filter(Objects::nonNull).distinct().toArray(Object[]::new);
        iModuleService.renderBachBySearch(new ModuleConfigure(TriggerType.BIND), EptPriceTag::getTagId, tags);

        return tags.length;
    }

    /**
     * 电量提醒
     *
     * @param tag 价签
     */
    @GenParamValue
    @Override
    public List<Map<String, Object>> powerState(EptPriceTag tag) {
        List<EptPriceTag> list = lambdaQuery().select(EptPriceTag::getTagCode, EptPriceTag::getStatus, EptPriceTag::getPower, EptPriceTag::getLastOnlineTime).eq(EptPriceTag::getDeptId, tag.getDeptId()).list();
        return list.stream().peek(t -> {
            if (t.getSoc() == null) {
                t.setSoc(0);
                return;
            }
            // 电压转换百分比
            int soc = t.getSoc() > 2500 ? (int) ((t.getSoc() - 2500) / (float) (3200 - 2500) * 100) : (t.getSoc() > 100 ? 100 : t.getSoc());
            t.setSoc(Math.min(soc, 100));
        }).filter(t -> t.getSoc() < 30).map(t -> {
            Map<String, Object> m = new HashMap<>();
            m.put("tagCode", t.getTagCode());
            m.put("power", t.getSoc());
            m.put("status", t.getStatus());
            m.put("lastOnlineTime", t.getLastOnlineTime());
            return m;
        }).collect(Collectors.toList());
    }

    /**
     * @param color 颜色
     * @param times 次数
     * @param tags  价签
     */
    @Override
    public int light(int color, int times, EptPriceTag[] tags) {
        // 基站
        Map<Long, String> mStation = iEptStationService.lambdaQuery().eq(tags.length == 1, EptStation::getStationId, tags[0].getStationId()).in(tags.length > 1, EptStation::getStationId, Arrays.stream(tags).map(EptPriceTag::getStationId).collect(Collectors.toSet())).list().stream().collect(Collectors.toMap(EptStation::getStationId, EptStation::getStationNum, (v1, v2) -> v1));
        if (mStation.isEmpty()) {
            throw new CustomI18nException("tag.gateway.not.found", Arrays.stream(tags).map(EptPriceTag::getTagCode).collect(Collectors.toList()));
        }
        int count = 0;
        for (EptPriceTag t : tags) {
            FlashLight light = new FlashLight(t.getTagCode());
            light.setStationNum(mStation.get(t.getStationId()));
            light.setQueueId("" + StrUtils.snowId());
            light.setColorLight(color);
            light.setFlashTimes(times);
            light.setPacketSn(StrUtils.shortId());
            log.info("主题：{}  内容:{}", light.sendAddr(), JSON.toJSONString(light, SerializerFeature.NotWriteDefaultValue));
            // TODO 记录闪灯
            if (mqttService.send(light.sendAddr(), JSON.toJSONBytes(light))) count++;
        }
        return count;
    }
}