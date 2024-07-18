package com.vanvov.modules.device.service.impl;

import com.alibaba.fastjson2.*;
import com.aliyun.oss.OSS;
import com.aliyun.oss.model.CannedAccessControlList;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectResult;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.enums.OnlineStatus;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.enums.TriggerType;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.exception.CustomTipsException;
import com.vanvov.common.http.HttpHelper;
import com.vanvov.common.utils.AddressUtils;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.paint.ImageUtils;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.config.properties.AliProperties;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.annotation.Relations;
import com.vanvov.modules.common.domain.*;
import com.vanvov.modules.common.service.IMediaService;
import com.vanvov.modules.common.service.IModuleService;
import com.vanvov.modules.common.service.RedisCacheManage;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.common.utils.*;
import com.vanvov.modules.common.vo.DomainShift;
import com.vanvov.modules.device.domain.EptMediaDevice;
import com.vanvov.modules.device.mapper.EptMediaDeviceMapper;
import com.vanvov.modules.device.service.IEptMediaDeviceService;
import com.vanvov.modules.device.vo.EptBoundThemeVo;
import com.vanvov.modules.device.vo.EptMediaDeviceVo;
import com.vanvov.modules.firmware.domain.EptFirmware;
import com.vanvov.modules.firmware.service.IEptFirmwareService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.mapper.EptGoodsMapper;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.queue.domain.EptMediaQueue;
import com.vanvov.modules.queue.mapper.EptMediaQueueMapper;
import com.vanvov.modules.queue.service.IEptMediaQueueService;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.service.IEptStoreService;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.mapper.EptTemplateMapper;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.modules.theme.domain.EptThemeComponent;
import com.vanvov.modules.theme.domain.EptThemeTemplate;
import com.vanvov.modules.theme.mapper.EptThemeComponentMapper;
import com.vanvov.modules.theme.service.IEptThemeTemplateService;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.CropImageFilter;
import java.awt.image.FilteredImageSource;
import java.awt.image.ImageFilter;
import java.io.*;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.*;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author vanv
 * @version 1.0
 * @description LCD设备业务层处理
 * @date 2024-03-01
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class EptMediaDeviceServiceImpl extends ServiceImpl<EptMediaDeviceMapper, EptMediaDevice> implements IEptMediaDeviceService {
    private final VanvConfig config;

    private final AliProperties properties;

    private final TokenService tokenService;

    private final EptMediaQueueMapper eptMediaQueueMapper;

    private final IEptStoreService iEptStoreService;

    private final IEptGoodsService iEptGoodsService;

    private final IEptResolutionService iEptResolutionService;

    private final IEptThemeTemplateService iEptThemeTemplateService;

    private final IEptTemplateService iEptTemplateService;

    private final IEptFirmwareService iEptFirmwareService;

    private final EptTemplateMapper eptTemplateMapper;

    private final RedisCacheService redisCacheService;

    private final ScheduledExecutorService executorService;

    private final IModuleService iModuleService;

    private final IMediaService iMediaService;

    private final IEptMediaQueueService mediaQueueService;

    private final EptThemeComponentMapper componentMapper;

    private final EptGoodsMapper goodsMapper;

    private final GoodsUtils goodsUtils;

    /**
     * @param vo 查询参数
     */
    private void invokeParams(EptMediaDeviceVo vo) {
        String mType = vo.getMType();
        if (mType != null && (mType.contains("0") || mType.contains("5"))) {
            LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(EptGoods::getGoodsId).eq(mType.contains("5"), EptGoods::getBarCode, vo.getKeyword()).or().apply(mType.contains("0"), "instr(goods_name,{0}) > 0", vo.getKeyword());

            List<EptGoods> goods = iEptGoodsService.list(wrapper);
            String[] product = goods.stream().map(EptGoods::getGoodsId).filter(Objects::nonNull).distinct().map(String::valueOf).toArray(String[]::new);
            Map<String, Object> params = vo.getParams();
            params.put("products", product);
            vo.setParams(params);
        }
        // 设置查询门店ID
        vo.setDeptId(vo.getFilterId() == null ? vo.getDeptId() : vo.getFilterId());
    }

    /**
     * LCD设备 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue(children = true)
    @Override
    public IPage<EptMediaDeviceVo> mListPage(EptMediaDeviceVo vo) {
        IPage<EptMediaDeviceVo> page = new Page<>();
        if (vo == null) {
            vo = new EptMediaDeviceVo();
        }
        invokeParams(vo);
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptMediaDeviceVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @GenParamValue(children = true)
    @Override
    public List<EptMediaDeviceVo> mList(EptMediaDeviceVo vo) {
        if (vo == null) {
            vo = new EptMediaDeviceVo();
        }
        invokeParams(vo);
        List<EptMediaDeviceVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    @Override
    public boolean addVo(EptMediaDeviceVo vo, Class<EptMediaDevice> eptMediaDeviceClass) {
        LambdaQueryWrapper<EptResolution> wrapper = new LambdaQueryWrapper<>();
        // LCD型号
        wrapper.eq(EptResolution::getCode, "101").isNotNull(EptResolution::getCode);

        EptResolution r;
        if (StrUtils.isNewCodeRule(vo.getMediaId())) {
            Map<String, EptResolution> tables = iEptResolutionService.tables(wrapper, false);
            String key = vo.getMediaId().substring(3, 6);
            r = tables.get(key);
            if (r == null) throw new CustomI18nException("tag.parse.mode.failed", key);
        } else {
            r = iEptResolutionService.getById(vo.getResolutionId());
            if (r == null) throw new CustomI18nException("tag.size.unset", vo.getMediaId());
        }
        // 尺寸
        vo.setResolutionId(r.getResolutionId());
        return IEptMediaDeviceService.super.addVo(vo, eptMediaDeviceClass);
    }

    @Override
    public EptMediaDeviceVo getInfoByCode(HttpServletRequest request, String tagCode) {
        Long deptId = tokenService.getLoginUser(request).getUser().getDeptId();
        LambdaQueryWrapper<EptMediaDevice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptMediaDevice::getMediaId, tagCode).eq(EptMediaDevice::getDeptId, deptId);
        EptMediaDevice device = baseMapper.selectOne(wrapper);
        if (device == null) {
            throw new CustomI18nException("data.queue.empty", tagCode);
        }
        EptMediaDeviceVo obj = CglibBeanCopierUtils.copyProperties(device, EptMediaDeviceVo.class);

        String photo = obj.getUri();
        if (photo == null || photo.isEmpty() || "#".equals(photo)) {
            obj.setUri(null);
        } else {
            obj.setUri(StrUtils.preUrlReplace(VanvConfig.getHttpPre(), photo));
        }
        return obj;
    }

    @Override
    public void boundTemplate(HttpServletRequest request, HttpServletResponse resp) {
        try (OutputStream out = resp.getOutputStream()) {
            final Locale locale = tokenService.getBrowseLocale(request);
            String name = MessageUtils.message("lcd.batch.bind.file", locale);

            // 表头
            List<List<String>> strings = RefUtils.refColumnsList(EptMediaDeviceVo.class, Relations.class, locale);
            Map<Integer, String[]> map = new HashMap<>();
            byte[] bytes = EasyExcelUtils.exportExcel(name, strings, map);

            resp.setContentType("application/octet-stream;charset=utf-8");
            resp.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(String.format("%s_%s.xlsx", name, RandomStringUtils.randomNumeric(5)), StandardCharsets.UTF_8));
            resp.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
            out.write(bytes);
            out.flush();
        } catch (IOException e) {
            throw new CustomI18nException("poi.sheet.write.err", e);
        }
    }

    @Override
    public void bound(EptMediaDeviceVo vo) {
        String mediaId = vo.getMediaId();
        LambdaQueryWrapper<EptMediaDevice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptMediaDevice::getMediaId, mediaId);
        EptMediaDevice device = baseMapper.selectOne(wrapper);

        if (device == null) {
            throw new CustomI18nException("data.queue.empty", mediaId);
        }

        JSONArray refs = vo.getRef() == null ? new JSONArray() : vo.getRef();
        // 更新价签
        LambdaUpdateWrapper<EptMediaDevice> uWrapper = new LambdaUpdateWrapper<>();
        uWrapper.set(EptMediaDevice::getRef, refs.toJSONString(JSONWriter.Feature.WriteNullStringAsEmpty)).eq(EptMediaDevice::getMediaId, mediaId);

        // 未绑定模版
        if (device.getTemplateId() == null && vo.getTemplateId() == null) {
            List<EptTemplate> templates = iEptTemplateService.list(new LambdaQueryWrapper<EptTemplate>()
                    .select(EptTemplate::getTemplateId, EptTemplate::getCreateTime)
                    .eq(EptTemplate::getResolutionId, device.getResolutionId())
                    .eq(EptTemplate::getMajor, "0")
                    .eq(EptTemplate::getDeptId, device.getDeptId()));
            Long templateId = templates.stream().max(Comparator.comparing(EptTemplate::getCreateTime)).map(EptTemplate::getTemplateId).orElse(null);
            uWrapper.set(EptMediaDevice::getTemplateId, templateId);
        } else {
            uWrapper.set(vo.getTemplateId() != null, EptMediaDevice::getTemplateId, vo.getTemplateId());
        }

        if (!update(uWrapper)) {
            throw new CustomI18nException("tag.goods.bind.failed");
        }
        iMediaService.branch(new ModuleConfigure(TriggerType.BIND, StrUtils.snowId()), EptMediaDevice::getMediaId, mediaId);
    }

    @SneakyThrows
    @Override
    public String render(EptThemeTemplate theme) {
        RedisCacheManage<EptThemeComponent> manage = new RedisCacheManage<>(RedisKey.JSON_REF_COMPONENT_DATA, redisCacheService);
        // 组件
        List<EptThemeAssembly> components = theme.getImage().toJavaList(EptThemeAssembly.class).stream().sorted(Comparator.comparing(EptThemeAssembly::getZ)).collect(Collectors.toList());
        // 背景
        BufferedImage background = StrUtils.isURL(theme.getBackground()) ? ImageUtils.readImageSrc(theme.getBackground(), 1280) : null;
        // 边框
        BufferedImage texture = StrUtils.isURL(theme.getTexture()) ? ImageUtils.readImageSrc(theme.getTexture(), 1280) : null;
        // 各设备多线程执行
        BufferedImage prev = ImageUtils.createAlphaBufferImage(theme.getWidth(), theme.getHeight());
        Graphics g2d = prev.getGraphics();
        // 背景
        if (background != null) {
            g2d.drawImage(background, 0, 0, null);
        }
        // 边框
        if (texture != null) {
            g2d.drawImage(texture, 0, 0, null);
        }
        // 绘制各个组件
        for (EptThemeAssembly component : components) {
            EptTemplateSubs cache = manage.readCache(component.getTemplateId(), componentMapper, EptThemeComponent::getComponents, t -> t.getObject("stage", EptTemplateSubs.class));
            BufferedImage buffer = iModuleService.component(cache, null, false, t -> t, null);
            g2d.drawImage(buffer, component.getX(), component.getY(), null);
        }
        g2d.dispose();

        // 绝对路径
        String path = VanvConfig.getTemplateTagPath();
        // 相对路径
        String rPath = FileUtils.relativePath(path, VanvConfig.getProfile());
        String format = "png";
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            ImageIO.write(prev, format, output);
            return iModuleService.bufferImageToURL(config.isOss(), false, output.toByteArray(), path, rPath, theme.getThemeId(), format, string -> config.isOss() ? string : VanvConfig.getHttpPre() + string);
        }
    }

    @Override
    public void publicize(@NotNull String name, int width, int height, List<ObjectMeta> metaList, String type, Set<String> objects) {
        if (!"3".equals(type) && objects.isEmpty()) {
            log.warn("{} Not found device. {} => {}", name, type, objects);
            return;
        }

        LambdaQueryWrapper<EptMediaDevice> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(EptMediaDevice::getFwVersion)
                .isNotNull(EptMediaDevice::getResp)
                .last(" AND INET_ATON(fw_version) >= INET_ATON('1.3.0')");

        if ("0".equals(type)) {
            List<String> strings = new ArrayList<>(objects);
            wrapper.eq(strings.size() == 1, EptMediaDevice::getMediaId, strings.get(0)).in(strings.size() > 1, EptMediaDevice::getMediaId, strings);
        } else if ("2".equals(type)) {
            String string = String.join(",", objects);
            // FIND_IN_SET('分组',`groups`)
            // groups REGEXP REPLACE('A组,B组',',','|')
            wrapper.isNotNull(EptMediaDevice::getLabel).apply(" REGEXP REPLACE(" + string + ")");
        }

        List<EptMediaDevice> devices = baseMapper.selectList(wrapper);
        if (devices == null || devices.isEmpty()) {
            log.warn("Not ref device. {} => {}", type, objects);
            return;
        }

        Map<String, List<ObjectMeta>> mMeta = metaList.stream().filter(t -> StrUtils.isURL(t.getUrl())).collect(Collectors.groupingBy(t -> "MP4".equalsIgnoreCase(t.getFormat()) || "AVI".equalsIgnoreCase(t.getFormat()) ? "VIDEO" : "IMAGE"));

        JSONArray resp = new JSONArray();
        // 广告图片
        for (ObjectMeta meta : mMeta.getOrDefault("IMAGE", new ArrayList<>())) {
            if (meta == null) continue;
            JSONObject layer = new JSONObject();
            layer.put("offsetX", 0);
            layer.put("offsetY", 0);
            layer.put("width", width);
            layer.put("height", height);
            layer.put("format", meta.getFormat());
            layer.put("md5", meta.getMd5());
            layer.put("length", meta.getLength());
            layer.put("url", meta.getUrl());
            layer.put("second", meta.getSecond());
            resp.add(layer);
        }

        // 广告视频
        List<JSONObject> videos = new ArrayList<>();
        for (ObjectMeta meta : mMeta.getOrDefault("VIDEO", new ArrayList<>())) {
            if (meta == null) continue;
            JSONObject t = new JSONObject();
            // 视频md5
            t.put("md5", meta.getMd5());
            // 视频URL
            t.put("url", meta.getUrl());
            // 文件大小
            t.put("length", meta.getLength());
            // 文件格式
            t.put("format", meta.getFormat());
            // 时长
            t.put("second", meta.getSecond());
            videos.add(t);
        }
        if (!videos.isEmpty()) {
            JSONObject layer = new JSONObject();
            layer.put("offsetX", 0);
            layer.put("offsetY", 0);
            layer.put("width", width);
            layer.put("height", height);
            layer.put("format", "VIDEO");
            layer.put("videos", videos);

            resp.add(layer);
        }

        String string = resp.toJSONString();
        List<EptMediaDevice> deviceList = devices.stream().peek(t -> {
            int nLast = t.getNLast() + 1;
            t.setNLast(nLast < 0x80 ? nLast : 0x01);
            t.setPublish(string);
        }).collect(Collectors.toList());

        // 更新到广告
        if (updateBatchById(deviceList)) {
            List<EptMediaQueue> queueList = deviceList.stream().map(device -> {
                // 队列ID
                long queueId = StrUtils.snowId();
                EptMediaQueue media = new EptMediaQueue();
                // 任务ID
                media.setQueueId(queueId);
                // LCD编码
                media.setMediaId(device.getMediaId());
                // 商品ID
                media.setGoodsId(null);
                // 商品条码
                media.setBarCode(null);
                // 商品名称
                media.setGoodsName(null);
                // 商品零售价
                media.setRetailPrice(null);
                // 下发门店
                media.setDeptId(device.getDeptId());
                // 下发尺寸
                media.setResolutionId(device.getResolutionId());
                // 下发时间
                media.setSendTime(new Date());
                // 下发类型
                media.setTriggerType(TriggerType.TIMER_UPDATE);
                // 数据版本
                media.setNLast(device.getNLast());
                // 状态
                media.setStatus(QueueStatus.UPDATING);
                return media;
            }).collect(Collectors.toList());

            if (!mediaQueueService.saveBatch(queueList)) {
                log.error("LCD下发任务存储失败 {}", queueList.size());
            }
        }
    }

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
                        EptTemplateSubs cache = iMediaService.refTemplate(goodsMapper.selectById(goodsId), subs, t -> t);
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
                        if (baseMapper.update(wrapper) == 0) {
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
    public void bound(EptBoundThemeVo vo) {
        // 查询主题
        EptThemeTemplate theme = iEptThemeTemplateService.getById(vo.getThemeId());
        if (theme == null) {
            throw new CustomTipsException("Not found theme [" + vo.getThemeId() + "]");
        }
        // 查询设备
        LambdaQueryWrapper<EptMediaDevice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptMediaDevice::getMediaId, vo.getMediaId());
        EptMediaDevice device = baseMapper.selectOne(wrapper);
        if (device == null) {
            throw new CustomTipsException("Not found device [" + vo.getMediaId() + "]");
        }

        List<EptThemeAssembly> components = vo.getComponents().stream().sorted(Comparator.comparing(EptThemeAssembly::getZ)).collect(Collectors.toList());

        JSONArray list = new JSONArray();
        char ch = 'a';
        String path = "{\"label\":\"\",\"value\":\"\"}";
        for (EptThemeAssembly t : components) {
            Long[] productIds = t.getProductIds();
            JSONObject object = JSON.parseObject(path);
            JSONPath.set(object, "$.label", ch);
            JSONPath.set(object, "$.value", productIds == null || productIds.length == 0 ? "" : "" + productIds[0]);
            list.add(object);
            ch += 1;
        }
        device.setRef(list);

        if (!list.isEmpty()) {
            LambdaUpdateWrapper<EptMediaDevice> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.set(EptMediaDevice::getRef, list.toString()).eq(EptMediaDevice::getMediaId, device.getMediaId());
            baseMapper.update(updateWrapper);
        }
        render(theme, new ModuleConfigure(TriggerType.BIND, StrUtils.snowId()), device);
    }

    @GenParamValue
    @Override
    public void unbound(EptMediaDeviceVo vo) {
        EptMediaDevice device = baseMapper.selectOne(new LambdaQueryWrapper<EptMediaDevice>().eq(EptMediaDevice::getMediaId, vo.getMediaId()));
        if (device == null) {
            throw new CustomI18nException("lcd.unknown.id", vo.getMediaId());
        }

        if (!Objects.equals(vo.getDeptId(), device.getDeptId())) {
            throw new CustomI18nException("sys.no.permission", vo.getMediaId());
        }

        LambdaUpdateWrapper<EptMediaDevice> wrapper = new LambdaUpdateWrapper<>();
        wrapper.set(EptMediaDevice::getTemplateId, null).set(EptMediaDevice::getRef, null).eq(EptMediaDevice::getMediaId, device.getMediaId());

        if (baseMapper.update(wrapper) == 0) {
            throw new CustomI18nException();
        }
    }

    /**
     * @param to           转入门店
     * @param serializable 转入标签
     */
    @Override
    public int refModify(Long to, String[] serializable) {
        if (serializable == null || serializable.length == 0) return 0;
        if (RefUtils.refObject(this, EptMediaDevice::getDeptId, to, EptMediaDevice::getMediaId, serializable, true, null)) {
            // 解除模版绑定
            RefUtils.refObject(this, EptMediaDevice::getTemplateId, null, EptMediaDevice::getMediaId, serializable);
            // 多商品关系解除
            RefUtils.refObject(this, EptMediaDevice::getRef, null, EptMediaDevice::getMediaId, serializable);
            return serializable.length;
        }
        return 0;
    }

    /**
     * @param from 转出门店
     * @param to   转入门店
     */
    @Override
    public int refModify(Long from, Long to) {
        LambdaQueryWrapper<EptMediaDevice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptMediaDevice::getDeptId, from);
        return refModify(to, list(wrapper).stream().map(EptMediaDevice::getMediaId).toArray(String[]::new));
    }

    /**
     * 回收指定ID
     *
     * @param serializable 转入价签
     */
    @Override
    public int recover(String[] serializable) {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        Long deptId = loginUser.getUser().getDeptId();
        return refModify(deptId, serializable);
    }

    /**
     * 回收指定门店的ID
     *
     * @param from 转出门店ID
     */
    @Override
    public int recover(Long from) {
        LambdaQueryWrapper<EptMediaDevice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptMediaDevice::getDeptId, from);
        return recover(list(wrapper).stream().map(EptMediaDevice::getMediaId).toArray(String[]::new));
    }

    @Override
    public int refDevices(byte[] bytes) {
        final LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());
        final Locale locale = tokenService.getBrowseLocale(loginUser);
        // 当前用户门店ID
        Long deptId = loginUser.getUser().getDeptId();

        List<EptMediaDeviceVo> list = RefUtils.refExcel2Object(EptMediaDeviceVo.class, Relations.class, bytes, locale);
        // 主题/模板ID
        Set<Long> themeIds = list.stream().map(EptMediaDeviceVo::getTemplateId).filter(Objects::nonNull).collect(Collectors.toSet());
        // 主题/模板名称
        Set<String> themeNames = list.stream().map(EptMediaDeviceVo::getTemplateName).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
        // 商品
        List<String> goods = list.stream().map(EptMediaDeviceVo::getBarcode).filter(Objects::nonNull).flatMap(strings -> {
            if (strings.contains(",")) return Arrays.stream(strings.split(","));
            return Stream.of(strings);
        }).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());

        // 主题
        Map<String, Long> mTheme = new HashMap<>();
        // 模板
        Map<String, Long> mTemplate = new HashMap<>();
        // 门店商品
        Map<String, Long> mGoods = new HashMap<>();
        // 共享商品
        Map<String, Long> sGoods = new HashMap<>();

        // 查询主题/模板
        if (!themeIds.isEmpty() || !themeNames.isEmpty()) {
            // 主题
            LambdaQueryWrapper<EptThemeTemplate> hWrapper = new LambdaQueryWrapper<>();
            hWrapper.select(EptThemeTemplate::getThemeId, EptThemeTemplate::getThemeName)
                    .eq(EptThemeTemplate::getDeptId, deptId)
                    .and(wr -> wr.in(!themeIds.isEmpty(), EptThemeTemplate::getThemeId, themeIds).or().in(!themeNames.isEmpty(), EptThemeTemplate::getThemeName, themeNames));

            iEptThemeTemplateService.list(hWrapper).stream().filter(t -> StringUtils.isNotBlank(t.getThemeName())).forEach(t -> mTheme.put(t.getThemeName().strip(), t.getThemeId()));

            // LCD尺寸
            LambdaQueryWrapper<EptResolution> rWrapper = new LambdaQueryWrapper<>();
            rWrapper.select(EptResolution::getResolutionId, EptResolution::getCode).eq(EptResolution::getCode, "101");
            List<Long> resolutions = iEptResolutionService.tables(rWrapper).values().stream().map(EptResolution::getResolutionId).collect(Collectors.toList());

            LambdaQueryWrapper<EptTemplate> tWrapper = new LambdaQueryWrapper<>();
            tWrapper.select(EptTemplate::getTemplateId, EptTemplate::getTemplateName, EptTemplate::getAlias)
                    .eq(EptTemplate::getMajor, "0")
                    .in(!resolutions.isEmpty(), EptTemplate::getResolutionId, resolutions)
                    // 查询本门店模板
                    .eq(EptTemplate::getDeptId, deptId)
                    .and(wr -> wr.in(!themeIds.isEmpty(), EptTemplate::getTemplateId, themeIds).or().in(!themeNames.isEmpty(), EptTemplate::getTemplateName, themeNames));

            iEptTemplateService.list(tWrapper).stream().filter(t -> StringUtils.isNotBlank(t.getTemplateName())).forEach(t -> mTemplate.put(t.getTemplateName().strip(), t.getTemplateId()));
        }

        // 上层门店ID
        Long parentId = iEptStoreService.parent(deptId);

        if (!goods.isEmpty()) {
            LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(EptGoods::getGoodsId, EptGoods::getBarCode, EptGoods::getSku)
                    // 本门店商品
                    .eq(EptGoods::getDeptId, deptId)
                    .in(EptGoods::getBarCode, goods)
                    .isNotNull(EptGoods::getBarCode);

            mGoods.putAll(iEptGoodsService.list(wrapper).stream().collect(Collectors.toMap(EptGoods::getBarCode, EptGoods::getGoodsId, (v1, v2) -> v1)));

            LambdaQueryWrapper<EptGoods> sWrapper = new LambdaQueryWrapper<>();
            sWrapper.select(EptGoods::getGoodsId, EptGoods::getBarCode, EptGoods::getSku)
                    // 共享商品
                    .eq(EptGoods::getShare, "1")
                    .eq(EptGoods::getDeptId, parentId == null ? -1L : parentId)
                    .in(EptGoods::getBarCode, goods)
                    .isNotNull(EptGoods::getBarCode);

            sGoods.putAll(iEptGoodsService.list(sWrapper).stream().collect(Collectors.toMap(EptGoods::getBarCode, EptGoods::getGoodsId, (v1, v2) -> v1)));
        }

        // 门店可用主题ID
        LambdaQueryWrapper<EptThemeTemplate> sWrapper = new LambdaQueryWrapper<>();
        sWrapper.select(EptThemeTemplate::getThemeId)
                .eq(EptThemeTemplate::getThemeId, deptId);

        // 门店可用模板ID
        LambdaQueryWrapper<EptTemplate> tWrapper = new LambdaQueryWrapper<>();
        tWrapper.select(EptTemplate::getTemplateId)
                .eq(EptTemplate::getDeptId, deptId)
                .or().eq(EptTemplate::getDeptId, parentId);

        // 门店所有设备
        LambdaQueryWrapper<EptMediaDevice> dWrapper = new LambdaQueryWrapper<>();
        dWrapper.select(EptMediaDevice::getMediaId, EptMediaDevice::getTemplateId, EptMediaDevice::getFwVersion)
                .eq(EptMediaDevice::getDeptId, deptId);

        List<EptMediaDevice> devices = baseMapper.selectList(dWrapper);
        if (devices == null || devices.isEmpty()) return 0;
        // 设备
        Map<String, Long> mDevices = devices.stream().collect(Collectors.toMap(EptMediaDevice::getMediaId, t -> StrUtils.version2integer(t.getFwVersion())));
        // 已绑定的模板
        Map<String, Long> mDeviceTemplate = devices.stream().filter(t -> t.getTemplateId() != null).collect(Collectors.toMap(EptMediaDevice::getMediaId, EptMediaDevice::getTemplateId, (v1, v2) -> v1));
        // 新版
        Long integer = StrUtils.version2integer("1.3.0");
        Object[] objects = list.parallelStream().filter(t -> mDevices.containsKey(t.getMediaId())).map(t -> {
            // 绑定主题/模板
            Long id = t.getTemplateId();
            // 查找主题
            String name = t.getTemplateName();
            Long template;
            if (mDevices.get(t.getMediaId()) >= integer) {
                template = mTheme.containsValue(id) ? id : mTheme.getOrDefault(name, mDeviceTemplate.get(t.getMediaId()));
            } else {
                template = mTemplate.containsValue(id) ? id : mTemplate.getOrDefault(name, mDeviceTemplate.get(t.getMediaId()));
            }

            // 商品绑定
            List<JSONObject> ref = new ArrayList<>();
            String[] barcode = t.getBarcode() == null ? new String[0] : t.getBarcode().split(",");
            char ch = 'a';
            String path = "{\"label\":\"\",\"value\":\"\"}";
            for (String value : barcode) {
                JSONObject object = JSON.parseObject(path);

                JSONPath.set(object, "$.label", ch);
                JSONPath.set(object, "$.value", "" + ("Y".equalsIgnoreCase(t.getShare()) ? sGoods.get(value) : mGoods.get(value)));
                ref.add(object);
                ch += 1;
            }

            LambdaUpdateWrapper<EptMediaDevice> wrapper = new LambdaUpdateWrapper<>();
            wrapper.set(EptMediaDevice::getTemplateId, template)
                    .set(EptMediaDevice::getRef, JSON.toJSONString(ref, JSONWriter.Feature.WriteNullStringAsEmpty))
                    .eq(EptMediaDevice::getMediaId, t.getMediaId());

            return baseMapper.update(wrapper) > 0 ? t.getMediaId() : null;
        }).filter(Objects::nonNull).distinct().toArray(Object[]::new);

        if (objects.length > 0) {
            iMediaService.branch(new ModuleConfigure(TriggerType.BIND, StrUtils.snowId()), EptMediaDevice::getMediaId, objects);
        }
        return objects.length;
    }

    /**
     * EXCEL入库
     *
     * @param bytes 字节流
     */
    @SneakyThrows
    @Override
    public Object warehouse(byte[] bytes, LoginUser user) {
        if (!user.hasAnyRole("admin", "common", "manager")) {
            throw new CustomI18nException("user.access.denied");
        }
        List<Map<String, String>> list = EasyExcelUtils.parseExcel(bytes);
        Locale locale = tokenService.getBrowseLocale();
        final String code = MessageUtils.message(locale, "poi.head.lcd.code");
        // 待入库价签
        List<String> strings = list.stream().map(t -> t.get(code)).collect(Collectors.toList());
        // 已存在价签
        Set<String> devices = lambdaQuery().select(EptMediaDevice::getMediaId).list().stream().map(t -> StrUtils.subAfterStr(t.getMediaId().strip(), 10)).collect(Collectors.toSet());
        // 尺寸
        LambdaQueryWrapper<EptResolution> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptResolution::getCode, "101").isNotNull(EptResolution::getCode);
        Map<String, EptResolution> tables = iEptResolutionService.tables(wrapper, true);
        // 型号匹配
        tables.putAll(tables.values().stream().filter(t -> StringUtils.isNotBlank(t.getCode())).collect(Collectors.toMap(t -> String.format("%03d", Integer.parseInt(t.getCode())), t -> t, (v1, v2) -> v1)));

        int index = 2, exists = 0, unknown = 0;

        List<JSONObject> objects = new ArrayList<>();
        List<EptMediaDevice> deviceList = new ArrayList<>();
        for (String string : strings) {

            JSONObject object = new JSONObject();
            object.put("index", index++);

            if (devices.contains(StrUtils.subAfterStr(string, 10))) {
                exists++;
                object.put("name", string);
                object.put("msg", MessageUtils.message(locale, "shift.lcd.exists"));
                objects.add(object);
                continue;
            }
            // 判断尺寸
            if (!StrUtils.isNewCodeRule(string)) {
                unknown++;
                object.put("name", string);
                object.put("msg", MessageUtils.message(locale, "shift.lcd.invalid"));
                objects.add(object);
                continue;
            }
            String key = string.substring(3, 6);
            EptResolution r = tables.get(key);
            if (r == null) continue;

            EptMediaDevice device = new EptMediaDevice();
            // 标签编号
            device.setMediaId(string);
            // 尺寸
            device.setResolutionId(r.getResolutionId());
            // 标识
            device.setDeptId(0L);

            deviceList.add(device);
            // 加入已存储列表
            devices.add(StrUtils.subAfterStr(string, 10));
        }

        int sum = 0;
        if (!deviceList.isEmpty() && saveBatch(deviceList)) {
            sum += deviceList.size();
        }

        JSONObject jo = new JSONObject();
        jo.put("sum", strings.size());
        jo.put("suc", sum);
        jo.put("exists", exists);
        jo.put("unknown", unknown);
        jo.put("tips", objects);

        return jo;
    }

    /**
     * EXCEL转移
     *
     * @param bytes 字节流
     */
    @SneakyThrows
    @Override
    public Object shift(byte[] bytes, LoginUser user) {
        List<Map<String, String>> list = EasyExcelUtils.parseExcel(bytes);
        if (list.isEmpty()) {
            throw new CustomI18nException("poi.read.invalid");
        }
        // 表格数据转换
        Locale locale = tokenService.getBrowseLocale();
        final String code = MessageUtils.message(locale, "poi.head.lcd.code");
        final String no = MessageUtils.message(locale, "poi.head.store.no");

        List<DomainShift> maps = list.stream().map(t -> {
            String tagCode = t.get(code);
            String No = t.get(no);

            DomainShift tag = new DomainShift();
            tag.setTagCode(tagCode);
            tag.setStoreNo(No);
            return tag;
        }).collect(Collectors.toList());

        // 管理员类型
        final boolean hasAnyRole = user.hasAnyRole("admin", "common", "manager");
        // 允许操作的门店
        Map<String, Long> parents = iEptStoreService.parents(user);
        Map<Long, String> tParents = parents.entrySet().stream().collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey, (v1, v2) -> v1));
        // 标签ID
        List<EptMediaDevice> devices = lambdaQuery().select(EptMediaDevice::getMediaId, EptMediaDevice::getDeptId).in(EptMediaDevice::getMediaId, maps.stream().map(DomainShift::getTagCode).filter(StringUtils::isNotBlank).collect(Collectors.toSet())).list();
        Set<String> strings = devices.stream().map(EptMediaDevice::getMediaId).collect(Collectors.toSet());
        // 标签归属
        Map<String, String> tDept = devices.stream().collect(Collectors.toMap(EptMediaDevice::getMediaId, t -> {
            // 入库状态
            if (t.getDeptId() == null) return "Y";
            String string = tParents.get(t.getDeptId());
            return string == null ? (hasAnyRole ? "Y" : "") : string;
        }, (v1, v2) -> v1));

        // 转移列表
        Map<Long, List<String>> shift = new HashMap<>();

        int index = 2, unAuths = 0, unknown = 0;
        List<JSONObject> objects = new ArrayList<>();
        for (DomainShift t : maps) {

            JSONObject object = new JSONObject();
            object.put("index", index++);

            if (StringUtils.isBlank(t.getStoreNo())) {
                if (!hasAnyRole) {
                    object.put("msg", MessageUtils.message(locale, "shift.storeNo.null"));
                    objects.add(object);
                    continue;
                }
                // 设置为入库
                t.setStoreNo("Y");
            }

            if (StringUtils.isBlank(t.getTagCode())) {
                object.put("msg", MessageUtils.message(locale, "shift.lcd.null"));
                objects.add(object);
                continue;
            }

            // 有效标签判断
            if (!strings.contains(t.getTagCode())) {
                unknown++;
                object.put("name", t.getTagCode());
                object.put("msg", MessageUtils.message(locale, "shift.lcd.unknown"));
                objects.add(object);
                continue;
            }
            // 转入目标权限判断
            if (!parents.containsKey(t.getStoreNo())) {
                unAuths++;
                object.put("name", t.getStoreNo());
                object.put("msg", MessageUtils.message(locale, "shift.no.permission"));
                objects.add(object);
                continue;
            }
            // 转出目标权限判断
            String string = tDept.get(t.getTagCode());
            if (!parents.containsKey(string)) {
                unAuths++;
                object.put("name", t.getTagCode());
                object.put("msg", MessageUtils.message(locale, "shift.no.permission"));
                objects.add(object);
                continue;
            }
            // 当前价签所在门店ID
            Long id = parents.get(t.getStoreNo());
            List<String> groups = shift.containsKey(id) ? shift.get(id) : new ArrayList<>();

            groups.add(t.getTagCode());
            shift.put(id, groups);
        }
        int sum = 0;
        // 执行迁移操作
        for (Map.Entry<Long, List<String>> entry : shift.entrySet()) {
            sum += refModify(entry.getKey(), entry.getValue().toArray(String[]::new));
        }

        JSONObject jo = new JSONObject();
        jo.put("sum", maps.size());
        jo.put("suc", sum);
        jo.put("unknown", unknown);
        jo.put("unAuths", unAuths);
        jo.put("tips", objects);

        return jo;
    }

    /**
     * @param deptId 当前门店ID
     * @param list   当前价签列表
     * @param comma  显示逗号
     */
    @Override
    public List<EptMediaDeviceVo> refResultMap(Long deptId, List<EptMediaDeviceVo> list, boolean comma) {
        if (list == null || list.isEmpty()) return list;
        // 门店
        Long[] array = list.stream().map(EptMediaDeviceVo::getDeptId).filter(Objects::nonNull).distinct().toArray(Long[]::new);
        Map<Long, String> markets = new HashMap<>();
        if (array.length > 0) {
            LambdaQueryWrapper<EptStore> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(EptStore::getId, EptStore::getStoreName, EptStore::getStoreNo).eq(array.length == 1, EptStore::getId, array[0]).in(array.length > 1, EptStore::getId, Arrays.asList(array));
            Map<Long, String> collect = iEptStoreService.list(wrapper).stream().collect(Collectors.toMap(EptStore::getId, EptStore::getStoreName));
            markets.putAll(collect);
        }
        // 尺寸
        LambdaQueryWrapper<EptResolution> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptResolution::getCode, "101").isNotNull(EptResolution::getCode);
        Map<Long, EptResolution> rMap = iEptResolutionService.tables(wrapper);

        // 模版
        LambdaQueryWrapper<EptTemplate> templateWrapper = new LambdaQueryWrapper<>();
        templateWrapper.select(EptTemplate::getTemplateName, EptTemplate::getTemplateId).eq(EptTemplate::getDeptId, deptId).eq(EptTemplate::getMajor, "0").isNotNull(EptTemplate::getTemplateId).or().apply("dept_id = (select parent_id from ept_store where id = {0}) and share = '1'", deptId);
        Map<Long, String> templates = iEptTemplateService.list(templateWrapper).stream().collect(Collectors.toMap(EptTemplate::getTemplateId, EptTemplate::getTemplateName));

        // 主题
        LambdaQueryWrapper<EptThemeTemplate> themeWrapper = new LambdaQueryWrapper<>();
        themeWrapper.select(EptThemeTemplate::getThemeName, EptThemeTemplate::getThemeId).eq(deptId == 0, EptThemeTemplate::getDeptId, 0L).in(deptId != 0, EptThemeTemplate::getDeptId, 0L, deptId);
        templates.putAll(iEptThemeTemplateService.list(themeWrapper).stream().collect(Collectors.toMap(EptThemeTemplate::getThemeId, EptThemeTemplate::getThemeName)));

        // 商品
        LambdaQueryWrapper<EptGoods> goodsWrapper = new LambdaQueryWrapper<>();
        goodsWrapper.select(EptGoods::getGoodsName, EptGoods::getSku, EptGoods::getBarCode, EptGoods::getGoodsId, EptGoods::getShare, EptGoods::getDeptId).eq(EptGoods::getDeptId, deptId).isNotNull(EptGoods::getGoodsId).or().apply("dept_id = (select parent_id from ept_store where id = {0}) and share = '1'", deptId);
        Map<Long, EptGoods> tMap = iEptGoodsService.list(goodsWrapper).stream().collect(Collectors.toMap(EptGoods::getGoodsId, t -> t));

        return list.stream().peek(t -> {
            // 门店
            t.setStoreName(markets.get(t.getDeptId()));
            // 尺寸
            EptResolution resolution = rMap.get(t.getResolutionId());
            if (resolution != null) {
                t.setResolutionWidth(resolution.getWidth());
                t.setResolutionHeight(resolution.getHeight());
                t.setResolutionDesc(resolution.getDescription());
            }
            // 模版
            t.setTemplateName(templates.get(t.getTemplateId()));
            // 多商品绑定
            List<JSONObject> objects = t.getRef() == null ? new ArrayList<>() : t.getRef().toJavaList(JSONObject.class).stream().sorted(Comparator.comparing(object -> object.getString("label"))).collect(Collectors.toList());
            // 商品名称
            List<String> names = new ArrayList<>();
            // 条形码
            List<String> barcode = new ArrayList<>();
            // 共享标识
            boolean share = true;
            // 无效商品
            int empty = 0;
            for (JSONObject object : objects) {
                EptGoods value = tMap.get(object.getLong("value"));
                if (value == null) {
                    names.add("");
                    barcode.add("");
                    empty++;
                    continue;
                }
                names.add(value.getGoodsName() == null ? "" : value.getGoodsName().strip());
                barcode.add(value.getBarCode() == null ? "" : value.getBarCode().strip());
                if (share && ("0".equals(value.getShare()) || value.getDeptId().equals(deptId))) {
                    share = false;
                }
            }

            if (comma) {
                names = names.stream().filter(StringUtils::isNotBlank).collect(Collectors.toList());
                barcode = barcode.stream().filter(StringUtils::isNotBlank).collect(Collectors.toList());

                t.setGoodsName(names.stream().anyMatch(StringUtils::isNotBlank) ? String.join(",", names) : null);
                t.setBarcode(barcode.stream().anyMatch(StringUtils::isNotBlank) ? String.join(",", barcode) : null);
            } else {
                t.setGoodsName(String.join(",", names));
                t.setBarcode(String.join(",", barcode));
            }

            t.setShare((objects.size() != empty && share) ? "Y" : "");
        }).collect(Collectors.toList());
    }

    /**
     * @param deptId 当前门店ID
     * @param list   当前价签列表
     */
    @Override
    public List<EptMediaDeviceVo> refResultMap(Long deptId, List<EptMediaDeviceVo> list) {
        return refResultMap(deptId, list, false);
    }

    /**
     * 固件升级逻辑
     *
     * @param currentVersion 当前版本号
     * @param device         设备数据
     */
    private boolean firmware(String currentVersion, EptMediaDevice device, Function<EptFirmware, Boolean> func) {
        if (device == null) return false;
        // 未上传版本号
        if (currentVersion == null || currentVersion.isEmpty()) return false;
        // 未指定升级版本号
        String targetVersion = device.getFwVersion();
        if (targetVersion == null || targetVersion.isEmpty()) return false;
        // 版本比较
        if (StrUtils.version2integer(targetVersion) <= StrUtils.version2integer(currentVersion)) return false;
        // 读取固件
        LambdaUpdateWrapper<EptFirmware> tWrapper = new LambdaUpdateWrapper<>();
        tWrapper.eq(EptFirmware::getResolutionId, device.getResolutionId()).eq(EptFirmware::getFwVersion, targetVersion);
        EptFirmware firmware = iEptFirmwareService.getOne(tWrapper);
        if (firmware == null) {
            log.error("Not found upgrade firmware by [{}] on {}", device.getResolutionId(), device.getMediaId());
            return false;
        }
        return func.apply(firmware);
    }

    @Override
    public void newLcdUpdate(String id, Integer nLast, String version, JSONObject data) {
        log.info("id: {} version: {} nLast: {}", id, version, nLast);
        // 当前价签版本与上报版本不一致
        LambdaQueryWrapper<EptMediaDevice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptMediaDevice::getMediaId, id);
        EptMediaDevice device = baseMapper.selectOne(wrapper);

        if (device == null) {
            return;
        }
        // 设置LCD为在线状态
        LambdaUpdateWrapper<EptMediaDevice> uWrapper = new LambdaUpdateWrapper<>();
        uWrapper.set(EptMediaDevice::getStatus, OnlineStatus.ON_LINE).set(EptMediaDevice::getFwVersion, version).set(EptMediaDevice::getLastOnlineTime, LocalDateTime.now()).eq(EptMediaDevice::getMediaId, id);
        if (baseMapper.update(uWrapper) == 0) {
            return;
        }

        // 固件升级
        firmware(version, device, t -> {
            JSONObject tVersion = new JSONObject();
            tVersion.put("version", t.getFwVersion());
            tVersion.put("md5", t.getFwMd5());
            tVersion.put("url", t.getFwFile());
            data.put("Upgrade", tVersion);
            return true;
        });

        // 数据版本已同步
        if (!device.getNLast().equals(nLast)) {
            String publish = device.getPublish();
            if (publish == null || publish.isEmpty()) {
                data.put("Layers", device.getResp());
            } else {
                List<JSONObject> resp = device.getResp().toJavaList(JSONObject.class);
                List<JSONObject> objects = JSON.parseObject(publish, new TypeReference<>() {
                });
                // 广告中有视频,剔除视频层
                if (objects.stream().anyMatch(t -> "VIDEO".equalsIgnoreCase(t.getString("format")))) {
                    resp = resp.stream().filter(t -> !"VIDEO".equalsIgnoreCase(t.getString("format"))).collect(Collectors.toList());
                }
                int size1 = resp.get(resp.size() - 1).getInteger("order") + 1;
                List<JSONObject> publicize = new ArrayList<>();
                int size = 1;
                List<JSONObject> metaList = JSON.parseObject(publish, new TypeReference<>() {
                });
                for (JSONObject object : metaList) {
                    object.put("order", size++);
                    publicize.add(object);

                    JSONObject object1 = object.toJavaObject(JSONObject.class);
                    object1.put("order", size1++);
                    resp.add(object1);
                }
                data.put("Layers", resp);
                data.put("Publicizes", publicize);
            }
            data.put("nLast", device.getNLast());
            // 更新下发队列状态
            LambdaUpdateWrapper<EptMediaQueue> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.set(EptMediaQueue::getDoneTime, new Date()).set(EptMediaQueue::getStatus, QueueStatus.UPDATED).eq(EptMediaQueue::getStatus, QueueStatus.UPDATING).eq(EptMediaQueue::getMediaId, id).eq(EptMediaQueue::getNLast, device.getNLast());
            eptMediaQueueMapper.update(updateWrapper);
        }
    }

    @Override
    public void lcdUpdate(String id, Integer nLast, String version, JSONObject data, Consumer<Integer> func) {
        log.info("id: {} version: {} nLast: {}", id, version, nLast);
        // 设置LCD为在线状态
        LambdaUpdateWrapper<EptMediaDevice> uWrapper = new LambdaUpdateWrapper<>();
        uWrapper.set(EptMediaDevice::getStatus, OnlineStatus.ON_LINE).set(EptMediaDevice::getFwVersion, version).set(EptMediaDevice::getLastOnlineTime, LocalDateTime.now()).eq(EptMediaDevice::getMediaId, id);
        if (baseMapper.update(uWrapper) == 0) {
            return;
        }
        // 当前价签版本与上报版本不一致
        LambdaQueryWrapper<EptMediaDevice> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptMediaDevice::getTemplateId, EptMediaDevice::getUri, EptMediaDevice::getNLast, EptMediaDevice::getRef, EptMediaDevice::getFwVersion, EptMediaDevice::getFwTarget, EptMediaDevice::getResolutionId).isNotNull(EptMediaDevice::getUri).eq(EptMediaDevice::getMediaId, id);
        EptMediaDevice object = baseMapper.selectOne(wrapper);
        // 没有查询出对应的设备
        if (object == null) {
            return;
        }

        // 固件升级
        boolean update = firmware(version, object, t -> {
            JSONObject tVersion = new JSONObject();
            tVersion.put("version", t.getFwVersion());
            tVersion.put("md5", t.getFwMd5());
            tVersion.put("url", t.getFwFile());
            data.put("Upgrade", tVersion);
            return true;
        });

        // 数据版本已同步
        boolean equals = object.getNLast().equals(nLast);
        if (equals && !update) {
            log.debug("This is the last version: {} => {}", id, nLast);
            return;
        }

        if (!equals) {
            // 更新下发队列状态
            LambdaUpdateWrapper<EptMediaQueue> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.set(EptMediaQueue::getDoneTime, new Date()).set(EptMediaQueue::getStatus, QueueStatus.UPDATED).eq(EptMediaQueue::getStatus, QueueStatus.UPDATING).eq(EptMediaQueue::getMediaId, id).eq(EptMediaQueue::getNLast, object.getNLast());
            eptMediaQueueMapper.update(updateWrapper);

            RedisCacheManage<EptTemplate> manage = new RedisCacheManage<>(RedisKey.JSON_REF_TEMPLATE_DATA, redisCacheService);
            // 模版数据
            EptTemplateSubs subs = manage.readCache(object.getTemplateId(), eptTemplateMapper, EptTemplate::getTemplateData, t -> t.getObject("stage", EptTemplateSubs.class));
            // 处理视频
            List<EptAttribute> attributes = (subs.getAttributes() == null || subs.getAttributes().isEmpty()) ? (subs.getSubs().get(0).getAttributes()) : subs.getAttributes();
            EptAttribute attr = attributes.stream().filter(t -> "video".equals(t.getType()) || "d-video".equals(t.getType())).findFirst().orElse(null);
            // 动态视频
            if (attr != null && object.getRef() != null && "d-video".equals(attr.getType())) {
                Object[] values = object.getRef().toJavaList(JSONObject.class).stream().map(t -> t.getLong("value")).toArray(Long[]::new);
                LambdaQueryWrapper<EptGoods> tWrapper = new LambdaQueryWrapper<>();
                tWrapper.select(EptGoods::getGoodsVideo).isNotNull(EptGoods::getGoodsVideo).eq(values.length == 1, EptGoods::getGoodsId, values[0]).in(values.length > 1, EptGoods::getGoodsId, values);
                String string = iEptGoodsService.list(tWrapper).stream().map(EptGoods::getGoodsVideo).collect(Collectors.joining("#"));
                attr.setSrc(string);
            }
            //图片数据
            JSONObject picture = new JSONObject();
            // 背景图高度
            int bgHeight = subs.getHeight();
            // 背景图纵轴偏移量
            int offsetY = 0;
            // 背景图
            String iUrl = StrUtils.isURL(object.getUri()) ? object.getUri() : VanvConfig.getHttpPre() + object.getUri();
            // 仅有背景图
            if (attr == null && iUrl != null && !iUrl.isEmpty() && !iUrl.endsWith("null")) {
                try {
                    ObjectMeta meta = iModuleService.objectMeta(iUrl);
                    String md5Hex = meta == null ? "" : meta.getMd5();

                    picture.put("PictureUrl", iUrl.replace("https", "http"));
                    picture.put("PictureName", iUrl.substring(iUrl.lastIndexOf("/") + 1));
                    picture.put("PictureMD5", md5Hex);
                } catch (RuntimeException e) {
                    log.error("Not found image: {}", iUrl, e);
                }
            } else if (attr != null) {
                JSONObject video = new JSONObject();
                video.put("X", attr.getX());
                video.put("Y", attr.getY());
                video.put("Width", attr.getWidth());
                video.put("Height", attr.getHeight());

                // 多个视频地址
                String[] strings = (attr.getSrc() == null ? "" : attr.getSrc()).split("#");

                JSONArray videoList = new JSONArray();
                int i = 1;
                for (String string : strings) {
                    // 无效URL
                    if (!StrUtils.isURL(string)) continue;
                    // 视频名称
                    int index = string.lastIndexOf("/") + 1;
                    String vName = string.substring(index);
                    // 提取名称
                    Matcher matcher = Pattern.compile(".+(?=\\.[a-zA-Z0-9]+$)").matcher(vName);
                    if (!(vName.endsWith(".mp4") || vName.endsWith(".MP4"))) {
                        if (matcher.find()) {
                            // 名称&格式
                            vName = matcher.group() + ".mp4";
                            // 路径
                            string = string.substring(0, index) + vName;
                        }
                    }
                    try {
                        JSONObject t = new JSONObject();
                        t.put("VideoNo", i++);
                        t.put("VideoUrl", string.replace("https", "http"));
                        t.put("VideoName", vName);

                        // MD5计算
                        ObjectMeta meta = iModuleService.objectMeta(string);
                        t.put("VideoMD5", meta == null ? "" : meta.getMd5());

                        videoList.add(t);
                    } catch (RuntimeException e) {
                        log.error("Not found video: {}", string, e);
                    }
                }
                video.put("VideoList", videoList);
                data.put("LabelVideo", video);

                //背景移除屏幕外
                if (attr.getY() == 0 && attr.getHeight() >= subs.getHeight()) {
                    offsetY = subs.getHeight();
                    ObjectMeta meta = iModuleService.objectMeta(iUrl);
                    picture.put("PictureUrl", meta.getUrl());
                    picture.put("PictureName", FileUtils.suffixName(iUrl));
                    picture.put("PictureMD5", meta.getMd5());
                } else {
                    // 组件距离顶部
                    int top = attr.getY();
                    // 组件距离底部
                    int bottom = subs.getHeight() - (attr.getY() + attr.getHeight());
                    try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                        boolean cropTop = top > bottom;
                        int y1 = cropTop ? 0 : attr.getY() + attr.getHeight();
                        int y2 = cropTop ? attr.getY() : subs.getHeight();
                        // 读取背景图
                        byte[] bytes = HttpHelper.remoteFile(iUrl, t -> t);
                        BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
                        // 裁剪
                        ImageFilter cropFilter = new CropImageFilter(0, y1, image.getWidth(), y2 - y1);
                        // 使用裁剪下的部分创建一张图片
                        Image img = Toolkit.getDefaultToolkit().createImage(new FilteredImageSource(image.getSource(), cropFilter));
                        BufferedImage cache = new BufferedImage(image.getWidth(), y2 - y1, BufferedImage.TYPE_INT_RGB);
                        // 用图像的画笔画出图像
                        Graphics g = cache.getGraphics();
                        g.drawImage(img, 0, 0, null);
                        g.dispose();

                        ImageIO.write(cache, FileUtils.suffixName(iUrl), out);

                        offsetY = y1;
                        bgHeight = y2 - y1;
                        // 裁剪图
                        int index = iUrl.lastIndexOf("/") + 1;
                        // 裁剪后的名称
                        String iName = "CROP_" + iUrl.substring(index);
                        String pictureMD5;
                        if (!config.isOss()) {
                            try (FileOutputStream outputStream = new FileOutputStream(VanvConfig.getTemplateTagPath() + "/" + iName)) {
                                outputStream.write(out.toByteArray());
                                pictureMD5 = DigestUtils.md5Hex(out.toByteArray());
                            }
                        } else {
                            // 相对路径
                            String relativePath = "/" + AddressUtils.getHostIPv4() + FileUtils.relativePath(VanvConfig.getTemplateTagPath(), VanvConfig.getProfile());
                            // 云存储
                            OSS oss = SpringUtils.getBean("aliOss");
                            // 云存储配置
                            String bucket = properties.getBucket();
                            String objectName = (relativePath + "/" + iName).replaceFirst("/", "");
                            ObjectMetadata metadata = new ObjectMetadata();
                            // 设置公共访问
                            metadata.setObjectAcl(CannedAccessControlList.PublicRead);
                            PutObjectResult cropImage = oss.putObject(bucket, objectName, new ByteArrayInputStream(out.toByteArray()), metadata);
                            pictureMD5 = cropImage.getETag();
                        }

                        String pictureUrl = iUrl.substring(0, index) + iName;

                        picture.put("PictureUrl", pictureUrl.replace("https", "http"));
                        picture.put("PictureName", iName);
                        picture.put("PictureMD5", pictureMD5.toLowerCase());
                    } catch (IOException ignored) {
                        log.warn("Not found image: {}", iUrl);
                    }
                }
            }

            picture.put("X", 0);
            picture.put("Y", offsetY);
            picture.put("Width", subs.getWidth());
            picture.put("Height", bgHeight);
            data.put("LabelPicture", picture);
        }
        data.put("Nlast", object.getNLast());
        log.info("{}", data.toJSONString(JSONWriter.Feature.WriteNullStringAsEmpty));
        func.accept(nLast);

    }

    @Override
    public List<Map<String, String>> options(Long deptId) {
        LambdaQueryWrapper<EptMediaDevice> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptMediaDevice::getLabel).isNotNull(EptMediaDevice::getLabel).eq(EptMediaDevice::getDeptId, deptId);
        List<EptMediaDevice> devices = baseMapper.selectList(wrapper);

        if (devices.isEmpty()) return new ArrayList<>();

        return devices.stream().map(EptMediaDevice::getLabel).filter(StrUtils::isNotBlank).distinct().map(string -> {
            Map<String, String> option = new HashMap<>();
            option.put("label", string);
            option.put("value", string);
            return option;
        }).collect(Collectors.toList());
    }

    @Override
    public int labels(Long deptId, String label, List<String> mediaIds) {
        if (mediaIds == null) return 0;

        mediaIds = mediaIds.stream().distinct().collect(Collectors.toList());
        if (mediaIds.isEmpty()) return 0;

        LambdaQueryWrapper<EptMediaDevice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptMediaDevice::getDeptId, deptId).eq(mediaIds.size() == 1, EptMediaDevice::getMediaId, mediaIds.get(0)).in(mediaIds.size() > 1, EptMediaDevice::getMediaId, mediaIds);

        List<EptMediaDevice> devices = baseMapper.selectList(wrapper);
        if (devices.isEmpty()) return 0;

        List<String> strings = devices.stream().map(EptMediaDevice::getMediaId).collect(Collectors.toList());
        LambdaUpdateWrapper<EptMediaDevice> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(EptMediaDevice::getLabel, label).in(EptMediaDevice::getMediaId, strings);
        return baseMapper.update(updateWrapper);
    }

    @Override
    public void autoGroups(Long deptId) {
        if (deptId == null) return;

        LambdaQueryWrapper<EptMediaDevice> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptMediaDevice::getMediaId, EptMediaDevice::getRef)
                .isNotNull(EptMediaDevice::getRef)
                .eq(EptMediaDevice::getDeptId, deptId);
        List<EptMediaDevice> devices = baseMapper.selectList(wrapper);

        if (devices == null || devices.isEmpty()) {
            log.error("Not found device in store [{}]", deptId);
            return;
        }
        // 商品ID集合
        List<String> products = devices.stream().flatMap(t -> t.getRef().toJavaList(JSONObject.class).stream().map(t1 -> t1.getString("value")).filter(StrUtils::isInteger)).distinct().collect(Collectors.toList());
        if (products.isEmpty()) {
            log.error("Not bound any goods in devices {}", devices.stream().map(EptMediaDevice::getMediaId).collect(Collectors.joining(",")));
            return;
        }

        LambdaQueryWrapper<EptGoods> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(EptGoods::getGoodsId, EptGoods::getCategory)
                .isNotNull(EptGoods::getCategory)
                .eq(products.size() == 1, EptGoods::getGoodsId, products.get(0))
                .in(products.size() > 1, EptGoods::getGoodsId, products);
        List<EptGoods> goodsList = goodsMapper.selectList(queryWrapper);
        if (goodsList == null || goodsList.isEmpty()) {
            log.error("Not found goods in {}", products);
            return;
        }
        // 每个商品的类别
        Map<String, String> mMap = goodsList.stream().filter(t -> StrUtils.isNotBlank(t.getCategory())).collect(Collectors.toMap(t -> "" + t.getGoodsId(), EptGoods::getCategory));
        for (EptMediaDevice device : devices) {
            Set<String> strings = device.getRef().toJavaList(JSONObject.class).stream().map(t -> mMap.getOrDefault(t.getString("value"), null)).collect(Collectors.toSet());
            if (device.getLabel() != null && !device.getLabel().isEmpty()) {
                strings.addAll(Arrays.stream(device.getLabel().split(",")).collect(Collectors.toSet()));
            }
            String string = String.join(",", strings);
            LambdaUpdateWrapper<EptMediaDevice> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.set(EptMediaDevice::getLabel, string).eq(EptMediaDevice::getMediaId, device.getMediaId());
            log.info("Update category {} -> {} {}", device.getMediaId(), string, baseMapper.update(updateWrapper));
        }
    }

    @Override
    public void permission(LoginUser loginUser, Serializable id) {
        List<SFunction<EptMediaDevice, ?>> params = new ArrayList<>();
        params.add(EptMediaDevice::getDeptId);
        params.add(EptMediaDevice::getMediaId);
        iPermission(loginUser, id, EptMediaDevice::getMediaId, t -> new KvObject<>(t.getDeptId(), t.getMediaId()), params);
    }

    @Override
    public void permissions(LoginUser loginUser, Serializable[] id) {
        List<SFunction<EptMediaDevice, ?>> params = new ArrayList<>();
        params.add(EptMediaDevice::getDeptId);
        params.add(EptMediaDevice::getMediaId);
        iPermissions(loginUser, id, EptMediaDevice::getMediaId, t -> new KvObject<>(t.getDeptId(), t.getMediaId()), params);
    }
}