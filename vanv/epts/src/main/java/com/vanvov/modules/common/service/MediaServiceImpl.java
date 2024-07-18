package com.vanvov.modules.common.service;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.enums.TriggerType;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.DateTimeUtils;
import com.vanvov.common.utils.paint.ImageUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.modules.common.domain.*;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.common.utils.GoodsUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.device.domain.EptMediaDevice;
import com.vanvov.modules.device.mapper.EptMediaDeviceMapper;
import com.vanvov.modules.device.service.IEptMediaDeviceService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.mapper.EptGoodsMapper;
import com.vanvov.modules.queue.domain.EptMediaQueue;
import com.vanvov.modules.queue.service.IEptMediaQueueService;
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

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.List;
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
    private final VanvConfig config;
    private final EptGoodsMapper goodsMapper;
    private final EptTemplateMapper templateMapper;
    private final EptMediaDeviceMapper mediaDeviceMapper;
    private final EptThemeComponentMapper componentMapper;
    private final EptThemeTemplateMapper themeTemplateMapper;
    private final GoodsUtils goodsUtils;
    private final IEptMediaQueueService mediaQueueService;
    private final ScheduledExecutorService executorService;
    private final IModuleService iModuleService;
    private final RedisCacheService redisCacheService;

    @Override
    public void render(EptThemeTemplate theme, ModuleConfigure configure, EptMediaDevice... devices) {
        if (devices == null || devices.length == 0) return;

        int width = theme.getWidth();
        int height = theme.getHeight();

        RedisCacheManage<EptThemeComponent> manage = new RedisCacheManage<>(RedisKey.JSON_REF_COMPONENT_DATA, redisCacheService);
        // 组件
        List<EptThemeAssembly> components = theme.getImage().toJavaList(EptThemeAssembly.class).stream().sorted(Comparator.comparing(EptThemeAssembly::getZ)).collect(Collectors.toList());
        // 背景
        BufferedImage background = StrUtils.isURL(theme.getBackground()) ? ImageUtils.readImageSrc(theme.getBackground(), 1280) : null;
        // 边框
        BufferedImage texture = StrUtils.isURL(theme.getTexture()) ? ImageUtils.readImageSrc(theme.getTexture(), 1280) : null;
        // 各设备多线程执行
        for (EptMediaDevice device : devices) {
            // 绑定的商品
            List<JSONObject> objects = device.getRef().toJavaList(JSONObject.class);

            Map<String, Long> tMap = objects.stream().collect(Collectors.toMap(t -> t.getString("label"), t -> t.getLongValue("value", -1L)));
            executorService.schedule(() -> {
                try {
                    // 组件层
                    BufferedImage bucket = ImageUtils.createAlphaBufferImage(theme.getWidth(), theme.getHeight());
                    Graphics g2d = bucket.getGraphics();

                    int offsetXV = 0, offsetYV = 0, widthV = 0, heightV = 0;

                    List<JSONObject> videos = new ArrayList<>();

                    boolean player = false;
                    List<String> videoUri = new ArrayList<>();
                    char ch = 'a';
                    for (EptThemeAssembly component : components) {
                        Long goodsId = tMap.get("" + ch);
                        ch += 1;
                        // 根据策略切换模版
                        EptTemplateSubs subs = manage.readCache(component.getTemplateId(), componentMapper, EptThemeComponent::getComponents, t -> t.getObject("stage", EptTemplateSubs.class));
                        // 根据策略切换模版
                        EptTemplateSubs cache = refTemplate(goodsMapper.selectById(goodsId), subs, t -> t);
                        BufferedImage buffer = iModuleService.component(cache, goodsId, true, t -> t, videoUri::add);

                        g2d.drawImage(buffer, component.getX(), component.getY(), null);
                        // 视频组件
                        EptAttribute attribute = cache.getSubs().get(0).getAttributes().get(0);
                        if (attribute.getType().contains("video")) {
                            // 视频组件x轴
                            offsetXV = component.getX() + attribute.getX();
                            // 视频组件y轴
                            offsetYV = component.getY() + attribute.getY();
                            // 视频组件宽度
                            widthV = component.getWidth();
                            // 视频组件高度
                            heightV = component.getHeight();
                            if ("d-video".equals(attribute.getType())) {
                                player = true;
                            }
                            // 静态视频
                            if ("video".equals(attribute.getType())) {
                                ObjectMeta meta = iModuleService.objectMeta(attribute.getSrc());
                                if (meta == null) continue;
                                JSONObject video = new JSONObject();
                                // 视频md5
                                video.put("md5", meta.getMd5());
                                // 视频URL
                                video.put("url", meta.getUrl());
                                // 文件大小
                                video.put("length", meta.getLength());
                                // 文件格式
                                video.put("format", meta.getFormat());

                                videos.add(video);
                            }
                        }
                    }

                    if (player) {
                        for (String string : videoUri) {
                            ObjectMeta meta = iModuleService.objectMeta(string);
                            if (meta == null) continue;
                            JSONObject video = new JSONObject();
                            // 视频md5
                            video.put("md5", meta.getMd5());
                            // 视频URL
                            video.put("url", meta.getUrl());
                            // 文件大小
                            video.put("length", meta.getLength());
                            // 文件格式
                            video.put("format", meta.getFormat());

                            videos.add(video);
                        }
                    }

                    g2d.dispose();

                    // 预览图
                    BufferedImage prev = ImageUtils.createAlphaBufferImage(theme.getWidth(), theme.getHeight());
                    Graphics graphics = prev.createGraphics();
                    // 背景
                    if (background != null) {
                        graphics.drawImage(background, 0, 0, null);
                    }
                    // 边框
                    if (texture != null) {
                        graphics.drawImage(texture, 0, 0, null);
                    }
                    // 组件
                    graphics.drawImage(bucket, 0, 0, null);
                    graphics.dispose();

                    // 绑定的商品
                    Map<String, Object> refGoods = goodsUtils.refGoods(goodsMapper.selectById(tMap.get("a")));

                    String format = "png";
                    // 绝对路径
                    String path = VanvConfig.getTemplateTagPath();
                    // 相对路径
                    String rPath = FileUtils.relativePath(path, VanvConfig.getProfile());

                    try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                        // 视频区域设置为透明
                        if (!videos.isEmpty()) {
                            Color color = new Color(0, 0, 0, 0);
                            for (int x = 0; x < widthV; x++) {
                                for (int y = 0; y < heightV; y++) {
                                    int offsetX = x + offsetXV;
                                    int offsetY = y + offsetYV;
                                    bucket.setRGB(offsetX, offsetY, color.getRGB());
                                }
                            }
                        }
                        // 组件层
                        ImageIO.write(bucket, format, output);
                        String uri = iModuleService.bufferImageToURL(config.isOss(), false, output.toByteArray(), path, rPath, device.getMediaId() + "_cc", format, string -> config.isOss() ? string : VanvConfig.getHttpPre() + string);
                        // 预览图
                        output.reset();
                        ImageIO.write(prev, format, output);
                        String prevUrl = iModuleService.bufferImageToURL(config.isOss(), false, output.toByteArray(), path, rPath, device.getMediaId(), format, string -> config.isOss() ? string : VanvConfig.getHttpPre() + string);

                        // 响应内容
                        JSONArray resp = new JSONArray();
                        // 背景层、纹理层、编辑层
                        String[] strings = new String[]{theme.getBackground(), theme.getTexture(), uri};

                        // 图片
                        for (int i = 0; i < strings.length; i++) {
                            ObjectMeta meta = iModuleService.objectMeta(strings[i]);
                            if (meta == null) continue;

                            JSONObject layer = new JSONObject();
                            layer.put("order", i + 1);
                            layer.put("offsetX", 0);
                            layer.put("offsetY", 0);
                            layer.put("width", width);
                            layer.put("height", height);
                            layer.put("format", meta.getFormat());
                            layer.put("md5", meta.getMd5());
                            layer.put("length", meta.getLength());
                            layer.put("url", meta.getUrl());
                            resp.add(layer);
                        }
                        // 视频
                        if (!videos.isEmpty()) {
                            JSONObject layer = new JSONObject();
                            layer.put("order", resp.size() + 1);
                            layer.put("offsetX", offsetXV);
                            layer.put("offsetY", offsetYV);
                            layer.put("width", widthV);
                            layer.put("height", heightV);
                            layer.put("format", "VIDEO");
                            layer.put("videos", videos);
                            resp.add(layer);
                        }
                        // 下发状态&下发数据&各数据md5值
                        LambdaUpdateWrapper<EptMediaDevice> wrapper = new LambdaUpdateWrapper<>();
                        int nLast = device.getNLast() + 1;
                        wrapper.set(EptMediaDevice::getTemplateId, theme.getThemeId())
                                .set(EptMediaDevice::getUri, prevUrl)
                                .set(EptMediaDevice::getResp, resp.toString())
                                .set(EptMediaDevice::getStatus, OnlineStatus.ON_LINE)
                                .set(EptMediaDevice::getNLast, nLast < 0x80 ? nLast : 0x01)
                                .eq(EptMediaDevice::getMediaId, device.getMediaId());
                        if (mediaDeviceMapper.update(wrapper) == 0) {
                            log.error("TEMPLATE RENDER: [{}] 更新失败", device.getMediaId());
                            return;
                        }
                        // 队列ID
                        long queueId = StrUtils.snowId();
                        EptMediaQueue media = new EptMediaQueue();
                        // 任务ID
                        media.setQueueId(queueId);
                        // LCD编码
                        media.setMediaId(device.getMediaId());
                        // 商品ID
                        media.setGoodsId((Long) refGoods.get("goodsId"));
                        // 商品条码
                        media.setBarCode((String) refGoods.get("barCode"));
                        // 商品名称
                        media.setGoodsName((String) refGoods.get("goodsName"));
                        // 商品零售价
                        media.setRetailPrice((BigDecimal) refGoods.get("retailPrice"));
                        // 下发门店
                        media.setDeptId(device.getDeptId());
                        // 下发尺寸
                        media.setResolutionId(device.getResolutionId());
                        // 下发时间
                        media.setSendTime(new Date());
                        // 下发类型
                        media.setTriggerType(configure.getTrigger());
                        // 数据版本
                        media.setNLast(nLast);
                        // 状态
                        media.setStatus(QueueStatus.UPDATING);
                        if (!mediaQueueService.save(media)) {
                            log.error("LCD下发任务存储失败 {} : {}", device.getMediaId(), refGoods.get("goodsName"));
                        }
                    } catch (IOException e) {
                        log.error("RGB IMAGE WRITE TO BYTES ERROR!", e);
                    }
                } catch (RuntimeException e) {
                    log.error("Device image draw error!", e);
                }
            }, 500, TimeUnit.MILLISECONDS);
        }
    }

    @Override
    public void branch(ModuleConfigure configure, SFunction<EptMediaDevice, ?> column, Object... objects) {
        if (objects == null || objects.length == 0) {
            return;
        }
        executorService.schedule(() -> {
            LambdaQueryWrapper<EptMediaDevice> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(column != null && objects.length == 1, column, objects[0]).in(column != null && objects.length > 1, column, objects)
                    // 非模板市场模版
                    .ne(EptMediaDevice::getTemplateId, 0)
                    // 模版ID不能为NULL
                    .isNotNull(EptMediaDevice::getTemplateId)
                    // JSON交集
                    .apply(configure.isProduct(), "JSON_OVERLAPS(JSON_EXTRACT(`ref`,'$[*].value'),JSON_ARRAY(" + Arrays.stream(objects).map(t -> "'" + t + "'").collect(Collectors.joining(",")) + "))");


            List<EptMediaDevice> devices = mediaDeviceMapper.selectList(wrapper);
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
                    render(theme, configure, entry.getValue().toArray(EptMediaDevice[]::new));
                }
            }

            List<EptMediaDevice> one = tMap.getOrDefault("ONE", new ArrayList<>());
            if (!one.isEmpty()) {
                // 触发下发商品集合
                if (configure.isProduct()) {
                    Set<Long> collected = Arrays.stream(objects).map(t -> (t instanceof Long) ? (Long) t : Long.valueOf(t.toString())).collect(Collectors.toSet());
                    configure.setSets(collected);
                }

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
            }
        }, 500, TimeUnit.MILLISECONDS);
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

        render(theme, new ModuleConfigure(TriggerType.TEMPLATE_UPDATE, StrUtils.snowId()), devices.toArray(EptMediaDevice[]::new));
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

            render(theme, configure, deviceList.toArray(EptMediaDevice[]::new));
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
