package com.vanvov.modules.v2.common.mqtt.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.paint.ImageDrawUtils;
import com.vanvov.common.utils.paint.SnakeRGB;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.mapper.EptGoodsMapper;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.json.EptTemplateJson;
import com.vanvov.modules.template.mapper.EptTemplateMapper;
import com.vanvov.modules.v2.common.mqtt.topic.TagSend;
import com.vanvov.modules.v2.common.utils.FileUtils;
import com.vanvov.modules.v2.common.utils.StrUtils;
import com.vanvov.mqtt.client.MqttService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.awt.image.BufferedImage;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/12/2 10:57
 * @description:
 */
@Slf4j
@AllArgsConstructor(onConstructor_ = @Autowired)
@Component
public class SendServiceImpl implements SendService {
    private final EptGoodsMapper goodsMapper;

    private final EptTemplateMapper templateMapper;

    private final IEptResolutionService resolutionService;

    private final IEptStationService stationService;

    private final IEptSendQueueService queueService;

    private final MqttService mqttService;

    private final RedisCache redisCache;

    /**
     * @param goods 商品信息
     * @param tag   价签信息
     * @param num   基站编号
     * @param img   传输图像
     */
    @Override
    public synchronized void sendTagImage(EptGoods goods, EptPriceTag tag, String num, String img) {
        if (/*true || */goods == null || tag == null) {
            return;
        }
        EptSendQueue queue = new EptSendQueue();
        // 队列ID
        long queueId = StrUtils.snowId();
        queue.setQueueId(queueId);
        // 任务ID
        queue.setPacketSn(StrUtils.shortId());
        // 签编码
        queue.setTagCode(tag.getTagCode());
        // 设置待更新
        queue.setStatus(QueueStatus.TODO.getValue());
        // 下发条码
        queue.setBarCode(goods.getBarCode());
        // 下发商品ID
        queue.setGoodsId(goods.getGoodsId());
        // 下发商品名称
        queue.setGoodsName(goods.getGoodsName());
        // 商品零售价
        queue.setRetailPrice(goods.getRetailPrice());
        // 下发的门店
        queue.setDeptId(goods.getDeptId());
        // 基站ID

        // 下发基站
        queue.setStationNum(num);
        // 下发尺寸
        queue.setTagResolution(tag.getTagResolution());
        if (!queueService.save(queue)) {
            log.error("价签刷新下发任务存储失败 {} : {}", tag.getTagCode(), goods.getGoodsName());
            return;
        }
        // 构建下发数据
        TagSend topic = new TagSend(tag.getTagCode());
        // 任务ID
        String key = String.valueOf(queueId);
        topic.setQueueId(key);
        // 标识
        topic.setPacketSn(queue.getPacketSn());
        // 基站编号
        topic.setStationNum(num);
        // 下发图片
        topic.setImageStr(img);
        //topic.setImageStr("http://192.168.0.166:9020/epts-api/profile/upload/tag/1620957525960474625_1.bmp#http://192.168.0.166:9020/epts-api/profile/upload/tag/1620957525960474625_2.bmp");
        // 发送标识
        topic.setStatus((byte) 0);
        log.info("主题：{}  内容:{}", topic.sendAddr(), JSON.toJSONString(topic));
        // 缓存下发的数据
        redisCache.setCacheObject(key, topic);

        if (!mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.NotWriteDefaultValue))) {
            log.error("价签刷新下发失败 {}", topic);
        }
        // 设置状态为更新中
        queueService.lambdaUpdate().set(EptSendQueue::getSendTime, LocalDateTime.now()).set(EptSendQueue::getStatus, QueueStatus.UPDATING.getValue()).eq(EptSendQueue::getQueueId, queueId).update();
    }

    /**
     * @param tagList 价签集合
     */
    @Override
    public Map<Long, String> stationsMap(List<EptPriceTag> tagList) {
        if (tagList == null || tagList.size() == 0) return new HashMap<>();
        List<Long> list = tagList.stream().map(EptPriceTag::getStationId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<EptStation> stations = stationService.lambdaQuery().select(EptStation::getStationId, EptStation::getStationNum).in(list.size() > 1, EptStation::getStationId, list).eq(list.size() == 1, EptStation::getStationId, list.get(0)).list();
        if (stations == null || stations.size() == 0) return new HashMap<>();
        return stations.stream().collect(Collectors.toMap(EptStation::getStationId, EptStation::getStationNum, (v1, v2) -> v1));
    }

    /**
     * @param tagList 价签集合
     */
    @Override
    public Map<Long, EptGoods> goodsMap(List<EptPriceTag> tagList) {
        if (tagList == null || tagList.size() == 0) return new HashMap<>();
        List<Long> list = tagList.stream().map(EptPriceTag::getGoodsId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<EptGoods> goods = goodsMapper.selectList(new LambdaQueryWrapper<EptGoods>().in(list.size() > 1, EptGoods::getGoodsId, list).eq(list.size() == 0, EptGoods::getGoodsId, list.get(0)));
        if (goods == null || goods.size() == 0) return new HashMap<>();
        return goods.stream().collect(Collectors.toMap(EptGoods::getGoodsId, t -> t, (v1, v2) -> v1));
    }

    /**
     * @param resolutionId 尺寸ID
     */
    @Override
    public int degree(Serializable resolutionId) {
        if (resolutionId != null) {
            EptResolution resolution = resolutionService.getById(resolutionId);
            return (resolution == null || resolution.getToRotate() == 0) ? 0 : ImageDrawUtils.IMAGE_DEGREE;
        }
        return 0;
    }

    /**
     * @param id    价签ID
     * @param image 渲染图片
     */
    @Override
    public String tagFile(Long id, BufferedImage image) {
        // 相对路径
        String relativePath = FileUtils.bufferImageToFile(VanvConfig.getTemplateTagPath(), id, "png", image, VanvConfig.getProfile());
        // 拼接前缀
        return VanvConfig.getHttpPreURL() + Constants.RESOURCE_PREFIX + relativePath;
    }

    /**
     * @param id     价签ID
     * @param image  拆分原图
     * @param color  颜色
     * @param degree 旋转角度
     */
    @Override
    public String tagBitFile(Long id, BufferedImage image, String color, int degree) {
        String pre = VanvConfig.getHttpPreURL() + Constants.RESOURCE_PREFIX;
        SnakeRGB.SnakeColor snakeColor = SnakeRGB.str2snakeColor(color);
        int type = snakeColor.ordinal();
        int[] target = new int[2];
        for (int i = 0; i < 2; i++) {
            target[i] = type * i + 1;
        }
        StringBuilder builder = new StringBuilder();
        BufferedImage[] images = SnakeRGB.extractPixels(image, target, degree);
        for (int i = 0; i < images.length; i++) {
            String str = FileUtils.bufferImageToFile(VanvConfig.getTemplateTagPath(), String.format("%s_%d", id, i + 1), ImageDrawUtils.IMAGE_FORMAT, images[i], VanvConfig.getProfile());
            builder.append(pre).append(str).append("#");
        }
        // 移除末尾的#号
        return builder.substring(0, builder.length() - 1);
    }

    /**
     * @param templateId 模板Id
     * @param jo         模板数据
     */
    @Override
    public void cacheTemplate(Long templateId, JSONObject jo) {
        // 存储到redis中
        String key = RedisKey.TEMPLATE_JSON + templateId;
        redisCache.setCacheObject(key, jo);
    }

    /**
     * @param templateId 模板ID
     */
    @Override
    public EptTemplateJson readCacheTemplate(Long templateId) {
        String key = RedisKey.TEMPLATE_JSON + templateId;
        JSONObject object = redisCache.getCacheObject(key);
        if (object == null) {
            String str = Optional.ofNullable(templateMapper.selectById(templateId)).map(EptTemplate::getTemplateData).orElse("{}");
            object = JSON.parseObject(str);
            if (object.isEmpty()) {
                throw new CustomException("not found template [" + templateId + "] data");
            }
            cacheTemplate(templateId, object);
        }
        return object.toJavaObject(EptTemplateJson.class);
    }
}