package com.vanvov.modules.common.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONPath;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.google.zxing.WriterException;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.enums.QueueError;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.enums.TriggerType;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.utils.paint.ImageDrawUtils;
import com.vanvov.common.utils.paint.ImageUtils;
import com.vanvov.common.utils.paint.RGBPixels;
import com.vanvov.common.utils.paint.ShakeRGB;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.modules.common.domain.*;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.common.utils.GoodsUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.mapper.EptGoodsMapper;
import com.vanvov.modules.priceTag.domain.EptGoodsRef;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.mapper.EptPriceTagMapper;
import com.vanvov.modules.priceTag.mapper.EptTagGoodsRefMapper;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.domain.EptTemplateRef;
import com.vanvov.modules.template.mapper.EptTemplateMapper;
import com.vanvov.modules.template.mapper.EptTemplateRefMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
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

    private final EptTemplateRefMapper templateRefMapper;

    private final EptPriceTagMapper priceTagMapper;

    private final EptTagGoodsRefMapper tagGoodsRefMapper;

    private final EptGoodsMapper goodsMapper;

    private final IEptStationService stationService;

    private final IEptResolutionService resolutionService;

    private final IEptSendQueueService queueService;

    private final RedisCacheService redisCacheService;

    private final ScheduledExecutorService executorService;

    private final GoodsUtils goodsUtils;

    /**
     * @param resolutionId 尺寸ID
     * @return 价签下发旋转的角度
     */
    private int degreeImage(Serializable resolutionId) {
        if (resolutionId != null) {
            EptResolution resolution = resolutionService.getById(resolutionId);
            return (resolution == null || resolution.getToRotate() == 0) ? 0 : ImageDrawUtils.IMAGE_DEGREE;
        }
        return 0;
    }

    /**
     * @param id   模版ID
     * @param func 回调
     */
    @Override
    public <T> T readCacheTemplate(Long id, Function<String, T> func) {
        String string = redisCacheService.getHashMap(RedisKey.TEMPLATE_CACHE, "" + id);
        // 缓存中不存在模版数据
        if (string == null || string.isEmpty()) {
            // 从数据库中读取
            EptTemplate value = templateMapper.selectById(id);
            if (value == null) {
                throw new CustomI18nException("template.data.not.found", id);
            }
            string = value.getTemplateData();
            if (!JSON.isValid(string)) {
                throw new CustomI18nException("template.data.not.found", id);
            }
            // 缓存到redis中
            writeCacheTemplate(id, string);
        }
        return func.apply(string);
    }

    /**
     * @param id 模板ID
     */
    @Deprecated
    @Override
    public EptTemplateJson readCacheTemplate(Long id) {
        return readCacheTemplate(id, string -> {
            // 兼容旧模版尺寸ID命名
            string = string.replace("templateResolution", "resolutionId");
            EptTemplateJson jo = JSON.parseObject(string, EptTemplateJson.class);
            // 设置ID
            jo.getStage().setId(id);
            return jo;
        });
    }

    /**
     * @param id 模版ID
     */
    @Override
    public void writeCacheTemplate(Long id, String data) {
        redisCacheService.setHashMap(RedisKey.TEMPLATE_CACHE, String.valueOf(id), data);
    }

    /**
     * @param serializables 模版ID
     */
    @Override
    public int deleteCacheTemplate(Long[] serializables) {
        return redisCacheService.removeHashMap(RedisKey.TEMPLATE_CACHE, Arrays.stream(serializables).map(String::valueOf).toArray(Object[]::new));
    }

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
        if (photo == null) return;
        // 查询绑定的基站
        String num = stationService.lambdaQuery().select(EptStation::getStationNum).eq(EptStation::getStationId, t.getStationId()).oneOpt().map(EptStation::getStationNum).orElse("");
        EptSendQueue queue = new EptSendQueue();
        // 队列ID
        long queueId = StrUtils.snowId();
        queue.setQueueId(queueId);
        // 读取流水ID
        String key = RedisKey.TAG_QUEUE_INCREMENT + t.getTagCode();
        if (redisCacheService.hashObject(key)) {
            // 重置流水号
            int integer = (Integer) redisCacheService.getObjectCache(key) + 2;
            if ((Short.MAX_VALUE - 1) < integer) {
                redisCacheService.deleteObject(key);
            }
        }
        redisCacheService.increment(key, 2);
        // 任务ID
        queue.setPacketSn(redisCacheService.getObjectCache(key));
        // 签编码
        queue.setTagCode(t.getTagCode());
        // 设置待更新
        queue.setStatus(QueueStatus.READY);
        // 下发商品ID
        queue.setGoodsId((Long) goods.get("goodsId"));
        // 下发条码
        queue.setBarCode((String) goods.get("barCode"));
        // 下发商品名称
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
                    attribute.setImg((String) photo);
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
     * @param bgColor 画布背景色
     * @param bytes   模版数据
     * @param color   颜色
     * @param func    消费端
     */
    @Override
    public void mixRGBPixels(String bgColor, List<EptTemplateBytes> bytes, String color, int degree, int width, int height, Consumer<BufferedImage[]> func) {
        if (bytes == null || bytes.isEmpty()) {
            return;
        }
        // 翻转
        final boolean rotate = degree != 0;
        // 颜色
        final ShakeRGB.ShakeColor shakeColor = ShakeRGB.findShakeColor(color);
        // 查找色
        final ShakeRGB.RGBTriple[] triples = new ShakeRGB.RGBTriple[]{new ShakeRGB.RGBTriple(0, 0, 0), new ShakeRGB.RGBTriple(255, (shakeColor.ordinal() == 1) ? 0 : 255, 0), new ShakeRGB.RGBTriple(255, 255, 255)};
        // 白色
        final int white = (255 << 24) + (255 << 16) + (255 << 8) + 255;
        // 黑色
        final int black = 255 << 24;

        // 效果图
        BufferedImage[] cache = new BufferedImage[3];
        cache[0] = ImageUtils.defaultBufferImage(width, height, ImageUtils.str2color(bgColor));
        // 画布
        for (int i = 1; i < cache.length; i++) {
            Color bgColour = null;
            if (i == 1 && "black".equalsIgnoreCase(bgColor)) {
                bgColour = Color.BLACK;
            } else if (i == 2 && "red".equalsIgnoreCase(bgColor)) {
                bgColour = Color.RED;
            }
            cache[i] = ImageUtils.createBufferImage(rotate ? height : width, rotate ? width : height, BufferedImage.TYPE_BYTE_BINARY, bgColour == null ? Color.WHITE : bgColour);
        }
        bytes.stream().sorted(Comparator.comparingInt(EptTemplateBytes::getZ)).forEach(t -> {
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
                    // 颜色近似值
                    byte near = ShakeRGB.findNearestColor(new ShakeRGB.RGBTriple(rx, gx, bx), triples);

                    // 坐标偏移量
                    int offsetX_0 = (x + i);
                    int offsetY_0 = (y + j);
                    // 预览效果
                    if (offsetX_0 < width && offsetY_0 < height && offsetX_0 > 0 && offsetY_0 > 0) {
                        if (near == 0) {
                            cache[0].setRGB(offsetX_0, offsetY_0, black);// 提取黑色
                        } else if (near == 1) {
                            cache[0].setRGB(offsetX_0, offsetY_0, rgb);// 保持颜色
                        } else {
                            cache[0].setRGB(offsetX_0, offsetY_0, white);
                        }
                    }
                    int offsetX = rotate ? (y + j) : (x + i);
                    int offsetY = rotate ? (width - x - i) : (y + j);
                    // 二值化效果
                    for (int index = 1; index < cache.length; index++) {
                        if (offsetX >= cache[index].getWidth() || offsetY >= cache[index].getHeight() || offsetX < 0 || offsetY < 0) {
                            continue;
                        }
                        if (index == 1 && near == 0) {
                            cache[index].setRGB(offsetX, offsetY, black);// 黑色
                        } else if (index == 1) {
                            cache[index].setRGB(offsetX, offsetY, white);// 白色
                        } else {
                            cache[index].setRGB(offsetX, offsetY, near == 0 ? white : rgb);// 提取红色/黄色
                        }
                    }
                }
            }
        });
        func.accept(cache);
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
    public <T> T vMigrate(Supplier<String> func1, Function<JSONObject, T> func2) {
        String string = func1.get();
        if (!JSON.isValid(string)) return null;

        JSONObject object = JSON.parseObject(string);
        // JSON版本切换
        if (!JSONPath.contains(string, "$.stage.subs") || object.getJSONObject("stage").getJSONArray("subs").isEmpty()) {

            JSONPath.set(object, "$.stage.version", "甲");
            JSONPath.set(object, "$.stage.split", "0");
            List<EptAttribute> attributes = object.getObject("templateList", new TypeReference<>() {
            });
            EptTemplateSubs subs = object.getObject("stage", EptTemplateSubs.class);
            subs.setAttributes(attributes == null ? new ArrayList<>() : attributes);
            subs.setAlias("a");

            JSONPath.set(object, "$.stage.subs", List.of(subs));
        }
        return func2.apply(object);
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
        LambdaQueryWrapper<EptTemplateRef> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(EptTemplateRef::getTemplateRefId, EptTemplateRef::getTemplateRefName).eq(EptTemplateRef::getTemplateId, jo.getId());
        Map<String, EptTemplateSubs> rMap = new HashMap<>();
        for (EptTemplateRef templateRef : templateRefMapper.selectList(wrapper)) {
            EptTemplateSubs cache = readCacheTemplate(templateRef.getTemplateRefId(), string -> JSON.parseObject(string).getObject("stage", EptTemplateSubs.class));
            if (cache == null) continue;
            String refName = templateRef.getTemplateRefName();
            rMap.put(refName, cache);
        }

        final String STOCK = "stock", SALE = "salePrice", MEMBER = "memberPrice";
        // 库存模版
        if (rMap.containsKey(STOCK) && ref.getStock() != null && ref.getStock() == 0) {
            return func.apply(rMap.get(STOCK));
        }
        // 促销模版
        if (rMap.containsKey(SALE) && ref.getSalePrice() != null) {
            Date begin = ref.getPromotionBegin();
            Date end = ref.getPromotionEnd();
            Date now = new Date();
            if ((begin == null || end == null) || (begin.before(now) && end.after(now))) {
                return func.apply(rMap.get(SALE));
            }
        }
        // 会员模版
        if (rMap.containsKey(MEMBER) && ref.getMemberPrice() != null) {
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

    /**
     * @param subs 模版数据
     * @param func 回调
     */
    @Override
    public <T> T multi(EptTemplateSubs subs, Function<BufferedImage, T> func) {
        if (subs == null) {
            throw new CustomI18nException("template.config.empty");
        }

        BufferedImage image = ImageUtils.defaultBufferImage(subs.getWidth(), subs.getHeight(), refColor(subs.getBackgroundColor()));
        // 主绑定商品
        EptGoods ref = goodsMapper.selectById(subs.getGoodsId());
        List<EptTemplateSubs> subsLists = subs.getSubs();
        log.info("MULTI => name: {} id: {} size: {} deviceColor:{} subsSize:{}", subs.getName(), subs.getId(), subs.getBackgroundColor(), subs.getDeviceColor(), subsLists.size());

        if (!subsLists.isEmpty()) {
            // 模式 (全彩/单色)
            LambdaQueryWrapper<EptResolution> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(EptResolution::getMode).eq(EptResolution::getResolutionId, subs.getResolutionId());
            boolean mode = resolutionService.getOneOpt(wrapper).map(t -> "0".equals(t.getMode())).orElse(false);
            // 颜色
            ShakeRGB.ShakeColor shakeColor = ShakeRGB.findShakeColor(subs.getDeviceColor());

            Graphics2D g2d = image.createGraphics();
            int width = image.getWidth();
            int offsetX = 0, offsetY = 0;

            for (EptTemplateSubs tSubs : subsLists) {
                final String alias = tSubs.getAlias();
                log.info("alias: {} attributes: {}", alias, tSubs.getAttributes().size());
                // 转换
                EptTemplateSubs refSubs;
                EptGoods refGoods = tSubs.getGoodsId() == null ? ref : (goodsMapper.selectById(tSubs.getGoodsId()));
                refSubs = refTemplate(refGoods, subs, t -> t.getSubs().stream().filter(t1 -> alias.equals(t1.getAlias())).findFirst().orElse(null));

                if (refSubs == null) continue;
                // 单面绘制
                List<EptAttribute> attributes = refSubs.getAttributes();
                // 有效组件分成动态静态两部分
                Map<String, List<EptAttribute>> mAttr = attributes.stream().filter(t -> StrUtils.isNotBlank(t.getType())).filter(EptAttribute::isShow).peek(t -> t.setKeep(t.isKeep() && mode)).collect(Collectors.groupingBy(t -> t.getType().contains("d-") ? "DYNAMIC" : "SHARE"));

                if (mAttr.isEmpty()) continue;
                // 背景
                Color bg = refColor(refSubs.getBackgroundColor());
                BufferedImage cache = ImageUtils.defaultBufferImage(refSubs.getWidth(), refSubs.getHeight(), bg);
                // 静态绘制
                List<EptAttribute> attributeLists = Optional.ofNullable(mAttr.get("SHARE")).orElse(new ArrayList<>());
                // 动态替换绘制
                Map<String, Object> obj = goodsUtils.refGoods(refGoods);
                List<EptAttribute> dynamic = Optional.ofNullable(mAttr.get("DYNAMIC")).orElse(new ArrayList<>());
                rAttr(dynamic, obj, true);
                attributeLists.addAll(dynamic);

                try {
                    List<EptTemplateBytes> templateBytes = ImageDrawUtils.drawElements(attributes, 1280, tSubs.getDeviceColor());
                    if (mode) {
                        mixRGB(templateBytes, cache, shakeColor, (integer, rgbPixels) -> log.debug("{} => {}", integer, rgbPixels));
                    } else {
                        RGB(templateBytes, cache);
                    }
                    if ((offsetX + cache.getWidth()) > width) {
                        offsetX = 0;
                        // 纵轴偏移
                        offsetY += cache.getHeight();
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

                Map<String, String> tMap = fields.get(key);
                BigDecimal mValue = new BigDecimal(value.toString());
                BigDecimal tValue = ("0".equals(tMap.get("type")) ? mValue.multiply(new BigDecimal(tMap.get("value"))) : mValue.subtract(new BigDecimal(tMap.get("value")))).setScale(2, RoundingMode.UP);
                obj.put(key, (tValue.compareTo(new BigDecimal(0)) > 0 ? tValue : zero));
            }
        }
        return obj;
    }

    private void multi(Map.Entry<Long, List<EptPriceTag>> entry, EptTemplateSubs subs, ModuleConfigure configure, boolean auto) {
        // 模式 (全彩/单色)
        LambdaQueryWrapper<EptResolution> rWrapper = new LambdaQueryWrapper<>();
        rWrapper.select(EptResolution::getMode).eq(EptResolution::getResolutionId, subs.getResolutionId());
        boolean mode = resolutionService.getOneOpt(rWrapper).map(t -> "0".equals(t.getMode())).orElse(false);
        // 翻转
        int degree = degreeImage(subs.getResolutionId());
        // 单色颜色
        ShakeRGB.ShakeColor shakeColor = ShakeRGB.findShakeColor(subs.getDeviceColor());
        // 前置URL
        final String httpPre = VanvConfig.getHttpPre();

        // 按商品分组
        executorService.schedule(() -> {
            final Map<String, Map<String, Long>> tGoods = new ConcurrentHashMap<>();
            Map<String, List<EptPriceTag>> collected = entry.getValue().stream().collect(Collectors.groupingBy(t -> {
                LambdaQueryWrapper<EptGoodsRef> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(EptGoodsRef::getTagId, t.getTagId());
                List<EptGoodsRef> refs = tagGoodsRefMapper.selectList(queryWrapper);

                String key = "" + t.getGoodsId();
                if (refs == null || refs.isEmpty()) {
                    Map<String, Long> map = new HashMap<>();
                    map.put("none", t.getGoodsId());
                    tGoods.put(key, map);
                } else {
                    key = refs.stream().map(t1 -> "" + t1.getGoodsRefId()).collect(Collectors.joining("_"));
                    tGoods.put(key, refs.stream().collect(Collectors.toMap(t1 -> t1.getAlias().strip(), EptGoodsRef::getGoodsRefId, (v1, v2) -> v1)));
                }
                return key;
            }));

            collected.entrySet().parallelStream().forEach(t -> {
                BufferedImage image = ImageUtils.defaultBufferImage(subs.getWidth(), subs.getHeight(), refColor(subs.getBackgroundColor()));
                Graphics2D g2d = image.createGraphics();

                int width = image.getWidth();
                int height = image.getHeight();
                int offsetX = 0, offsetY = 0;

                Map<Integer, BufferedImage> mBuffer = new HashMap<>();
                if (mode) {
                    mBuffer.put(0, ImageUtils.createBufferImage(width, height, BufferedImage.TYPE_BYTE_BINARY, null));
                    mBuffer.put(1, ImageUtils.createBufferImage(width, height, BufferedImage.TYPE_BYTE_BINARY, null));
                }

                Map<String, Long> tMap = tGoods.get(t.getKey());
                // 分屏渲染
                for (EptTemplateSubs tSubs : subs.getSubs()) {
                    final String alias = tSubs.getAlias();
                    // 转换
                    EptGoods refGoods = "none".equals(t.getKey()) ? goodsMapper.selectById(tMap.get("none")) : goodsMapper.selectById(tMap.get(alias));
                    // 根据策略切换模版
                    EptTemplateSubs refSubs = auto ? refTemplate(refGoods, subs, t1 -> t1.getSubs().stream().filter(t2 -> alias.equals(t2.getAlias())).findFirst().orElse(null)) : subs;
                    // 渲染分屏
                    if (refSubs == null) continue;
                    // 单面绘制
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
                        List<EptTemplateBytes> templateBytes = ImageDrawUtils.drawElements(attributes, 1280, tSubs.getDeviceColor());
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
                            int cx = offsetX, cy = offsetY;
                            mixRGB(templateBytes, cache, shakeColor, (integer, rgbPixels) -> {
                                int pixelsX = rgbPixels.getX();
                                int pixelsY = rgbPixels.getY();
                                int rgb = rgbPixels.getRgb();
                                if (integer == 0 || integer == 2) {
                                    mBuffer.get(0).setRGB(cx + pixelsX, cy + pixelsY, rgb);
                                } else {
                                    mBuffer.get(1).setRGB(cx + pixelsX, cy + pixelsY, rgb);
                                }
                            });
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
                // 下发图片,旋转
                if (mode) {
                    mBuffer.put(0, degreeImage(degree, mBuffer.get(0)));
                    mBuffer.put(1, degreeImage(degree, mBuffer.get(1)));
                }
                // 绑定的商品
                EptGoods ref = "none".equals(t.getKey()) ? goodsMapper.selectById(tMap.get("none")) : goodsMapper.selectById(tMap.get("a"));
                // 设置参数
                for (EptPriceTag t1 : t.getValue()) {
                    // 设置预览图
                    String imgSrc = FileUtils.bufferImageToFile(VanvConfig.getTemplateTagPath(), t1.getTagCode(), ImageDrawUtils.IMAGE_FORMAT, image, VanvConfig.getProfile());
                    t1.setImgSrc(imgSrc);

                    if (mode) {
                        StringBuilder builder = new StringBuilder();
                        for (Map.Entry<Integer, BufferedImage> tEntry : mBuffer.entrySet()) {
                            Integer i = tEntry.getKey();
                            String str = FileUtils.bufferImageToFile(VanvConfig.getTemplateTagPath(), t1.getTagCode() + (i + 1), ImageDrawUtils.IMAGE_FORMAT, tEntry.getValue(), VanvConfig.getProfile());
                            builder.append(httpPre).append(str);
                            if (i < mBuffer.size() - 1) {
                                builder.append("#");
                            }
                        }
                        rQueue(t1, goodsUtils.refGoods(ref), configure.getTrigger(), configure.getBatchName(), builder.toString());
                    } else {
                        int nLast = t1.getNLast() + 1;
                        t1.setNLast(nLast < 10 ? nLast : 1);
                        rQueue(t1, goodsUtils.refGoods(ref), configure.getTrigger(), configure.getBatchName(), null);
                    }
                }
            });
        }, 100, TimeUnit.MILLISECONDS);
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
        wrapper.select(EptPriceTag::getTagId, EptPriceTag::getTagCode, EptPriceTag::getTemplateId, EptPriceTag::getStationId, EptPriceTag::getGoodsId, EptPriceTag::getDeptId, EptPriceTag::getResolutionId, EptPriceTag::getNLast)
                .eq(val.length == 1, column, val[0])
                .in(val.length > 1, column, val)
                .ne(EptPriceTag::getTemplateId, 0)
                .isNotNull(EptPriceTag::getTemplateId);

        // 所有相关的价签
        final List<EptPriceTag> tags = priceTagMapper.selectList(wrapper);
        if (tags == null || tags.isEmpty()) {
            log.warn("No associated tags found.");
            return;
        }
        // 延迟500ms执行
        executorService.schedule(() -> {
            // 使用绑定、自动切换模版
            if (configure.getTemplate() == null || configure.getTemplate().isEmpty()) {
                // 按模版分组
                Map<Long, List<EptPriceTag>> groups = tags.stream().collect(Collectors.groupingBy(EptPriceTag::getTemplateId));
                // 新线程执行
                for (Map.Entry<Long, List<EptPriceTag>> entry : groups.entrySet()) {
                    EptTemplateSubs subs = readCacheTemplate(entry.getKey(), string -> vMigrate(() -> string, object -> null == object ? null : object.getObject("stage", EptTemplateSubs.class)));
                    if (subs == null) {
                        log.warn("No templates related to {} were found.", entry.getKey());
                        continue;
                    }
                    multi(entry, subs, configure, true);
                }
                return;
            }
            // 使用指定的模版
            final Map<Long, Long> mTemplate = configure.getTemplate();
            Map<Long, List<EptPriceTag>> groups = tags.stream().collect(Collectors.groupingBy(t -> mTemplate.containsKey(t.getResolutionId()) ? mTemplate.get(t.getResolutionId()) : t.getTemplateId()));
            for (Map.Entry<Long, List<EptPriceTag>> entry : groups.entrySet()) {
                EptTemplateSubs subs = readCacheTemplate(entry.getKey(), string -> vMigrate(() -> string, object -> null == object ? null : object.getObject("stage", EptTemplateSubs.class)));
                if (subs == null) {
                    log.warn("No templates related to {} were found.", entry.getKey());
                    continue;
                }
                multi(entry, subs, configure, false);
            }
        }, 500, TimeUnit.MILLISECONDS);
    }
}