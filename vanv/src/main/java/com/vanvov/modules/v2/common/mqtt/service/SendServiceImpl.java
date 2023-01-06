package com.vanvov.modules.v2.common.mqtt.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.config.VanvServerConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.file.ImageDrawUtils;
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

    private final VanvServerConfig config;


    /**
     * @param goods 商品信息
     * @param tag   价签信息
     * @param num   基站编号
     * @param img   传输图像
     */
    @Override
    public synchronized void sendTagImage(EptGoods goods, EptPriceTag tag, String num, String img) {
        if (goods == null || tag == null) {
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
        // 下发的门店
        queue.setDeptId(goods.getDeptId());
        // 下发基站
        queue.setStationNum(num);
        // 下发尺寸
        queue.setTagResolution(tag.getTagResolution());

        if (!queueService.save(queue)) {
            log.error("价签刷新下发任务存储失败 {} : {}", tag.getTagCode(), goods.getGoodsName());
            return;
        }
        // 构建下发数据
        TagSend topic = new TagSend();
        // 任务ID
        String key = String.valueOf(queueId);
        topic.setQueueId(key);
        // 标识
        topic.setPacketSn(queue.getPacketSn());
        // 基站编号
        topic.setStationNum(num);
        // 截取断价签编码
        topic.setTagCode(StrUtils.subAfterStr(tag.getTagCode(), 10));
        // 下发图片
        topic.setImageStr(img);

        log.info("主题：{}  内容:{}", topic.sendAddr(), JSON.toJSONString(topic));
        if (!mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.WriteMapNullValue))) {
            log.error("价签刷新下发失败 {}", topic);
            // 存储下发失败的数据
            redisCache.setCacheObject(key, topic);
        }
        // 设置已推送状态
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
        String relativePath = FileUtils.createImage(VanvConfig.getTemplateTagPath(), id, ImageDrawUtils.IMAGE_FORMAT, image, VanvConfig.getProfile());
        // 拼接前缀
        return config.getHttpPreURL() + Constants.RESOURCE_PREFIX + relativePath;
    }

    /**
     * @param id     价签ID
     * @param image  图片
     * @param degree 旋转角度
     * @param color  目标设备颜色
     */
    @Override
    public String tagBitFile(Long id, BufferedImage image, int degree, String color) {
        String pre = config.getHttpPreURL() + Constants.RESOURCE_PREFIX;
        String[] strings = ImageDrawUtils.extractImage2bit(image, color, degree, id, VanvConfig.getTemplateTagPath(), VanvConfig.getProfile());
        StringBuilder builder = new StringBuilder();
        for (String str : strings) {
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