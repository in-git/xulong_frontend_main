package com.vanvov.modules.v2.send;

import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.google.zxing.WriterException;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.file.ImageDrawUtils;
import com.vanvov.framework.config.ServerConfig;
import com.vanvov.framework.manager.AsyncManager;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.priceTag.bo.EptPriceTagEditBo;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.enums.QueueStatus;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.template.domain.EmbeddedRegion;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.modules.v2.goods.GoodsUtils;
import com.vanvov.modules.v2.mqtt.topic.BackstageTopic;
import com.vanvov.mqtt.client.MqttService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/12/2 10:57
 * @description:
 */
@Slf4j
@AllArgsConstructor
@Component
public class SendServiceImpl implements SendService {

    private final IEptTemplateService templateService;

    private final IEptPriceTagService eptPriceTagService;

    private final IEptGoodsService goodsService;

    private final IEptResolutionService resolutionService;

    private final IEptStationService stationService;

    private final IEptSendQueueService queueService;

    private final MqttService mqttService;

    private final ServerConfig config;

    private final GoodsUtils goodsUtils;

    @Override
    public String randQueueId() {
        return String.valueOf(IdUtil.getSnowflake(1, 1).nextId());
    }

    @Override
    public String tagCodeSub(String tagCode) {

        if (tagCode == null) return "";

        return (tagCode.length() > 10) ? tagCode.substring(tagCode.length() - 10) : tagCode;
    }

    @Override
    public int randSn() {
        return new Random().nextInt(2 * Short.MAX_VALUE);
    }

    @Override
    public int searchColor(String deviceColor) {
        int color;
        if ("黑白红".equals(deviceColor)) {
            color = ImageDrawUtils.PALETTE_BWR;
        } else {
            color = "黑白黄".equals(deviceColor) ? ImageDrawUtils.PALETTE_BWY : ImageDrawUtils.PALETTE_BW;
        }
        return color;
    }

    @Override
    public void tagUpdate(BufferedImage image, EptPriceTag t, EptResolution resolution, String ip, int color) throws IOException {
        if (image == null) {
            return;
        }
        if (t == null) {
            return;
        }
        if (ip == null) {
            return;
        }
        BufferedImage cache = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
        ImageDrawUtils.floydSteinberg(image, cache, color);

        t.setImgSrc(ip + ImageDrawUtils.imageToUrl(image));
        // 拆分图片
        if (resolution == null || resolution.getToRotate() == 0) {
            t.setTagPhoto(ImageDrawUtils.imageToUrl(cache, ImageDrawUtils.IMAGE_FORMAT, ip, 0, String.valueOf(t.getTagId())));
        } else {
            t.setTagPhoto(ImageDrawUtils.imageToUrl(cache, ImageDrawUtils.IMAGE_FORMAT, ip, ImageDrawUtils.IMAGE_DEGREE, String.valueOf(t.getTagId())));
        }
    }

    /**
     * @param data 模板数据
     */
    @Override
    public void templateBachUpdate(JSONObject data) {
        JSONObject stage = data.getJSONObject("stage");
        // 价签ID
        Long id = stage.getLong("id");
        if (id == null) {
            throw new CustomException("模板数据ID丢失");
        }
        // 图片
        String imgSrc = stage.getString("imgSrc");
        if (org.apache.commons.lang.StringUtils.isEmpty(imgSrc) && !imgSrc.startsWith("data:image")) {
            throw new CustomException("模板中的图片数据格式有误[非data:image开始]");
        }
        // 尺寸
        Long resolutionId = stage.getLong("templateResolution");
        if (resolutionId == null) {
            throw new CustomException("未指定模板尺寸");
        }
        // 存储模板数据
        EptTemplate template = templateService.getById(id);
        if (template == null) {
            throw new CustomException("未找到ID为[" + id + "]的模板");
        }
        // 价签名称
        String name = stage.getString("name");
        // 缩放比例
        String scale = stage.getString("scale");
        // 颜色
        String deviceColor = stage.getString("deviceColor");

        template.setTemplateData(data.toJSONString());
        template.setImgSrc(imgSrc);
        template.setTemplateName(name);
        template.setScale(scale);
        template.setTemplateColor(deviceColor);
        template.setTemplateResolution(resolutionId);
        // 生成静态模板图像
        BufferedImage tmp;
        try {
            tmp = ImageDrawUtils.json2image(data, false);
        } catch (NoSuchFieldException | IllegalAccessException | IOException | WriterException e) {
            throw new CustomException("静态模板绘制错误", e);
        }
        template.setPreview(ImgUtil.toBase64DataUri(tmp, ImageDrawUtils.IMAGE_FORMAT));

        if (!templateService.updateById(template)) {
            throw new CustomException("更新模板数据失败");
        }
        // 查询关联的价签
        QueryWrapper<EptPriceTag> wrapper = new QueryWrapper<>();
        wrapper.eq("template_id", template.getTemplateId());
        List<EptPriceTag> tags = eptPriceTagService.list(wrapper);
        if (tags == null || tags.isEmpty()) {
            // 返回消息
            return;
        }
        // 基站列表
        Map<Long, String> stations = stationService.list().stream().collect(Collectors.toMap(EptStation::getStationId, EptStation::getStationNum));
        //  过滤解绑的价签，根据价签查询到的商品ID
        List<Long> longs = tags.stream().filter(t -> stations.containsKey(t.getStationId())).map(EptPriceTag::getGoodsId).collect(Collectors.toList());
        // 查询商品
        List<EptGoods> goods = goodsService.listByIds(longs);
        if (goods == null || goods.isEmpty()) {
            return;
        }
        // 获取动态属性
        final List<EmbeddedRegion> templates = ImageDrawUtils.json2templates(data);

        String ip = config.getUrlInIP();
        // 使用异步下发,及时响应前端
        AsyncManager.me().execute(new TimerTask() {
            @Override
            public void run() {
                Map<Long, BufferedImage> map = new HashMap<>();

                try (ByteArrayOutputStream out = new ByteArrayOutputStream();) {
                    // 拷贝数据
                    ImageIO.write(tmp, "bmp", out);
                    // 填充商品数据
                    for (EptGoods good : goods) {

                        Map<String, Object> obj = goodsUtils.goodsInformation(good);

                        ByteArrayInputStream input = new ByteArrayInputStream(out.toByteArray());
                        BufferedImage buffer = ImageIO.read(input);

                        ImageDrawUtils.json2image(templates, obj, buffer);

                        map.put(good.getGoodsId(), buffer);

                        input.close();
                    }
                } catch (IOException | IllegalAccessException | WriterException | NoSuchFieldException e) {
                    throw new CustomException("动态模板绘制错误", e);
                }

                int color = searchColor(deviceColor);
                EptResolution resolution;
                // 匹配价签生成图片
                List<EptPriceTag> list = tags.stream().filter(t -> map.containsKey(t.getGoodsId())).collect(Collectors.toList());
                try {
                    for (EptPriceTag t : list) {
                        BufferedImage image = map.get(t.getGoodsId());
                        // 尺寸
                        resolution = resolutionService.getById(resolutionId);
                        tagUpdate(image, t, resolution, ip, color);
                    }
                } catch (IOException e) {
                    log.error("价签批量绘图错误[模板更新]", e);
                }
                // 更新价签
                if (!eptPriceTagService.updateBatchById(list)) {
                    return;
                }

                Map<Long, EptGoods> mGoods = goods.stream().collect(Collectors.toMap(EptGoods::getGoodsId, t -> t, (v1, v2) -> v1));
                // 转换队列
                List<BackstageTopic> topics = list.stream().map(t -> {

                    BackstageTopic topic = new BackstageTopic();
                    topic.setQueueId(randQueueId());
                    topic.setTagCode(tagCodeSub(t.getTagCode()));
                    topic.setPacketSn(randSn());
                    topic.setImageStr(t.getTagPhoto());

                    topic.setTagResolution(t.getTagResolution());
                    topic.setGoods(mGoods.get(t.getGoodsId()));

                    topic.setStationNum(stations.get(t.getStationId()));

                    return topic;
                }).collect(Collectors.toList());

                createQueue(topics);
            }
        });
    }

    @Override
    public void tagPriceUpdate(EptPriceTagEditBo ep) {
        // 查询价签
        EptPriceTag tag = eptPriceTagService.getById(ep.getTagId());
        if (tag == null) {
            throw new CustomException("没有对应的价签的价签数据");
        }
        // 获取模板
        EptTemplate template = templateService.getById(ep.getTemplateId());
        if (template == null) {
            throw new CustomException("请选择绑定的模板");
        }
        // 更新绑定模板
        tag.setTemplateId(template.getTemplateId());

        // 查询商品
        EptGoods goods = goodsService.getById(ep.getGoodsId());
        if (goods == null) {
            throw new CustomException("未查询到与价签[" + tag.getTagCode() + "]绑定的商品");
        }
        // 更新绑定商品
        tag.setGoodsId(goods.getGoodsId());

        // 查询基站
        EptStation station = stationService.getById(tag.getStationId());
        if (station == null) {
            throw new CustomException("价签未绑定基站");
        }

        String data = template.getTemplateData();
        if (data == null || !data.startsWith("{")) {
            throw new CustomException("模板数据不是有效的JSON格式");
        }
        JSONObject object = JSON.parseObject(data);

        try {
            BufferedImage image = ImageDrawUtils.json2image(object, false);

            Map<String, Object> obj = goodsUtils.goodsInformation(goods);
            // 绘制动态属性
            ImageDrawUtils.json2image(ImageDrawUtils.json2templates(object), obj, image);
            // 颜色
            int color = searchColor(tag.getTagColor());
            // 尺寸
            EptResolution resolution = resolutionService.getById(tag.getTagResolution());
            // 生成新的图片
            tagUpdate(image, tag, resolution, config.getUrlInIP(), color);

        } catch (NoSuchFieldException | IllegalAccessException | IOException | WriterException e) {
            throw new CustomException("模板渲染错误", e);
        }

        if (!eptPriceTagService.updateById(tag)) {
            throw new CustomException("价签[" + tag.getTagCode() + "]信息更新错误");
        }

        // 创建主题
        BackstageTopic topic = new BackstageTopic();
        topic.setQueueId(randQueueId());
        topic.setTagCode(tagCodeSub(tag.getTagCode()));
        topic.setPacketSn(randSn());
        topic.setImageStr(tag.getTagPhoto());

        topic.setTagResolution(tag.getTagResolution());
        topic.setGoods(goods);

        topic.setStationNum(station.getStationNum());
        // 组织消息
        createQueue(Collections.singletonList(topic));
    }

    @Override
    public void goodsUpdate(EptGoods goods) {
        if (goods == null) {
            log.warn("无效的商品信息 {}", (Object) null);
            return;
        }
        // 根据商品查找价签
        QueryWrapper<EptPriceTag> wrapper = new QueryWrapper<>();
        // 过滤未绑定模板的价签
        wrapper.eq("goods_id", goods.getGoodsId());
        List<EptPriceTag> tags = eptPriceTagService.list(wrapper);
        if (tags == null || tags.size() == 0) {
            log.warn("没有查询到与商品[" + goods.getGoodsName() + "]匹配的价签");
            return;
        }
        // 查询基站
        QueryWrapper<EptStation> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("station_id", tags.stream().map(EptPriceTag::getStationId).collect(Collectors.toList()));
        List<EptStation> stations = stationService.list(queryWrapper);
        if (stations == null || stations.isEmpty()) {
            log.warn("价签都没有绑定基站");
            return;
        }
        // 基站列表
        Map<Long, String> mStation = stations.stream().collect(Collectors.toMap(EptStation::getStationId, EptStation::getStationNum, (v1, v2) -> v1));
        // 查询模板
        QueryWrapper<EptTemplate> templateQueryWrapper = new QueryWrapper<>();
        templateQueryWrapper.in("template_id", tags.stream().map(EptPriceTag::getTemplateId).collect(Collectors.toList()));
        List<EptTemplate> templates = templateService.list(templateQueryWrapper);
        if (templates == null || templates.isEmpty()) {
            log.warn("价签都没有绑定模板");
            return;
        }

        Map<Long, EptTemplate> mTemplate = templates.stream().collect(Collectors.toMap(EptTemplate::getTemplateId, t -> t, (v1, v2) -> v1));

        String ip = config.getUrlInIP();
        // 商品信息
        Map<String, Object> obj = goodsUtils.goodsInformation(goods);
        // 异步渲染模板
        AsyncManager.me().execute(new TimerTask() {
            @Override
            public void run() {
                // 图片分层
                EptResolution resolution;
                try {
                    for (EptPriceTag tag : tags) {
                        // 尺寸
                        resolution = resolutionService.getById(tag.getTagResolution());

                        EptTemplate template = mTemplate.get(tag.getTemplateId());
                        if (template == null) continue;

                        String data = template.getTemplateData();

                        JSONObject json = JSONObject.parseObject(data);

                        BufferedImage image = ImageDrawUtils.json2image(json, false);
                        // 动态属性
                        List<EmbeddedRegion> templateList = ImageDrawUtils.json2templates(json);
                        // 颜色
                        int color = searchColor(tag.getTagColor());
                        ImageDrawUtils.json2image(templateList, obj, image);
                        tagUpdate(image, tag, resolution, ip, color);
                    }
                } catch (NoSuchFieldException | IllegalAccessException | IOException | WriterException e) {
                    log.error("价签批量绘图错误[商品更新]", e);
                }
                // 更新价签
                if (!eptPriceTagService.updateBatchById(tags)) {
                    log.error("模板信息更新错误");
                    return;
                }

                // 转换队列
                List<BackstageTopic> topics = tags.stream().map(t -> {

                    if (mTemplate.get(t.getTemplateId()) != null) {
                        BackstageTopic topic = new BackstageTopic();
                        topic.setQueueId(randQueueId());
                        topic.setTagCode(tagCodeSub(t.getTagCode()));
                        topic.setPacketSn(randSn());
                        topic.setImageStr(t.getTagPhoto());

                        topic.setTagResolution(t.getTagResolution());
                        topic.setGoods(goods);

                        topic.setStationNum(mStation.get(t.getStationId()));

                        return topic;
                    }
                    return null;
                }).filter(Objects::nonNull).collect(Collectors.toList());

                createQueue(topics);
            }
        });

    }


    @Override
    public void sendTopic(List<BackstageTopic> topics) {
        for (BackstageTopic topic : topics) {
            mqttService.send(topic.sendAddr(), JSON.toJSONString(topic));
            EptSendQueue queue = queueService.getById(topic.getQueueId());
            //已发送
            queue.setStatus(QueueStatus.SENDING.getVal());
            queue.setSendTime(new Date());
            queueService.updateById(queue);
        }
    }

    @Override
    public void createQueue(List<BackstageTopic> topics) {

        List<EptSendQueue> queues = topics.stream().map(t -> {
            EptGoods goods = t.getGoods();

            EptSendQueue queue = new EptSendQueue();
            queue.setQueueId(Long.valueOf(t.getQueueId()));
            queue.setTagCode(t.getTagCode());
            // 待更新
            queue.setStatus(QueueStatus.TODO.getVal());
            queue.setSendJson(JSON.toJSONString(t));
            queue.setBarCode(goods.getBarCode());
            queue.setGoodsId(goods.getGoodsId());
            queue.setGoodsName(goods.getGoodsName());
            queue.setStationNum(t.getStationNum());
            queue.setTagResolution(t.getTagResolution());
            queue.setPacketSn(t.getPacketSn());

            return queue;
        }).collect(Collectors.toList());

        if (!queueService.saveBatch(queues)) {
            throw new CustomException("任务队列添加失败");
        }

        sendTopic(topics);
    }
}
