package com.vanvov.modules.common.service;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.TypeReference;
import com.aliyun.oss.OSS;
import com.aliyun.oss.model.CannedAccessControlList;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectResult;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.google.zxing.WriterException;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.enums.QueueError;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.enums.TriggerType;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.http.HttpHelper;
import com.vanvov.common.utils.AddressUtils;
import com.vanvov.common.utils.DateTimeUtils;
import com.vanvov.common.utils.paint.ImageDrawUtils;
import com.vanvov.common.utils.paint.ImageUtils;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.config.properties.AliProperties;
import com.vanvov.images.rgb.RGBPixels;
import com.vanvov.images.rgb.ShakeRGB;
import com.vanvov.modules.common.domain.*;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.common.utils.GoodsUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.device.domain.EptMediaDevice;
import com.vanvov.modules.device.mapper.EptMediaDeviceMapper;
import com.vanvov.modules.device.service.IEptMediaDeviceService;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.mapper.EptGoodsMapper;
import com.vanvov.modules.library.domain.EptResourceLibrary;
import com.vanvov.modules.library.mapper.EptResourceLibraryMapper;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.mapper.EptPriceTagMapper;
import com.vanvov.modules.queue.domain.EptMediaQueue;
import com.vanvov.modules.queue.service.IEptMediaQueueService;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.mapper.EptTemplateMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.bytedeco.ffmpeg.global.avcodec;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.FFmpegFrameRecorder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.util.List;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/12/2 10:57
 * @description:
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class ModuleServiceImpl implements IModuleService {
    private final EptTemplateMapper templateMapper;

    private final EptMediaDeviceMapper mediaDeviceMapper;

    private final EptPriceTagMapper priceTagMapper;

    private final EptGoodsMapper goodsMapper;

    private final EptResourceLibraryMapper libraryMapper;

    private final IEptStationService stationService;

    private final IEptResolutionService resolutionService;

    private final IEptSendQueueService queueService;

    private final IEptMediaQueueService mediaQueueService;

    private final RedisCacheService redisCacheService;

    private final ScheduledExecutorService executorService;
    @Resource(name = "threadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Resource(name = "threadExecutor")
    private ThreadPoolTaskExecutor threadExecutor;
    @Resource(name = "aliOss")
    private OSS oss;

    private final GoodsUtils goodsUtils;

    private final VanvConfig config;

    private final AliProperties properties;

    /**
     * @param t     价签信息
     * @param goods 绑定的商品
     * @param photo 下发图片
     */
    @Override
    public void rQueue(EptPriceTag t, Map<String, Object> goods, TriggerType triggerType, String batchName, String photo) {
        // 更新价签
        if (/*true || */priceTagMapper.updateById(t) == 0) {
            log.error("TEMPLATE RENDER: [{}] 更新失败", t.getTagCode());
            return;
        }
        // 队列ID
        long queueId = StrUtils.snowId();
        // LCD下发记录
        if (photo == null) {
            EptMediaQueue media = new EptMediaQueue();
            // 任务ID
            media.setQueueId(queueId);
            // LCD编码
            media.setMediaId(t.getTagCode());
            // 商品ID
            media.setGoodsId((Long) goods.get("goodsId"));
            // 商品条码
            media.setBarCode((String) goods.get("barCode"));
            // 商品名称
            media.setGoodsName((String) goods.get("goodsName"));
            // 商品零售价
            media.setRetailPrice((BigDecimal) goods.get("retailPrice"));
            // 下发门店
            media.setDeptId(t.getDeptId());
            // 下发尺寸
            media.setResolutionId(t.getResolutionId());
            // 下发时间
            media.setSendTime(new Date());
            // 下发类型
            media.setTriggerType(triggerType);
            // 数据版本
            media.setNLast(t.getNLast());
            // 状态
            media.setStatus(QueueStatus.UPDATING);
            if (!mediaQueueService.save(media)) {
                log.error("LCD下发任务存储失败 {} : {}", t.getTagCode(), goods.get("goodsName"));
            }
            return;
        }
        // 查询绑定的基站
        String num = stationService.lambdaQuery().select(EptStation::getStationNum).eq(EptStation::getStationId, t.getStationId()).oneOpt().map(EptStation::getStationNum).orElse("");
        EptSendQueue queue = new EptSendQueue();
        queue.setQueueId(queueId);

        // 任务ID
        queue.setPacketSn(StrUtils.uByteNumber(RedisKey.PRICE_TAG_SN_INCREMENT, t.getTagCode()));
        // 签编码
        queue.setTagCode(t.getTagCode());
        // 设置待更新
        queue.setStatus(QueueStatus.READY);
        // 商品ID
        queue.setGoodsId((Long) goods.get("goodsId"));
        // 商品条码
        queue.setBarCode((String) goods.get("barCode"));
        // 商品名称
        queue.setGoodsName((String) goods.get("goodsName"));
        // 商品零售价
        queue.setRetailPrice((BigDecimal) goods.get("retailPrice"));
        // 下发的门店
        queue.setDeptId(t.getDeptId());
        // 下发基站
        queue.setStationNum(num);
        // 下发尺寸
        queue.setResolutionId(t.getResolutionId());
        // 下发时间
        queue.setSendTime(new Date());
        // 下发类型
        queue.setTriggerType(triggerType);
        // 下发次数
        queue.setTimes(1);
        // 下发批次
        queue.setBatchName(batchName);

        if (!queueService.save(queue)) {
            log.error("价签刷新下发任务存储失败 {} : {}", t.getTagCode(), goods.get("goodsName"));
            return;
        }
        // 未绑定基站
        if (num.isEmpty()) {
            queueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.CANCEL).set(EptSendQueue::getErr, QueueError.NOT_BIND_STATION).eq(EptSendQueue::getQueueId, queue.getQueueId()).update();
            return;
        }
        queueService.issued(queue, photo, "TASK");
    }

    private static StringBuilder getStringBuilder(String value) {
        String[] arabic = {"٠", "١", "٢", "٣", "٤", "٥", "٦", "٧", "٨", "٩"};
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            if (value.charAt(i) == 0x2e) {
                builder.append(".");
                continue;
            }
            builder.append(arabic[(value.charAt(i) - 0x30)]);
        }
        return builder;
    }

    /**
     * @param attributes 组件
     */
    @Override
    public void rAttr(List<EptAttribute> attributes, Map<String, Object> obj, boolean skip) {
        if (skip && obj.isEmpty()) return;
        for (EptAttribute attribute : attributes) {
            String value = " ";
            String name = attribute.getFieldName();
            if (obj.containsKey(name)) {
                value = String.valueOf(Optional.ofNullable(obj.get(name)).orElse(" "));
            }
            switch (attribute.getType()) {
                case "d-barcode":
                    Object barCode = obj.get("barCode");
                    if (barCode == null || "".equals(barCode)) {
                        attribute.setText(null);
                        continue;
                    }
                    attribute.setText((String) barCode);
                    break;
                case "d-qrcode":
                    Object qrcodeUrl = obj.get("qrcodeUrl");
                    if (qrcodeUrl == null || "".equals(qrcodeUrl)) {
                        attribute.setText(null);
                        continue;
                    }
                    attribute.setText((String) qrcodeUrl);
                    break;
                case "d-image":
                    // 测试动态图片String str = "https://img2.baidu.com/it/u=1979633876,2912484447&fm=253&fmt=auto&app=138&f=JPEG?w=800&h=500";
                    Object photo = obj.get("goodsPhoto");
                    if (photo == null) {
                        continue;
                    }
                    attribute.setSrc((String) photo);
                    break;
                case "d-video":
                    Object video = obj.get("goodsVideo");
                    if (video == null) {
                        continue;
                    }
                    String videoURI = ((String) video).startsWith("/") ? VanvConfig.getHttpPre() + video : (String) video;
                    attribute.setSrc(videoURI);
                    break;
                default:
                    String text = attribute.getText();
                    if (StrUtils.isFloat(value)) {
                        EptProperties properties = attribute.getSuffix();
                        boolean cents = true;
                        // 不显示小数部分
                        if (properties != null && !properties.isHasDecimal()) {
                            Matcher matcher = Pattern.compile("^\\d+(\\.\\d{0,2})$").matcher(value);
                            if (matcher.matches()) {
                                value = value.split("\\.")[0];
                                cents = false;
                            }
                        }
                        if ("true".equals(attribute.getArabic())) {
                            StringBuilder builder = getStringBuilder(value);
                            value = builder.toString();
                        } else if ("true".equals(attribute.getFormat())) {
                            StringBuilder builder = new StringBuilder(value);
                            int index = (cents ? builder.indexOf(".") : builder.length()) - 3;
                            for (int i = index; i > 0; i -= 3) {
                                builder.insert(i, ",");
                            }
                            value = builder.toString();
                        }
                    }
                    // 替换商品内容
                    if (name.equals("memberPrice") || name.equals("salePrice")) {
                        value = (StringUtils.isBlank(value) || value.equals("0") || value.equals("0.00")) ? null : value;
                    }
                    attribute.setText(value == null ? null : text.replaceAll("\\{\\{.+}}", Matcher.quoteReplacement(value)));
            }
        }
    }

    /**
     * @param bytes      数据源
     * @param cache      图像
     * @param shakeColor 颜色混合模式
     */
    @Override
    public void mixRGB(List<EptTemplateBytes> bytes, BufferedImage cache, ShakeRGB.ShakeColor shakeColor, BiConsumer<Integer, RGBPixels> func) {
        int width = cache.getWidth();
        int height = cache.getHeight();
        // 查找色
        final ShakeRGB.RGBTriple[] triples = new ShakeRGB.RGBTriple[]{new ShakeRGB.RGBTriple(0, 0, 0), new ShakeRGB.RGBTriple(255, (shakeColor.ordinal() == 1) ? 0 : 255, 0), new ShakeRGB.RGBTriple(255, 255, 255)};
        // 白色
        final int white = (255 << 24) + (255 << 16) + (255 << 8) + 255;
        // 黑色
        final int black = 255 << 24;

        for (EptTemplateBytes t : bytes.stream().sorted(Comparator.comparingInt(EptTemplateBytes::getZ)).toArray(EptTemplateBytes[]::new)) {
            BufferedImage buffer = t.getBuffer();
            int tWidth = buffer.getWidth();
            int tHeight = buffer.getHeight();
            // 坐标偏移量
            int x = t.getX(), y = t.getY();

            for (int i = 0; i < tWidth; i++) {
                for (int j = 0; j < tHeight; j++) {
                    int rgb = buffer.getRGB(i, j);
                    // 透明
                    if (((rgb >> 24) & 0xff) == 0) continue;
                    // 红色
                    int rx = (rgb >> 16) & 0xff;
                    // 绿色
                    int gx = (rgb >> 8) & 0xff;
                    // 蓝色
                    int bx = rgb & 0xff;
                    // 坐标偏移量
                    int offsetX = x + i;
                    int offsetY = y + j;
                    if (offsetX >= width || offsetY >= height) continue;
                    // 颜色近似值
                    byte near = ShakeRGB.findNearestColor(new ShakeRGB.RGBTriple(rx, gx, bx), triples);
                    if (near == 0) {
                        cache.setRGB(offsetX, offsetY, black);// 提取黑色
                        func.accept((int) near, new RGBPixels(offsetX, offsetY, black));
                    } else if (near == 1) {
                        cache.setRGB(offsetX, offsetY, rgb);// 提取红色/黄色
                        func.accept((int) near, new RGBPixels(offsetX, offsetY, rgb));
                    } else {
                        cache.setRGB(offsetX, offsetY, white);
                        func.accept((int) near, new RGBPixels(offsetX, offsetY, white));
                    }
                }
            }
        }
    }

    /**
     * @param bytes 数据源
     * @param cache 图像
     */
    @Override
    public void RGB(List<EptTemplateBytes> bytes, BufferedImage cache) {
        Graphics2D g2d = cache.createGraphics();
        for (EptTemplateBytes t : bytes.stream().sorted(Comparator.comparingInt(EptTemplateBytes::getZ)).toArray(EptTemplateBytes[]::new)) {
            BufferedImage buffer = t.getBuffer();
            int tWidth = buffer.getWidth();
            int tHeight = buffer.getHeight();
            // 坐标偏移量
            int x = t.getX(), y = t.getY();
            g2d.drawImage(buffer, x, y, tWidth, tHeight, null);
        }
        g2d.dispose();
    }

    @Override
    public Map<String, Long> refScreenGoods(JSONObject jo, boolean fill) {
        Map<String, Long> map = new HashMap<>();
        if (jo.containsKey("goodsList")) {
            List<Map<String, String>> goodsList = jo.getObject("goodsList", new TypeReference<>() {
            });
            for (Map<String, String> t : goodsList) {
                String string = t.get("value");
                if (!StrUtils.isInteger(string)) continue;
                map.put(t.get("label"), Long.parseLong(t.get("value")));
            }
        } else {
            Long goodsId = jo.getLong("goodsId");
            map.put("a", goodsId);
            if (fill) {
                for (int i = 1; i < 8; i++) {
                    char ch = (char) ('a' + i);
                    map.put(String.valueOf(ch), goodsId);
                }
            }
        }
        return map;
    }

    /**
     * @param ref  绑定商品
     * @param jo   默认模版
     * @param func 回调
     */
    private <T> T refTemplate(EptGoods ref, EptTemplateSubs jo, Function<EptTemplateSubs, T> func) {
        // 使用默认模版
        if (ref == null) return func.apply(jo);

        // 切换模版列表
        Map<String, EptTemplateSubs> rMap = new HashMap<>();

        LambdaQueryWrapper<EptTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptTemplate::getRef).eq(EptTemplate::getTemplateId, jo.getId());
        EptTemplate one = templateMapper.selectOne(wrapper);

        if (one != null && one.getRef() != null) {
            List<JSONObject> list = one.getRef().toJavaList(JSONObject.class);
            RedisCacheManage<EptTemplate> cacheManage = new RedisCacheManage<>(RedisKey.JSON_REF_TEMPLATE_DATA, redisCacheService);
            for (JSONObject object : list) {
                Long id = object.getLong("template");
                if (id == null) continue;
                EptTemplateSubs cache = cacheManage.readCache(id, templateMapper, EptTemplate::getTemplateData, t -> t.getObject("stage", EptTemplateSubs.class));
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

    private Color refColor(String color) {
        if (color == null || "transparent".equals(color)) {
            return ImageUtils.str2color("white");
        }
        return ImageUtils.str2color(color);
    }

    @Override
    public final <T> T component(EptTemplateSubs subs, Long goodsId, boolean replace, Function<BufferedImage, T> func, Consumer<String> meta) {
        // 绘制底图
        BufferedImage image;
        if ("transparent".equals(subs.getBackgroundColor())) {
            image = ImageUtils.createAlphaBufferImage(subs.getWidth(), subs.getHeight());
        } else {
            image = ImageUtils.createBufferImage(subs.getWidth(), subs.getHeight(), BufferedImage.TYPE_INT_RGB, refColor(subs.getBackgroundColor()));
        }
        // 单面绘制
        // 有效组件分成动态静态两部分
        Map<String, List<EptAttribute>> mAttr = subs.getSubs().get(0).getAttributes()
                .stream().filter(t -> StrUtils.isNotBlank(t.getType()))
                .filter(EptAttribute::isShow)
                .peek(t -> t.setKeep(t.isKeep()))
                .collect(Collectors.groupingBy(t -> t.getType().contains("d-") ? "DYNAMIC" : "SHARE"));
        if (!mAttr.isEmpty()) {
            // 绑定的商品
            EptGoods refGoods = goodsMapper.selectById(goodsId);
            Map<String, Object> obj = goodsUtils.refGoods(refGoods);
            // 有视频链接
            if (meta != null && refGoods != null) {
                meta.accept(refGoods.getGoodsVideo());
            }
            // 静态绘制
            List<EptAttribute> attributeLists = Optional.ofNullable(mAttr.get("SHARE")).orElse(new ArrayList<>());
            List<EptAttribute> dynamic = Optional.ofNullable(mAttr.get("DYNAMIC")).orElse(new ArrayList<>());
            // LCD屏替换内容
            boolean skip = !replace;
            rAttr(dynamic, skip ? new HashMap<>() : obj, skip);
            attributeLists.addAll(dynamic);
            try {
                List<EptTemplateBytes> templateBytes = ImageDrawUtils.drawElements(attributeLists, 1280, subs.getDeviceColor(), false);
                RGB(templateBytes, image);
            } catch (WriterException e) {
                log.error("{} RENDER", refGoods == null ? "" : refGoods.getGoodsName(), e);
            }
        }
        return func.apply(image);
    }

    /**
     * @param subs 模版数据
     * @param map  商品
     * @param func 回调
     */
    @Override
    public <T> T multi(EptTemplateSubs subs, Map<String, Long> map, Function<BufferedImage, T> func) {
        if (subs == null) {
            throw new CustomI18nException("template.config.empty");
        }
        BufferedImage image;
        // LCD透明背景
        boolean transparent = subs.isLcd() && "transparent".equals(subs.getBackgroundColor());
        // 预览组件
        if (transparent) {
            EptTemplateSubs tSubs = subs.getSubs().get(0);
            image = ImageUtils.createAlphaBufferImage(tSubs.getWidth(), tSubs.getHeight());
        } else {
            image = ImageUtils.defaultBufferImage(subs.getWidth(), subs.getHeight(), refColor(subs.getBackgroundColor()));
        }
        List<EptTemplateSubs> subsLists = subs.getSubs();
        log.info("MULTI => name: {} id: {} size: {} deviceColor:{} subsSize:{}", subs.getName(), subs.getId(), subs.getBackgroundColor(), subs.getDeviceColor(), subsLists.size());

        if (!subsLists.isEmpty()) {
            // 模式 (LCD/ESL)
            LambdaQueryWrapper<EptResolution> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(EptResolution::getMode).eq(EptResolution::getResolutionId, subs.getResolutionId());
            boolean mode = !subs.isLcd() && resolutionService.getOneOpt(wrapper).map(t -> "0".equals(t.getMode())).orElse(false);
            // 颜色
            ShakeRGB.ShakeColor shakeColor = ShakeRGB.findShakeColor(subs.getDeviceColor());

            Graphics2D g2d = image.createGraphics();
            int width = image.getWidth();
            int height = image.getHeight();
            int offsetX = 0, offsetY = 0;

            for (EptTemplateSubs tSubs : subsLists) {
                final String alias = tSubs.getAlias();
                log.info("alias: {} attributes: {}", alias, tSubs.getAttributes().size());
                // 转换
                EptTemplateSubs refSubs;
                EptGoods refGoods = goodsMapper.selectById(map.get(alias));
                refSubs = refTemplate(refGoods, subs, t -> t.getSubs().stream().filter(t1 -> alias.equals(t1.getAlias())).findFirst().orElse(null));

                if (refSubs == null) continue;
                // 单面绘制
                List<EptAttribute> attributes = refSubs.getAttributes();
                // 有效组件分成动态静态两部分
                Map<String, List<EptAttribute>> mAttr = attributes.stream().filter(t -> StrUtils.isNotBlank(t.getType())).filter(EptAttribute::isShow).peek(t -> t.setKeep(t.isKeep() && mode)).collect(Collectors.groupingBy(t -> t.getType().contains("d-") ? "DYNAMIC" : "SHARE"));

                if (mAttr.isEmpty()) continue;
                // 背景
                Color bg = refColor(refSubs.getBackgroundColor());
                BufferedImage cache;
                if (transparent) {
                    cache = ImageUtils.createAlphaBufferImage(refSubs.getWidth(), refSubs.getHeight());
                } else {
                    cache = ImageUtils.defaultBufferImage(refSubs.getWidth(), refSubs.getHeight(), bg);
                }
                // 静态绘制
                List<EptAttribute> attributeLists = Optional.ofNullable(mAttr.get("SHARE")).orElse(new ArrayList<>());
                // 动态替换绘制
                Map<String, Object> obj = goodsUtils.refGoods(refGoods);
                List<EptAttribute> dynamic = Optional.ofNullable(mAttr.get("DYNAMIC")).orElse(new ArrayList<>());
                // LCD屏替换内容
                rAttr(dynamic, obj, subs.isLcd());
                attributeLists.addAll(dynamic);

                try {
                    List<EptTemplateBytes> templateBytes = ImageDrawUtils.drawElements(attributeLists, 1280, tSubs.getDeviceColor(), mode);
                    if (mode) {
                        mixRGB(templateBytes, cache, shakeColor, (integer, rgbPixels) -> log.debug("{} => {}", integer, rgbPixels));
                    } else {
                        RGB(templateBytes, cache);
                    }
                    // 纵轴偏移
                    if ((offsetX + cache.getWidth()) > width) {
                        offsetX = 0;
                        offsetY += cache.getHeight();
                    }
                    // 纵轴偏移
                    if (offsetY + cache.getHeight() > height) {
                        offsetX = cache.getWidth();
                        offsetY = 0;
                    }
                    // 合并
                    g2d.drawImage(cache, offsetX, offsetY, cache.getWidth(), cache.getHeight(), null);
                    // 横轴偏移
                    offsetX += cache.getWidth();
                } catch (WriterException e) {
                    log.error("{} {} RENDER", refSubs.getName(), alias, e);
                }
            }
            g2d.dispose();
        }
        return func.apply(image);
    }

    @Override
    public <T> T bufferImageToURL(boolean cloud, BufferedImage im, String path, String cropPath, Serializable name, String format, Function<String, T> func) {
        return bufferImageToURL(cloud, true, im, path, cropPath, name, format, func);
    }

    @Override
    public <T> T bufferImageToURL(boolean cloud, boolean async, BufferedImage im, String path, String cropPath, Serializable name, String format, Function<String, T> func) {
        // 文件相对路径
        String relativeFile = FileUtils.relativePath(path, cropPath) + "/" + name + "." + format;
        // 本地存储
        if (!cloud) {
            // 文件
            File touch = FileUtils.touchFile(path, name, format);
            // 写入数据
            try (FileOutputStream fos = new FileOutputStream(touch)) {
                ImageIO.write(im, format, fos);
                return func.apply(relativeFile);
            } catch (IOException e) {
                throw new RuntimeException("WRITE BYTES TO FILE FAILED!");
            }
        }
        // OSS bucket
        String bucket = properties.getBucket();
        // 文件路径
        String objectName = AddressUtils.getHostIPv4() + relativeFile;

        try {
            String filename = RandomStringUtils.randomAlphabetic(5).toUpperCase() + "_" + name;
            // 创建临时文件
            File tempFile = File.createTempFile(filename, "", new File(VanvConfig.getTempPath()));
            // 将数据写入临时文件中
            ImageIO.write(im, format, tempFile);

            Consumer<String> consumer = string -> {
                try {
                    ObjectMetadata metadata = new ObjectMetadata();
                    // 设置公共访问
                    metadata.setObjectAcl(CannedAccessControlList.PublicRead);
                    PutObjectResult object = oss.putObject(bucket, objectName, tempFile, metadata);
                    log.debug("{} {} {}", string, objectName, object.getETag());
                } finally {
                    if (tempFile.exists() && tempFile.isFile()) {
                        //noinspection ResultOfMethodCallIgnored
                        tempFile.delete();
                    }
                }
            };

            if (!async) {
                consumer.accept("SYNC");
            } else {
                threadExecutor.execute(() -> consumer.accept("ASYNC"));
            }
            // 程序退出时删除
            tempFile.deleteOnExit();
        } catch (IOException e) {
            throw new RuntimeException("CREATE TMP FILE FAILED!");
        }
        return func.apply("http://" + bucket + "." + properties.getOssEndpoint() + "/" + objectName);
    }

    @Override
    public <T> T bufferImageToURL(boolean cloud, boolean async, byte[] bytes, String path, String rPath, Serializable name, String format, Function<String, T> func) {
        // 文件相对路径
        String relativeFile = rPath + "/" + name + "." + format;
        // 本地存储
        if (!cloud) {
            // 写入文件
            File touch = FileUtils.touchFile(path, name, format);
            // 写入数据
            try (FileOutputStream fos = new FileOutputStream(touch)) {
                fos.write(bytes);
                return func.apply(relativeFile);
            } catch (IOException e) {
                throw new RuntimeException("WRITE BYTES TO FILE FAILED!");
            }
        }

        // OSS bucket
        String bucket = properties.getBucket();
        // 文件路径
        String objectName = AddressUtils.getHostIPv4() + relativeFile;
        Consumer<String> consumer = string -> {
            ObjectMetadata metadata = new ObjectMetadata();
            // 设置公共访问
            metadata.setObjectAcl(CannedAccessControlList.PublicRead);
            PutObjectResult object = oss.putObject(bucket, objectName, new ByteArrayInputStream(bytes), metadata);
            log.debug("{} {} {}", string, objectName, object.getETag());
        };

        if (!async) {
            consumer.accept("SYNC");
        } else {
            threadExecutor.execute(() -> consumer.accept("ASYNC"));
        }
        return func.apply("http://" + bucket + "." + properties.getOssEndpoint() + "/" + objectName);
    }

    @Override
    public ObjectMeta objectMeta(String uri) {
        if (uri == null || uri.isEmpty()) return null;

        ObjectMeta meta;
        String endpoint = properties.getOssEndpoint();
        // 本地存储
        if (!uri.contains(endpoint)) {
            meta = HttpHelper.remoteFile(uri, bytes -> {
                ObjectMeta t = new ObjectMeta();
                t.setLength(bytes.length);
                t.setMd5(DigestUtils.md5Hex(bytes));
                return t;
            });
        }
        // OSS存储
        else {
            int i = uri.lastIndexOf(endpoint) + endpoint.length() + 1;
            String substring = uri.substring(i);
            ObjectMetadata metadata = oss.getObjectMetadata(properties.getBucket(), substring);

            meta = new ObjectMeta();
            meta.setLength(metadata.getContentLength());
            meta.setMd5(metadata.getETag().toLowerCase());
        }
        meta.setUrl(uri);
        meta.setFormat(FileUtils.suffixName(uri).toUpperCase());
        return meta;
    }

    @Override
    public void videoTranscode(EptAttribute attribute) {
        // 无视频链接
        if (attribute.getSrc() == null || attribute.getSrc().isEmpty()) {
            return;
        }
        // 异步转码
        threadExecutor.execute(() -> {
            // 路径
            String vURL = attribute.getSrc();
            // 宽度
            int width = attribute.getWidth();
            // 高度
            int height = attribute.getHeight();
            // 从远端读取视频
            byte[] bytes = HttpHelper.remoteFile(vURL, t -> t);
            try (FFmpegFrameGrabber ff = new FFmpegFrameGrabber(new ByteArrayInputStream(bytes))) {
                ff.start();
                // 设置最大码率
                int rate = (ff.getImageHeight() / 2 < height) ? 3000 * 1000 : 1200 * 1000;
                // MP4、分辨率、码率
                if ((vURL.endsWith(".mp4") || vURL.endsWith(".MP4")) && ff.getImageWidth() <= width && ff.getImageHeight() <= height && ff.getVideoBitrate() <= rate) {
                    ff.release();
                    log.info("{} 源文件无需转码", vURL);
                    return;
                }
                // 转码格式
                final String format = "mp4";
                // 文件路径截取
                String output = vURL.substring(0, vURL.lastIndexOf(".") + 1) + format;
                // 非mp4格式
                if (!(vURL.endsWith(".mp4") || vURL.endsWith(".MP4"))) {
                    try {
                        ByteArrayInputStream tRemoteFile = HttpHelper.remoteFile(output, ByteArrayInputStream::new);
                        if (tRemoteFile != null && tRemoteFile.available() > 0) {
                            ff.release();
                            // 计算MD5
                            log.info("{} 已存在转码文件.", output);
                            return;
                        }
                    } catch (RuntimeException e) {
                        log.error("Not found file in: {}", vURL, e);
                    }
                }

                // 分辨率等比缩放
                if (ff.getImageWidth() > width) {
                    height = (int) (height * (width / (float) ff.getImageWidth()));
                } else if (ff.getImageHeight() > height) {
                    width = (int) (width * (height / (float) ff.getImageHeight()));
                }

                // 临时文件
                File tFile = FileUtils.createTempFile();
                // 执行转码
                try (FFmpegFrameRecorder recorder = new FFmpegFrameRecorder(tFile, width, height, ff.getAudioChannels())) {
                    recorder.setVideoCodec(avcodec.AV_CODEC_ID_H264);
                    recorder.setFormat(format);
                    recorder.setFrameRate(ff.getFrameRate());
                    recorder.setVideoBitrate(Math.min(ff.getVideoBitrate(), rate));
                    recorder.setAspectRatio(ff.getAspectRatio());
                    recorder.setAudioBitrate(ff.getAudioBitrate());
                    recorder.setAudioOptions(ff.getAudioOptions());
                    recorder.setSampleRate(ff.getSampleRate());
                    recorder.setAudioCodec(avcodec.AV_CODEC_ID_AAC);
                    recorder.setAudioChannels(ff.getAudioChannels());
                    recorder.start();
                    org.bytedeco.javacv.Frame frame;
                    do {
                        frame = ff.grabFrame();
                        recorder.record(frame);
                    } while (frame != null);
                    recorder.stop();
                }
                ff.release();

                log.info("转码 {} width:{} height:{} {}", output, width, height, ff.getFrameRate());

                int index = output.lastIndexOf("/");
                String filename = output.substring(index);
                // 本地存储,拷贝文件
                if (!config.isOss()) {
                    File file = new File(VanvConfig.getCommonPath() + filename);
                    FileUtils.copy(tFile, file, true);
                } else {
                    // 相对路径
                    String relativePath = "/" + AddressUtils.getHostIPv4() + FileUtils.relativePath(VanvConfig.getCommonPath(), VanvConfig.getProfile());
                    // 云存储
                    OSS oss = SpringUtils.getBean("aliOss");
                    // 云存储配置
                    String bucket = properties.getBucket();

                    String objectName = (relativePath + filename).replaceFirst("/", "");

                    try (FileInputStream in = new FileInputStream(tFile); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                        out.write(in.readAllBytes());
                        ObjectMetadata metadata = new ObjectMetadata();
                        // 设置公共访问
                        metadata.setObjectAcl(CannedAccessControlList.PublicRead);
                        PutObjectResult object = oss.putObject(bucket, objectName, new ByteArrayInputStream(out.toByteArray()), metadata);
                        log.debug("object ===> {}", object);
                    }
                }
                log.debug("DELETE TEMP FILE. {}", tFile.delete());
            } catch (IOException e) {
                log.error("Video convert by ffmpeg error:", e);
            }
        });
    }

    @Override
    public BufferedImage videoScreenShot(EptAttribute attribute) {
        String string = attribute.getSrc();
        if (!StrUtils.isURL(string)) {
            return null;
        }
        LambdaQueryWrapper<EptResourceLibrary> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptResourceLibrary::getResId, EptResourceLibrary::getCover).isNotNull(EptResourceLibrary::getCover).eq(EptResourceLibrary::getUri, string);
        List<EptResourceLibrary> libraries = libraryMapper.selectList(wrapper);
        if (libraries == null || libraries.isEmpty()) {
            return null;
        }

        String cover = libraries.stream().max((o1, o2) -> (int) (o2.getResId() - o1.getResId())).map(EptResourceLibrary::getCover).orElse(null);
        if (cover == null || cover.isEmpty()) {
            return null;
        }
        BufferedImage read = HttpHelper.remoteFile(cover, t -> {
            try {
                return ImageIO.read(new ByteArrayInputStream(t));
            } catch (IOException e) {
                log.error("CAN NOT INPUT VIDEO SHOT.", e);
                return null;
            }
        });
        return ImageUtils.imageScale(read, attribute.getWidth(), (int) ((attribute.getWidth() / (float) read.getWidth()) * read.getHeight()));
    }

    /**
     * 旋转
     *
     * @param degree 旋转角度
     */
    @SuppressWarnings("SuspiciousNameCombination")
    private BufferedImage degreeImage(int degree, BufferedImage image) {
        if (degree == 0) return image;

        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage cache = new BufferedImage(height, width, BufferedImage.TYPE_BYTE_BINARY);
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int rgb = image.getRGB(x, y);
                cache.setRGB(y, width - x - 1, rgb);
            }
        }
        return cache;
    }

    /**
     * 商品价格折扣计算
     *
     * @param auto   自动切换
     * @param type   0原价 1百分比 2数值
     * @param fields 变价属性
     * @param obj    商品数据
     */
    private Map<String, Object> refGoodsValue(boolean auto, String type, Map<String, Map<String, String>> fields, Map<String, Object> obj) {
        if (auto || fields == null) return obj;

        for (Map.Entry<String, Map<String, String>> entry : fields.entrySet()) {
            BigDecimal zero = new BigDecimal(0).setScale(2, RoundingMode.UP);
            String key = entry.getKey();
            if (obj.containsKey(key) && !"0".equals(type)) {
                // 值
                Object value = obj.get(entry.getKey());
                if (value == null) {
                    obj.put(key, "");
                    continue;
                }
                Map<String, String> tMap = fields.get(key);
                BigDecimal mValue = new BigDecimal(value.toString());
                BigDecimal tValue = ("0".equals(tMap.get("type")) ? mValue.multiply(new BigDecimal(tMap.get("value"))) : mValue.subtract(new BigDecimal(tMap.get("value")))).setScale(2, RoundingMode.UP);
                obj.put(key, (tValue.compareTo(new BigDecimal(0)) > 0 ? tValue : zero));
            }
        }
        return obj;
    }

    @Override
    public void issued(Map.Entry<Long, List<EptPriceTag>> entry, EptTemplateSubs subs, ModuleConfigure configure, boolean auto) {
        LambdaQueryWrapper<EptResolution> rWrapper = new LambdaQueryWrapper<>();
        rWrapper.select(EptResolution::getMode, EptResolution::getToRotate).eq(EptResolution::getResolutionId, subs.getResolutionId());
        EptResolution resolution = resolutionService.getOne(rWrapper);
        // 模式 (单色/全彩)
        boolean mode = resolution != null && "0".equals(resolution.getMode());
        // 翻转
        int degree = (resolution == null || resolution.getToRotate() == 0) ? 0 : 1;
        // 单色颜色
        ShakeRGB.ShakeColor shakeColor = ShakeRGB.findShakeColor(subs.getDeviceColor());
        // 前置URL
        final String httpPre = VanvConfig.getHttpPre();
        // 按商品分组
        final Map<String, Map<String, Long>> tGoods = new ConcurrentHashMap<>();
        Map<String, List<EptPriceTag>> groups = entry.getValue().stream().collect(Collectors.groupingBy(t -> {
            JSONArray refs = t.getRef() == null ? new JSONArray() : t.getRef();
            String key = "" + t.getGoodsId();
            if (refs.isEmpty()) {
                Map<String, Long> map = new HashMap<>();
                map.put("a", t.getGoodsId());
                tGoods.put(key, map);
            } else {
                key = refs.toJavaList(JSONObject.class).stream().map(t1 -> t1.getString("value")).collect(Collectors.joining("_"));
                Map<String, Long> map = refs.toJavaList(JSONObject.class).stream().filter(t1 -> StrUtils.isNotBlank(t1.getString("label"))).filter(t1 -> StrUtils.isInteger(t1.getString("value"))).collect(Collectors.toMap(object -> object.getString("label").strip(), object -> object.getLong("value"), (v1, v2) -> v1));
                tGoods.put(key, map);
            }
            return key;
        }));

        Set<Long> sets = configure.getSets();
        for (Map.Entry<String, List<EptPriceTag>> t : groups.entrySet()) {
            threadPoolTaskExecutor.execute(() -> {
                BufferedImage image = ImageUtils.defaultBufferImage(subs.getWidth(), subs.getHeight(), refColor(subs.getBackgroundColor()));
                Graphics2D g2d = image.createGraphics();

                int width = image.getWidth();
                int height = image.getHeight();
                int offsetX = 0, offsetY = 0;
                Long defId = null;

                List<MixImageCache> bwList = new ArrayList<>();
                List<MixImageCache> rwList = new ArrayList<>();

                Map<String, Long> tMap = tGoods.get(t.getKey());
                // 分屏渲染
                for (EptTemplateSubs tSubs : subs.getSubs()) {
                    final String alias = tSubs.getAlias();
                    // 转换
                    Long id = tMap.get(alias);
                    if (defId == null && sets != null && sets.contains(id)) {
                        defId = id;
                    }
                    EptGoods refGoods = goodsMapper.selectById(id);
                    // 根据策略切换模版
                    EptTemplateSubs refSubs = auto ? refTemplate(refGoods, subs, t1 -> t1.getSubs().stream().filter(t2 -> alias.equals(t2.getAlias())).findFirst().orElse(null)) : CglibBeanCopierUtils.copyProperties(tSubs, EptTemplateSubs.class);
                    // 渲染分屏
                    if (refSubs == null) continue;
                    // 绘制单屏
                    List<EptAttribute> attributes = refSubs.getAttributes().stream().map(t1 -> CglibBeanCopierUtils.copyProperties(t1, EptAttribute.class)).collect(Collectors.toList());
                    // 有效组件分成动态静态两部分
                    Map<String, List<EptAttribute>> mAttr = attributes.stream().filter(t1 -> StrUtils.isNotBlank(t1.getType())).filter(EptAttribute::isShow).peek(t1 -> t1.setKeep(t1.isKeep() && mode)).collect(Collectors.groupingBy(t1 -> t1.getType().contains("d-") ? "DYNAMIC" : "SHARE"));

                    if (mAttr.isEmpty()) continue;

                    // 背景
                    Color bg = refColor(refSubs.getBackgroundColor());
                    BufferedImage cache = ImageUtils.defaultBufferImage(refSubs.getWidth(), refSubs.getHeight(), bg);

                    // 静态绘制
                    List<EptAttribute> attributeLists = Optional.ofNullable(mAttr.get("SHARE")).orElse(new ArrayList<>());
                    // 动态替换绘制
                    Map<String, Object> obj = refGoodsValue(auto, configure.getType(), configure.getFields(), goodsUtils.refGoods(refGoods));

                    List<EptAttribute> dynamic = Optional.ofNullable(mAttr.get("DYNAMIC")).orElse(new ArrayList<>());
                    rAttr(dynamic, obj, false);
                    attributeLists.addAll(dynamic);
                    try {
                        List<EptTemplateBytes> templateBytes = ImageDrawUtils.drawElements(attributeLists, 1280, tSubs.getDeviceColor(), mode);
                        // 纵轴偏移
                        if ((offsetX + cache.getWidth()) > width) {
                            offsetX = 0;
                            offsetY += cache.getHeight();
                        }
                        // 纵轴偏移
                        if (offsetY + cache.getHeight() > height) {
                            offsetX = cache.getWidth();
                            offsetY = 0;
                        }

                        if (mode) {
                            String bgColor = refSubs.getBackgroundColor();
                            // 白色
                            final int white = (255 << 24) + (255 << 16) + (255 << 8) + 255;

                            BufferedImage bwCache = ImageUtils.createBufferImage(cache.getWidth(), cache.getHeight(), BufferedImage.TYPE_INT_RGB, "black".equals(bgColor) ? Color.BLACK : null);
                            BufferedImage rwCache = ImageUtils.createBufferImage(cache.getWidth(), cache.getHeight(), BufferedImage.TYPE_INT_RGB, "red".equals(bgColor) ? Color.RED : null);
                            mixRGB(templateBytes, cache, shakeColor, (integer, pixels) -> {
                                int pixelsX = pixels.getX();
                                int pixelsY = pixels.getY();
                                int rgb = pixels.getRgb();
                                if (integer == 0) {
                                    bwCache.setRGB(pixelsX, pixelsY, rgb);
                                    rwCache.setRGB(pixelsX, pixelsY, white);
                                } else if (integer == 1) {
                                    bwCache.setRGB(pixelsX, pixelsY, white);
                                    rwCache.setRGB(pixelsX, pixelsY, rgb);
                                } else {
                                    bwCache.setRGB(pixelsX, pixelsY, rgb);
                                    rwCache.setRGB(pixelsX, pixelsY, rgb);
                                }
                            });
                            bwList.add(new MixImageCache(offsetX, offsetY, bwCache));
                            rwList.add(new MixImageCache(offsetX, offsetY, rwCache));
                        } else {
                            RGB(templateBytes, cache);
                        }
                        // 合并
                        g2d.drawImage(cache, offsetX, offsetY, cache.getWidth(), cache.getHeight(), null);
                        // 横轴偏移
                        offsetX += cache.getWidth();
                    } catch (WriterException e) {
                        log.error("{} {} RENDER", refSubs.getName(), alias, e);
                    }
                }

                List<BufferedImage> images = new ArrayList<>();
                if (mode) {
                    BufferedImage tbwCache = ImageUtils.createBufferImage(width, height, BufferedImage.TYPE_BYTE_BINARY, null);
                    Graphics2D graphics = tbwCache.createGraphics();
                    for (MixImageCache cache : bwList) {
                        graphics.drawImage(cache.getCache(), cache.getX(), cache.getY(), null);
                    }
                    graphics.dispose();
                    // 黑白
                    BufferedImage degreeImage = degreeImage(degree, tbwCache);

                    images.add(degreeImage);

                    BufferedImage trwCache = ImageUtils.createBufferImage(width, height, BufferedImage.TYPE_BYTE_BINARY, null);
                    graphics = trwCache.createGraphics();
                    for (MixImageCache cache : rwList) {
                        graphics.drawImage(cache.getCache(), cache.getX(), cache.getY(), null);
                    }
                    graphics.dispose();
                    // 红白
                    images.add(degreeImage(degree, trwCache));
                }
                // 绑定的商品
                EptGoods ref = defId == null ? goodsMapper.selectById(tMap.get("a")) : goodsMapper.selectById(defId);
                Map<String, Object> refGoods = goodsUtils.refGoods(ref);

                // 格式
                String format = mode ? "jpeg" : "png";
                // 绝对路径
                String path = VanvConfig.getTemplateTagPath();
                // 相对路径
                String rPath = FileUtils.relativePath(path, VanvConfig.getProfile());

                try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                    // 写入数据
                    ImageIO.write(image, format, out);
                    // 读取内容
                    byte[] bytes = out.toByteArray();
                    // 存储图片
                    for (EptPriceTag priceTag : t.getValue()) {
                        String imgSrc;
                        // 查询绘制顺序
                        String DRAW_KEY = RedisKey.EACH_PRICE_TAG_DRAW_TIME + priceTag.getTagCode();
                        Long draw_num = redisCacheService.getObjectCache(DRAW_KEY);
                        boolean overwrite = priceTag.getImgSrc() == null || draw_num == null || draw_num < configure.getGroup();
                        // 设置预览图
                        if (overwrite) {
                            imgSrc = bufferImageToURL(config.isOss(), true, bytes/*image*/, path, rPath, priceTag.getTagCode(), format, string -> config.isOss() ? string : httpPre + string);
                            redisCacheService.setObjectCache(DRAW_KEY, configure.getGroup(), 12, TimeUnit.HOURS);
                        } else {
                            imgSrc = priceTag.getImgSrc();
                        }
                        priceTag.setImgSrc(imgSrc);
                        // 移除模版更新
                        priceTag.setTemplateId(null);
                        // 移除商品更新
                        priceTag.setGoodsId(null);
                        if (mode) {
                            StringBuilder builder = new StringBuilder();
                            String rename = StrUtils.subAfterStr(priceTag.getTagCode(), 10);
                            for (int i = 0; i < images.size(); i++) {
                                String str;
                                if (overwrite) {
                                    boolean bmpSvr = config.isBmp() && config.isOss();
                                    str = bufferImageToURL(bmpSvr, !bmpSvr, images.get(i), VanvConfig.getTemplateTagPath(), VanvConfig.getProfile(), rename + "_" + (i + 1), ImageDrawUtils.IMAGE_FORMAT, string -> bmpSvr ? string : httpPre + string);
                                } else {
                                    str = imgSrc.substring(0, imgSrc.lastIndexOf("/")) + "/" + rename + "_" + (i + 1) + ".bmp";
                                }
                                builder.append(str);
                                if (i < images.size() - 1) {
                                    builder.append("#");
                                }
                            }
                            rQueue(priceTag, refGoods, configure.getTrigger(), "" + configure.getGroup(), builder.toString());
                        } else {
                            int nLast = priceTag.getNLast() + 1;
                            priceTag.setNLast(nLast < 0x80 ? nLast : 0x01);
                            rQueue(priceTag, refGoods, configure.getTrigger(), "" + configure.getGroup(), null);
                        }
                    }
                } catch (IOException e) {
                    log.error("ESL IMAGE WRITE TO BYTES ERROR!", e);
                } finally {
                    g2d.dispose();
                }
            });
        }

    }

    /**
     * @param configure 渲染配置
     * @param column    查询列
     * @param val       ID
     */
    @Override
    public void renderBachBySearch(ModuleConfigure configure, SFunction<EptPriceTag, ?> column, Object... val) {
        if (val == null || val.length == 0) {
            log.warn("Missing bound product ID or template ID.");
            return;
        }
        LambdaQueryWrapper<EptPriceTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(val.length == 1, column, val[0]).in(val.length > 1, column, val)
                // 非模板市场模版
                .ne(EptPriceTag::getTemplateId, 0)
                // 模版ID不能为NULL
                .isNotNull(EptPriceTag::getTemplateId)
                // JSON交集
                .or().apply(configure.isProduct(), "JSON_OVERLAPS(JSON_EXTRACT(`ref`,'$[*].value'),JSON_ARRAY(" + Arrays.stream(val).map(t -> "'" + t + "'").collect(Collectors.joining(",")) + "))");

        // 所有相关的价签
        final List<EptPriceTag> tags = priceTagMapper.selectList(wrapper);
        if (tags == null || tags.isEmpty()) {
            log.warn("No ref tags found.");
            return;
        }
        // 触发下发商品集合
        if (configure.isProduct()) {
            Set<Long> collected = Arrays.stream(val).map(t -> (t instanceof Long) ? (Long) t : Long.valueOf(t.toString())).collect(Collectors.toSet());
            configure.setSets(collected);
        }

        executorService.schedule(() -> {
            RedisCacheManage<EptTemplate> cacheManage = new RedisCacheManage<>(RedisKey.JSON_REF_TEMPLATE_DATA, redisCacheService);
            // 使用绑定、自动切换模版
            if (configure.getTemplate() == null || configure.getTemplate().isEmpty()) {
                // 按模版分组
                Map<Long, List<EptPriceTag>> groups = tags.stream().filter(t -> t.getTemplateId() != null).collect(Collectors.groupingBy(EptPriceTag::getTemplateId));
                // 新线程执行
                for (Map.Entry<Long, List<EptPriceTag>> entry : groups.entrySet()) {
                    EptTemplateSubs subs = cacheManage.readCache(entry.getKey(), templateMapper, EptTemplate::getTemplateData, t -> t.getObject("stage", EptTemplateSubs.class));
                    if (subs == null) {
                        log.warn("No templates related to {} were found.", entry.getKey());
                        continue;
                    }
                    issued(entry, subs, configure, true);
                }
                return;
            }
            // 使用指定的模版
            final Map<Long, Long> mTemplate = configure.getTemplate();
            Map<Long, List<EptPriceTag>> groups = tags.stream().peek(t -> {
                Long templateId = mTemplate.containsKey(t.getResolutionId()) ? mTemplate.get(t.getResolutionId()) : t.getTemplateId();
                t.setTemplateId(templateId);
            }).filter(t -> t.getTemplateId() != null).collect(Collectors.groupingBy(EptPriceTag::getTemplateId));
            for (Map.Entry<Long, List<EptPriceTag>> entry : groups.entrySet()) {
                EptTemplateSubs subs = cacheManage.readCache(entry.getKey(), templateMapper, EptTemplate::getTemplateData, t -> t.getObject("stage", EptTemplateSubs.class));
                if (subs == null) {
                    log.warn("No templates related to {} were found.", entry.getKey());
                    continue;
                }
                issued(entry, subs, configure, false);
            }
        }, 500, TimeUnit.MILLISECONDS);
    }

    @Override
    public void issuedRGB(Map.Entry<Long, List<EptMediaDevice>> entry, EptTemplateSubs subs, ModuleConfigure configure, boolean auto) {
        // 按商品分组
        final Map<String, Map<String, Long>> tGoods = new ConcurrentHashMap<>();
        Map<String, List<EptMediaDevice>> collected = entry.getValue().stream().collect(Collectors.groupingBy(t -> {

            JSONArray refs = t.getRef() == null ? new JSONArray() : t.getRef();

            String key = refs.toJavaList(JSONObject.class).stream().map(t1 -> t1.getString("value")).collect(Collectors.joining("_"));
            Map<String, Long> map = refs.toJavaList(JSONObject.class).stream().filter(t1 -> StrUtils.isNotBlank(t1.getString("label"))).filter(t1 -> StrUtils.isInteger(t1.getString("value"))).collect(Collectors.toMap(object -> object.getString("label").strip(), object -> object.getLong("value"), (v1, v2) -> v1));
            tGoods.put(key, map);
            return key;
        }));

        Set<Long> sets = configure.getSets();
        for (Map.Entry<String, List<EptMediaDevice>> t : collected.entrySet()) {
            threadPoolTaskExecutor.execute(() -> {
                BufferedImage image = ImageUtils.defaultBufferImage(subs.getWidth(), subs.getHeight(), refColor(subs.getBackgroundColor()));
                Graphics2D g2d = image.createGraphics();

                int width = image.getWidth();
                int height = image.getHeight();
                int offsetX = 0, offsetY = 0;
                Long defId = null;

                Map<String, Long> tMap = tGoods.get(t.getKey());
                // 分屏渲染
                for (EptTemplateSubs tSubs : subs.getSubs()) {
                    final String alias = tSubs.getAlias();
                    // 转换
                    Long id = tMap.get(alias);
                    if (defId == null && sets != null && sets.contains(id)) {
                        defId = id;
                    }
                    EptGoods refGoods = goodsMapper.selectById(id);
                    // 根据策略切换模版
                    EptTemplateSubs refSubs = auto ? refTemplate(refGoods, subs, t1 -> t1.getSubs().stream().filter(t2 -> alias.equals(t2.getAlias())).findFirst().orElse(null)) : CglibBeanCopierUtils.copyProperties(tSubs, EptTemplateSubs.class);
                    // 渲染分屏
                    if (refSubs == null) continue;
                    // 绘制单屏
                    List<EptAttribute> attributes = refSubs.getAttributes().stream().map(t1 -> CglibBeanCopierUtils.copyProperties(t1, EptAttribute.class)).collect(Collectors.toList());
                    // 有效组件分成动态静态两部分
                    Map<String, List<EptAttribute>> mAttr = attributes.stream().filter(t1 -> StrUtils.isNotBlank(t1.getType())).filter(EptAttribute::isShow).peek(t1 -> t1.setKeep(t1.isKeep())).collect(Collectors.groupingBy(t1 -> t1.getType().contains("d-") ? "DYNAMIC" : "SHARE"));

                    if (mAttr.isEmpty()) continue;

                    // 背景
                    Color bg = refColor(refSubs.getBackgroundColor());
                    BufferedImage cache = ImageUtils.defaultBufferImage(refSubs.getWidth(), refSubs.getHeight(), bg);

                    // 静态绘制
                    List<EptAttribute> attributeLists = Optional.ofNullable(mAttr.get("SHARE")).orElse(new ArrayList<>());
                    // 动态替换绘制
                    Map<String, Object> obj = refGoodsValue(auto, configure.getType(), configure.getFields(), goodsUtils.refGoods(refGoods));

                    List<EptAttribute> dynamic = Optional.ofNullable(mAttr.get("DYNAMIC")).orElse(new ArrayList<>());
                    rAttr(dynamic, obj, false);
                    attributeLists.addAll(dynamic);
                    try {
                        List<EptTemplateBytes> templateBytes = ImageDrawUtils.drawElements(attributeLists, 1280, tSubs.getDeviceColor(), false);
                        // 纵轴偏移
                        if ((offsetX + cache.getWidth()) > width) {
                            offsetX = 0;
                            offsetY += cache.getHeight();
                        }
                        // 纵轴偏移
                        if (offsetY + cache.getHeight() > height) {
                            offsetX = cache.getWidth();
                            offsetY = 0;
                        }
                        RGB(templateBytes, cache);
                        // 合并
                        g2d.drawImage(cache, offsetX, offsetY, cache.getWidth(), cache.getHeight(), null);
                        // 横轴偏移
                        offsetX += cache.getWidth();
                    } catch (WriterException e) {
                        log.error("{} {} RENDER", refSubs.getName(), alias, e);
                    }
                }

                // 绑定的商品
                EptGoods ref = defId == null ? goodsMapper.selectById(tMap.get("a")) : goodsMapper.selectById(defId);
                Map<String, Object> refGoods = goodsUtils.refGoods(ref);

                // 绝对路径
                String path = VanvConfig.getTemplateTagPath();
                // 相对路径
                String rPath = FileUtils.relativePath(path, VanvConfig.getProfile());

                // 有版本的输出PNG
                Map<String, List<EptMediaDevice>> fMap = t.getValue().stream().collect(Collectors.groupingBy(t12 -> (t12.getFwVersion() == null || t12.getFwVersion().isEmpty()) ? "jpeg" : "png"));
                for (Map.Entry<String, List<EptMediaDevice>> fEntry : fMap.entrySet()) {
                    // 格式
                    String format = fEntry.getKey();
                    try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                        // 写入数据
                        ImageIO.write(image, format, out);
                        // 读取内容
                        byte[] bytes = out.toByteArray();
                        // 设置参数
                        for (EptMediaDevice t1 : fEntry.getValue()) {
                            // 查询绘制顺序
                            String DRAW_KEY = RedisKey.EACH_PRICE_TAG_DRAW_TIME + t1.getMediaId();
                            Long draw_num = redisCacheService.getObjectCache(DRAW_KEY);
                            // 设置预览图
                            String imgSrc;
                            if (t1.getUri() == null || draw_num == null || draw_num < configure.getGroup()) {
                                imgSrc = bufferImageToURL(config.isOss(), false, bytes, path, rPath, t1.getMediaId(), format, string -> config.isOss() ? string : VanvConfig.getHttpPre() + string);
                                redisCacheService.setObjectCache(DRAW_KEY, configure.getGroup(), 12, TimeUnit.HOURS);
                            } else {
                                imgSrc = t1.getUri();
                            }
                            t1.setUri(imgSrc);
                            // 移除模版更新
                            t1.setTemplateId(null);

                            int nLast = t1.getNLast() + 1;
                            t1.setNLast(nLast < 0x80 ? nLast : 0x01);
                            // 更新价签
                            if (/*true || */mediaDeviceMapper.updateById(t1) == 0) {
                                log.error("TEMPLATE RENDER: [{}] 更新失败", t1.getMediaId());
                                return;
                            }
                            // 队列ID
                            long queueId = StrUtils.snowId();
                            // LCD下发记录
                            if (imgSrc != null) {
                                EptMediaQueue media = new EptMediaQueue();
                                // 任务ID
                                media.setQueueId(queueId);
                                // LCD编码
                                media.setMediaId(t1.getMediaId());
                                // 商品ID
                                media.setGoodsId((Long) refGoods.get("goodsId"));
                                // 商品条码
                                media.setBarCode((String) refGoods.get("barCode"));
                                // 商品名称
                                media.setGoodsName((String) refGoods.get("goodsName"));
                                // 商品零售价
                                media.setRetailPrice((BigDecimal) refGoods.get("retailPrice"));
                                // 下发门店
                                media.setDeptId(t1.getDeptId());
                                // 下发尺寸
                                media.setResolutionId(t1.getResolutionId());
                                // 下发时间
                                media.setSendTime(new Date());
                                // 下发类型
                                media.setTriggerType(configure.getTrigger());
                                // 数据版本
                                media.setNLast(nLast);
                                // 状态
                                media.setStatus(QueueStatus.UPDATING);
                                if (!mediaQueueService.save(media)) {
                                    log.error("LCD下发任务存储失败 {} : {}", t1.getMediaId(), refGoods.get("goodsName"));
                                }
                            }
                        }
                    } catch (IOException e) {
                        log.error("RGB IMAGE WRITE TO BYTES ERROR!", e);
                    } finally {
                        g2d.dispose();
                    }
                }
            });
        }
    }

    @Override
    public void renderRGBBySearch(ModuleConfigure configure, SFunction<EptMediaDevice, ?> column, Object... val) {
        if (val == null || val.length == 0) {
            log.warn("Missing bound product ID or template ID.");
            return;
        }
        LambdaQueryWrapper<EptMediaDevice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(column != null && val.length == 1, column, val[0]).in(column != null && val.length > 1, column, val)
                // 非模板市场模版
                .ne(EptMediaDevice::getTemplateId, 0)
                // 模版ID不能为NULL
                .isNotNull(EptMediaDevice::getTemplateId)
                // JSON交集
                .apply(configure.isProduct(), "JSON_OVERLAPS(JSON_EXTRACT(`ref`,'$[*].value'),JSON_ARRAY(" + Arrays.stream(val).map(t -> "'" + t + "'").collect(Collectors.joining(",")) + "))");

        // 所有相关的价签
        final List<EptMediaDevice> mDevices = mediaDeviceMapper.selectList(wrapper);
        if (mDevices == null || mDevices.isEmpty()) {
            log.warn("No ref devices found.");
            return;
        }

        // 根据版本号决定渲染逻辑
        Map<Boolean, List<EptMediaDevice>> tMap = mDevices.stream().collect(Collectors.groupingBy(t -> {
            String version = t.getFwVersion();
            if (version != null && !version.isEmpty()) {
                Long nVersion = StrUtils.version2integer("1.3.0");
                Long tVersion = StrUtils.version2integer(version);
                return tVersion >= nVersion;
            }
            return false;
        }));

        // 触发下发商品集合
        if (configure.isProduct()) {
            Set<Long> collected = Arrays.stream(val).map(t -> (t instanceof Long) ? (Long) t : Long.valueOf(t.toString())).collect(Collectors.toSet());
            configure.setSets(collected);
        }

        // 新版本渲染
        List<EptMediaDevice> deviceList = tMap.get(true);
        if (deviceList != null && !deviceList.isEmpty()) {
            SpringUtils.getBean(IEptMediaDeviceService.class).branch(configure, deviceList);
        }

        // 旧版本渲染
        List<EptMediaDevice> devices = tMap.get(false);
        if (devices != null && !devices.isEmpty()) {
            executorService.schedule(() -> {
                RedisCacheManage<EptTemplate> manage = new RedisCacheManage<>(RedisKey.JSON_REF_TEMPLATE_DATA, redisCacheService);
                // 使用绑定、自动切换模版
                if (configure.getTemplate() == null || configure.getTemplate().isEmpty()) {
                    // 按模版分组
                    Map<Long, List<EptMediaDevice>> groups = devices.stream().filter(t -> t.getTemplateId() != null).collect(Collectors.groupingBy(EptMediaDevice::getTemplateId));
                    // 新线程执行
                    for (Map.Entry<Long, List<EptMediaDevice>> entry : groups.entrySet()) {
                        EptTemplateSubs subs = manage.readCache(entry.getKey(), templateMapper, EptTemplate::getTemplateData, t -> t.getObject("stage", EptTemplateSubs.class));
                        if (subs == null) {
                            log.warn("No templates related to {} were found.", entry.getKey());
                            continue;
                        }
                        issuedRGB(entry, subs, configure, true);
                    }
                    return;
                }
                // 使用指定的模版
                final Map<Long, Long> mTemplate = configure.getTemplate();
                Map<Long, List<EptMediaDevice>> groups = devices.stream().peek(t -> {
                    Long templateId = mTemplate.containsKey(t.getResolutionId()) ? mTemplate.get(t.getResolutionId()) : t.getTemplateId();
                    t.setTemplateId(templateId);
                }).filter(t -> t.getTemplateId() != null).collect(Collectors.groupingBy(EptMediaDevice::getTemplateId));
                for (Map.Entry<Long, List<EptMediaDevice>> entry : groups.entrySet()) {
                    EptTemplateSubs subs = manage.readCache(entry.getKey(), templateMapper, EptTemplate::getTemplateData, t -> t.getObject("stage", EptTemplateSubs.class));
                    if (subs == null) {
                        log.warn("No templates related to {} were found.", entry.getKey());
                        continue;
                    }
                    issuedRGB(entry, subs, configure, false);
                }
            }, 500, TimeUnit.MILLISECONDS);
        }
    }
}