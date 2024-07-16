package com.vanvov.modules.common.service;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.enums.TriggerType;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.DateTimeUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.modules.common.domain.EptTemplateSubs;
import com.vanvov.modules.common.domain.ModuleConfigure;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.device.domain.EptMediaDevice;
import com.vanvov.modules.device.service.IEptMediaDeviceService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.mapper.EptTemplateMapper;
import com.vanvov.modules.theme.domain.EptThemeComponent;
import com.vanvov.modules.theme.domain.EptThemeTemplate;
import com.vanvov.modules.theme.mapper.EptThemeComponentMapper;
import com.vanvov.modules.theme.mapper.EptThemeTemplateMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.ParseException;
import java.util.*;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2024/7/4
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class MediaServiceImpl implements IMediaService {
    private final EptThemeComponentMapper componentMapper;
    private final EptThemeTemplateMapper themeTemplateMapper;
    private final EptTemplateMapper templateMapper;
    private final ScheduledExecutorService executorService;
    private final IModuleService iModuleService;
    private final RedisCacheService redisCacheService;

    @Override
    public void branch(ModuleConfigure configure, SFunction<EptMediaDevice, ?> column, Object... objects) {
        if (objects == null || objects.length == 0) {
            return;
        }

        LambdaQueryWrapper<EptMediaDevice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(column != null && objects.length == 1, column, objects[0]).in(column != null && objects.length > 1, column, objects)
                // 非模板市场模版
                .ne(EptMediaDevice::getTemplateId, 0)
                // 模版ID不能为NULL
                .isNotNull(EptMediaDevice::getTemplateId)
                // JSON交集
                .apply(configure.isProduct(), "JSON_OVERLAPS(JSON_EXTRACT(`ref`,'$[*].value'),JSON_ARRAY(" + Arrays.stream(objects).map(t -> "'" + t + "'").collect(Collectors.joining(",")) + "))");

        IEptMediaDeviceService iEptMediaDeviceService = SpringUtils.getBean(IEptMediaDeviceService.class);

        List<EptMediaDevice> devices = iEptMediaDeviceService.list(wrapper);
        if (devices == null || devices.isEmpty()) return;
        // 根据版本渲染
        Map<String, List<EptMediaDevice>> tMap = devices.stream().collect(Collectors.groupingBy(t -> {
            String version = t.getFwVersion();
            if (version != null && !version.isEmpty()) {
                Long nVersion = StrUtils.version2integer("1.3.0");
                Long tVersion = StrUtils.version2integer(version);
                return tVersion >= nVersion ? "LAYER" : "ONE";
            }
            return "ONE";
        }));

        List<EptMediaDevice> layer = tMap.getOrDefault("LAYER", new ArrayList<>());
        if (!layer.isEmpty()) {
            Map<Long, List<EptMediaDevice>> groups = layer.stream().filter(t -> t.getTemplateId() != null).collect(Collectors.groupingBy(EptMediaDevice::getTemplateId));
            for (Map.Entry<Long, List<EptMediaDevice>> entry : groups.entrySet()) {
                EptThemeTemplate theme = themeTemplateMapper.selectById(entry.getKey());
                if (theme == null) {
                    log.warn("No theme related to {} were found", entry.getKey());
                    continue;
                }
                iEptMediaDeviceService.render(theme, configure, entry.getValue().toArray(EptMediaDevice[]::new));
            }
        }

        List<EptMediaDevice> one = tMap.getOrDefault("ONE", new ArrayList<>());
        if (!one.isEmpty()) {
            // 触发下发商品集合
            if (configure.isProduct()) {
                Set<Long> collected = Arrays.stream(objects).map(t -> (t instanceof Long) ? (Long) t : Long.valueOf(t.toString())).collect(Collectors.toSet());
                configure.setSets(collected);
            }
            executorService.schedule(() -> {
                RedisCacheManage<EptTemplate> manage = new RedisCacheManage<>(RedisKey.JSON_REF_TEMPLATE_DATA, redisCacheService);
                // 使用绑定、自动切换模版
                if (configure.getTemplate() == null || configure.getTemplate().isEmpty()) {
                    // 按模版分组
                    Map<Long, List<EptMediaDevice>> groups = one.stream().filter(t -> t.getTemplateId() != null).collect(Collectors.groupingBy(EptMediaDevice::getTemplateId));
                    // 新线程执行
                    for (Map.Entry<Long, List<EptMediaDevice>> entry : groups.entrySet()) {
                        EptTemplateSubs subs = manage.readCache(entry.getKey(), templateMapper, EptTemplate::getTemplateData, t -> t.getObject("stage", EptTemplateSubs.class));
                        if (subs == null) {
                            log.warn("No templates related to {} were found.", entry.getKey());
                            continue;
                        }
                        iModuleService.issuedRGB(entry, subs, configure, true);
                    }
                    return;
                }
                // 使用指定的模版
                final Map<Long, Long> mTemplate = configure.getTemplate();
                Map<Long, List<EptMediaDevice>> groups = one.stream().peek(t -> {
                    Long templateId = mTemplate.containsKey(t.getResolutionId()) ? mTemplate.get(t.getResolutionId()) : t.getTemplateId();
                    t.setTemplateId(templateId);
                }).filter(t -> t.getTemplateId() != null).collect(Collectors.groupingBy(EptMediaDevice::getTemplateId));
                for (Map.Entry<Long, List<EptMediaDevice>> entry : groups.entrySet()) {
                    EptTemplateSubs subs = manage.readCache(entry.getKey(), templateMapper, EptTemplate::getTemplateData, t -> t.getObject("stage", EptTemplateSubs.class));
                    if (subs == null) {
                        log.warn("No templates related to {} were found.", entry.getKey());
                        continue;
                    }
                    iModuleService.issuedRGB(entry, subs, configure, false);
                }
            }, 500, TimeUnit.MILLISECONDS);
        }
    }

    @Override
    public void issued(EptThemeTemplate theme) {
        IEptMediaDeviceService iEptMediaDeviceService = SpringUtils.getBean(IEptMediaDeviceService.class);

        LambdaQueryWrapper<EptMediaDevice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptMediaDevice::getTemplateId, theme.getThemeId());
        List<EptMediaDevice> devices = iEptMediaDeviceService.list(wrapper);
        if (devices == null || devices.isEmpty()) {
            log.info("Not found devices bound with theme: {}", theme.getThemeName());
            return;
        }

        ModuleConfigure configure = new ModuleConfigure(TriggerType.TEMPLATE_UPDATE, StrUtils.snowId());

        iEptMediaDeviceService.render(theme, configure, devices.toArray(EptMediaDevice[]::new));
    }

    @Override
    public void issued(EptThemeComponent component) {
        LambdaQueryWrapper<EptThemeTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.apply("JSON_OVERLAPS(JSON_EXTRACT(`image`,'$[*].templateId'),JSON_ARRAY('" + component.getComponentId() + "'))");
        List<EptThemeTemplate> templates = themeTemplateMapper.selectList(wrapper);
        if (templates == null || templates.isEmpty()) {
            log.info("Not found theme with component: {} ", component.getComponentName());
            return;
        }

        IEptMediaDeviceService iEptMediaDeviceService = SpringUtils.getBean(IEptMediaDeviceService.class);

        List<Long> themes = templates.stream().map(EptThemeTemplate::getThemeId).collect(Collectors.toList());

        LambdaQueryWrapper<EptMediaDevice> tWrapper = new LambdaQueryWrapper<>();
        tWrapper.eq(themes.size() == 1, EptMediaDevice::getTemplateId, themes.get(0)).in(themes.size() > 1, EptMediaDevice::getTemplateId, themes);
        List<EptMediaDevice> devices = iEptMediaDeviceService.list(tWrapper);

        Map<Long, List<EptMediaDevice>> tDevice = devices.stream().collect(Collectors.groupingBy(EptMediaDevice::getTemplateId));

        ModuleConfigure configure = new ModuleConfigure(TriggerType.TEMPLATE_UPDATE, StrUtils.snowId());
        for (EptThemeTemplate theme : templates) {
            List<EptMediaDevice> deviceList = tDevice.get(theme.getThemeId());
            if (deviceList == null || deviceList.isEmpty()) continue;

            iEptMediaDeviceService.render(theme, configure, deviceList.toArray(EptMediaDevice[]::new));
        }
    }

    @Override
    public void relations(Long[] componentIds) {
        // 组件
        LambdaQueryWrapper<EptThemeComponent> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(EptThemeComponent::getComponentId, EptThemeComponent::getComponentName)
                .eq(componentIds.length == 1, EptThemeComponent::getComponentId, componentIds[0])
                .in(componentIds.length > 1, EptThemeComponent::getComponentId, Arrays.asList(componentIds));
        List<EptThemeComponent> themeComponents = componentMapper.selectList(queryWrapper);
        if (themeComponents == null || themeComponents.isEmpty()) return;

        LambdaQueryWrapper<EptThemeTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.apply("JSON_OVERLAPS(JSON_EXTRACT(`image`,'$[*].templateId'),JSON_ARRAY(" + Arrays.stream(componentIds).map(t -> "'" + t + "'").collect(Collectors.joining(",")) + "))");
        List<EptThemeTemplate> templates = themeTemplateMapper.selectList(wrapper);
        if (templates == null || templates.isEmpty()) return;
        // 组件名
        Map<Long, String> name = themeComponents.stream().collect(Collectors.toMap(EptThemeComponent::getComponentId, EptThemeComponent::getComponentName));
        // 组件ID，主题名称
        Map<String, String> images = templates.stream().collect(Collectors.toMap(t -> {
            List<JSONObject> objects = t.getImage().toJavaList(JSONObject.class);
            return objects.stream().map(t1 -> t1.getString("templateId")).collect(Collectors.joining(","));
        }, EptThemeTemplate::getThemeName, (v1, v2) -> v1));

        StringBuilder error = new StringBuilder();

        for (Map.Entry<Long, String> entry : name.entrySet()) {
            StringBuilder builder = new StringBuilder();
            for (String key : images.keySet()) {
                // 包含组件
                if (key.contains("" + entry.getKey())) {
                    builder.append(images.get(key)).append(",");
                }
            }
            if (builder.length() > 0) {
                error.append(entry.getValue()).append("->").append(builder.substring(0, builder.length() - 2)).append(" ");
            }
        }
        throw new CustomI18nException("data.relations.msg", error.substring(0, error.length() - 2));
    }

    @Override
    public <T> T refTemplate(EptGoods ref, EptTemplateSubs jo, Function<EptTemplateSubs, T> func) {
        // 使用默认模版
        if (ref == null) return func.apply(jo);

        // 切换模版列表
        Map<String, EptTemplateSubs> rMap = new HashMap<>();

        LambdaQueryWrapper<EptThemeComponent> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptThemeComponent::getRef).eq(EptThemeComponent::getComponentId, jo.getId());
        EptThemeComponent one = componentMapper.selectOne(wrapper);

        if (one != null && one.getRef() != null) {
            List<JSONObject> list = one.getRef().toJavaList(JSONObject.class);
            RedisCacheManage<EptThemeComponent> cacheManage = new RedisCacheManage<>(RedisKey.JSON_REF_COMPONENT_DATA, redisCacheService);
            for (JSONObject object : list) {
                Long id = object.getLong("template");
                if (id == null) continue;
                EptTemplateSubs cache = cacheManage.readCache(id, componentMapper, EptThemeComponent::getComponents, t -> t.getObject("stage", EptTemplateSubs.class));
                if (cache == null) continue;
                rMap.put(object.getString("param"), cache);
            }
        }

        final String STOCK = "stock", SALE = "salePrice", MEMBER = "memberPrice";
        // 库存模版
        if (rMap.containsKey(STOCK) && ref.getStock() != null && ref.getStock() == 0) {
            return func.apply(rMap.get(STOCK));
        }
        BigDecimal zero = new BigDecimal("0.00");
        // 促销模版
        if (rMap.containsKey(SALE) && ref.getSalePrice() != null && !ref.getSalePrice().equals(zero)) {
            try {
                Date begin = DateTimeUtils.parseDate(ref.getPromotionBegin());
                Date end = DateTimeUtils.parseDate(ref.getPromotionEnd());
                Date now = new Date();
                if ((begin == null || end == null) || (begin.before(now) && end.after(now))) {
                    return func.apply(rMap.get(SALE));
                }
            } catch (ParseException ignored) {
                log.warn("Date parseException: {}", ref);
            }
        }
        // 会员模版
        if (rMap.containsKey(MEMBER) && ref.getMemberPrice() != null && !ref.getMemberPrice().equals(zero)) {
            return func.apply(rMap.get(MEMBER));
        }
        // 默认模版
        return func.apply(jo);
    }
}
