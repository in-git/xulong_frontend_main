package com.vanvov.modules.v2.common.mqtt.service;

import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.google.zxing.WriterException;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.utils.file.ImageDrawUtils;
import com.vanvov.framework.config.ServerConfig;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.resolution.domain.EptResolution;
import com.vanvov.modules.resolution.service.IEptResolutionService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.template.domain.EmbeddedRegion;
import com.vanvov.modules.template.domain.EptTemplate;
import com.vanvov.modules.template.service.IEptTemplateService;
import com.vanvov.modules.v2.common.mqtt.topic.TagSend;
import com.vanvov.modules.v2.common.service.ExcelCommonService;
import com.vanvov.modules.v2.common.utils.GoodsUtils;
import com.vanvov.modules.v2.excel.LambdaExecute;
import com.vanvov.modules.v2.excel.vo.EptPriceTagBindVo;
import com.vanvov.mqtt.client.MqttService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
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

    private final IEptTemplateService templateService;

    private final IEptPriceTagService eptPriceTagService;

    private final IEptGoodsService goodsService;

    private final IEptResolutionService resolutionService;

    private final IEptStationService stationService;

    private final IEptSendQueueService queueService;

    private final MqttService mqttService;

    private final ServerConfig config;

    private final GoodsUtils goodsUtils;

    private final ExcelCommonService excelCommonService;

    private final ScheduledExecutorService executorService;

    /**
     * @return 申城长ID
     */
    public synchronized static long snowId() {
        return IdUtil.getSnowflake(1, 1).nextId();
    }

    /**
     * @return 生成SN标识码
     */
    public synchronized static int shortId() {
        // 生成 1-32767*2 的值
        return (int) (Math.random() * Math.round(Short.MAX_VALUE * 2 - 1) + 1);
    }

    /**
     * @param tagCode 价签编码
     * @return 截取10位长度的价签编码
     */
    public static String subCodeStr(String tagCode) {
        if (tagCode == null) return "";
        return (tagCode.length() > 10) ? tagCode.substring(tagCode.length() - 10) : tagCode;
    }

    /**
     * @param color 颜色名
     * @return 颜色序号
     */
    public static int findColor(String color) {
        if ("黑白红".equals(color)) {
            return ImageDrawUtils.PALETTE_BWR;
        }
        return "黑白黄".equals(color) ? ImageDrawUtils.PALETTE_BWY : ImageDrawUtils.PALETTE_BW;
    }

    /**
     * 更新价签信息
     *
     * @param image      图片信息
     * @param t          价签信息
     * @param resolution 尺寸
     * @param ip         访问IP
     * @param color      颜色
     * @throws IOException IO
     */
    public void tagUpdate(BufferedImage image, EptPriceTag t, EptResolution resolution, String ip, int color) throws IOException {
        if (image == null) return;

        if (t == null) return;

        if (ip == null) return;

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
     * 加个锁排队下发
     *
     * @param topic 下发价签更新数据
     */
    @Override
    public synchronized void sendQueue(TagSend topic) {
        if (topic == null) return;
        // 设置队列ID
        long id = snowId();
        topic.setQueueId(String.valueOf(id));
        // 任务编码
        int sn = shortId();
        topic.setPacketSn(sn);
        // 截取价签编码
        topic.setTagCode(subCodeStr(topic.getTagCode()));
        // 下发数据
        String send = JSON.toJSONString(topic);

        //  商品数据
        EptGoods goods = topic.getGoods();

        EptSendQueue queue = new EptSendQueue();
        // 队列ID
        queue.setQueueId(id);
        // 任务ID
        queue.setPacketSn(sn);
        // 签编码
        queue.setTagCode(topic.getTagCode());
        // 设置待更新
        queue.setStatus(QueueStatus.TODO.getValue());
        // 存储主题内容
        queue.setSendJson(send);
        // 下发条码
        queue.setBarCode(goods.getBarCode());
        // 下发商品ID
        queue.setGoodsId(goods.getGoodsId());
        // 下发商品名称
        queue.setGoodsName(goods.getGoodsName());
        // 下发基站
        queue.setStationNum(topic.getStationNum());
        // 下发尺寸
        queue.setTagResolution(topic.getTagResolution());
        // 下发标识
        queue.setPacketSn(topic.getPacketSn());

        if (!queueService.save(queue)) {
            log.error("价签刷新下发任务存储失败 {}", topic);
            return;
        }
        log.info("主题：{}  内容:{}", topic.sendAddr(), JSON.toJSONString(topic));

        if (!mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, SerializerFeature.WriteMapNullValue))) {
            log.error("价签刷新下发失败 {}", topic);
        }
        // 设置已推送状态
        queue.setSendTime(new Date());
        queue.setStatus(QueueStatus.UPDATING.getValue());
        queueService.updateById(queue);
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
        Float scale = stage.getFloat("scale");
        // 颜色
        String deviceColor = stage.getString("deviceColor");

        template.setTemplateData(data.toJSONString());
        template.setTemplateName(name);
        template.setScale(scale);
        template.setTemplateColor(deviceColor);
        template.setTemplateResolution(resolutionId);

        // 生成模版预览图
        try {
            BufferedImage json2image = ImageDrawUtils.json2image(data, true);
            template.setPreview(ImgUtil.toBase64DataUri(json2image, ImageDrawUtils.IMAGE_FORMAT));
        } catch (NoSuchFieldException | IllegalAccessException | IOException | WriterException e) {
            throw new CustomException("模版绘制失败", e);
        }

        if (!templateService.updateById(template)) {
            throw new CustomException("更新模板数据失败");
        }
        // 查询与模板关联的价签
        List<EptPriceTag> tags = eptPriceTagService.list(new LambdaQueryWrapper<EptPriceTag>().eq(EptPriceTag::getTemplateId, template.getTemplateId()));
        if (tags == null || tags.isEmpty()) {
            return;
        }
        // 查询价签绑定的基站
        List<Long> stationIds = tags.stream().map(EptPriceTag::getStationId).distinct().collect(Collectors.toList());
        List<EptStation> stations = stationService.list(new LambdaQueryWrapper<EptStation>().in(EptStation::getStationId, stationIds));
        // 价签没有绑定基站
        if (stations == null || stations.isEmpty()) {
            return;
        }
        Map<Long, String> mStation = stations.stream().collect(Collectors.toMap(EptStation::getStationId, EptStation::getStationNum, (v1, v2) -> v1));
        // 查询价签绑定的商品
        List<Long> goodIds = tags.stream().map(EptPriceTag::getGoodsId).distinct().collect(Collectors.toList());
        List<EptGoods> goods = goodsService.list(new LambdaQueryWrapper<EptGoods>().in(EptGoods::getGoodsId, goodIds));
        // 模板绑定的价签都没有绑定商品
        if (goods == null || goods.isEmpty()) {
            return;
        }
        Map<Long, EptGoods> mGoods = goods.stream().collect(Collectors.toMap(EptGoods::getGoodsId, t -> t, (v1, v2) -> v1));
        // 获取动态属性
        final List<EmbeddedRegion> templates = ImageDrawUtils.json2templates(data);

        final String ip = config.getUrlInIP();
        // 模板统一颜色
        final int color = findColor(deviceColor);
        // 模板统一尺寸
        final EptResolution resolution = resolutionService.getById(resolutionId);

        // 静态模版
        BufferedImage tmp;
        try {
            tmp = ImageDrawUtils.json2image(data, false);
        } catch (NoSuchFieldException | IllegalAccessException | IOException | WriterException e) {
            throw new CustomException("生成模板公共部分错误", e);
        }
        // 启用线程绘制数据
        for (final EptPriceTag t : tags) {
            // 延迟10ms 发送
            executorService.schedule(() -> {

                EptGoods eptGoods = mGoods.get(t.getGoodsId());

                if (eptGoods == null) {
                    log.error("没有找到绑定的商品 {}", t);
                    return;
                }

                try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                    // 拷贝数据
                    ImageIO.write(tmp, "bmp", out);
                    //读取完整的商品数据
                    Map<String, Object> obj = goodsUtils.goodsExpands(eptGoods);

                    ByteArrayInputStream input = new ByteArrayInputStream(out.toByteArray());
                    BufferedImage buffer = ImageIO.read(input);
                    // 绘制图片
                    ImageDrawUtils.json2image(templates, obj, buffer);
                    // 关闭流
                    input.close();
                    // 尺寸
                    tagUpdate(buffer, t, resolution, ip, color);

                } catch (IOException | IllegalAccessException | WriterException | NoSuchFieldException e) {
                    throw new CustomException("模板修改:动态模板绘制错误", e);
                }
                // 更新价签
                if (!eptPriceTagService.updateById(t)) {
                    log.error("价签更新失败 {}", t);
                    return;
                }

                String num = mStation.get(t.getStationId());
                if (num == null || num.length() == 0) {
                    log.error("没有对应的基站编码 {}", t);
                    return;
                }
                TagSend topic = new TagSend();

                topic.setStationNum(num);

                topic.setTagCode(t.getTagCode());

                topic.setImageStr(t.getTagPhoto());

                topic.setTagResolution(t.getTagResolution());

                topic.setGoodId(t.getGoodsId());

                topic.setGoods(eptGoods);

                sendQueue(topic);

            }, 10, TimeUnit.MILLISECONDS);
        }
    }

    @Override
    public void tagPriceUpdate(EptPriceTag ep) {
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
        //获取到模版数据
        String data = template.getTemplateData();
        if (data == null || !data.startsWith("{")) {
            throw new CustomException("模板数据不是有效的JSON格式");
        }
        // 展示的内容
        //Map<String, Object> obj = goodsUtils.goodsExpands(goods);
        // 模版
        //EptTemplateJson object = JSON.parseObject(data, EptTemplateJson.class);

        JSONObject object = JSON.parseObject(data);

        try {
            BufferedImage image = ImageDrawUtils.json2image(object, false);

            Map<String, Object> obj = goodsUtils.goodsExpands(goods);
            // 绘制动态属性
            ImageDrawUtils.json2image(ImageDrawUtils.json2templates(object), obj, image);
            // 颜色
            int color = findColor(tag.getTagColor());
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
        TagSend topic = new TagSend();

        topic.setTagCode(tag.getTagCode());

        topic.setImageStr(tag.getTagPhoto());

        topic.setStationNum(station.getStationNum());

        topic.setTagResolution(tag.getTagResolution());

        topic.setGoodId(tag.getGoodsId());

        topic.setGoods(goods);

        sendQueue(topic);
    }

    @Override
    public void goodsUpdate(EptGoods goods) {
        if (goods == null) return;

        // 根据商品查找价签
        List<EptPriceTag> tags = eptPriceTagService.list(new LambdaQueryWrapper<EptPriceTag>().eq(EptPriceTag::getGoodsId, goods.getGoodsId()));
        if (tags == null || tags.size() == 0) {
            log.warn("没有查询到与商品[" + goods.getGoodsName() + "]匹配的价签");
            return;
        }
        // 查询基站
        List<Long> stationIds = tags.stream().map(EptPriceTag::getStationId).distinct().collect(Collectors.toList());
        List<EptStation> stations = stationService.list(new LambdaQueryWrapper<EptStation>().in(EptStation::getStationId, stationIds));
        if (stations == null || stations.isEmpty()) {
            log.warn("价签都没有绑定基站");
            return;
        }
        // 基站列表
        Map<Long, String> mStation = stations.stream().collect(Collectors.toMap(EptStation::getStationId, EptStation::getStationNum, (v1, v2) -> v1));
        // 查询模板
        List<Long> templateIds = tags.stream().map(EptPriceTag::getTemplateId).distinct().collect(Collectors.toList());
        List<EptTemplate> templates = templateService.list(new LambdaQueryWrapper<EptTemplate>().in(EptTemplate::getTemplateId, templateIds));
        if (templates == null || templates.isEmpty()) {
            log.warn("价签都没有绑定模板");
            return;
        }
        Map<Long, EptTemplate> mTemplate = templates.stream().collect(Collectors.toMap(EptTemplate::getTemplateId, t -> t, (v1, v2) -> v1));
        // 尺寸
        Map<Long, EptResolution> mResolution = resolutionService.list().stream().collect(Collectors.toMap(EptResolution::getResolutionId, t -> t, (v1, v2) -> v1));
        // 服务器前缀
        String ip = config.getUrlInIP();
        // 商品完整信息
        Map<String, Object> obj = goodsUtils.goodsExpands(goods);

        for (final EptPriceTag t : tags) {

            executorService.schedule(() -> {

                EptTemplate template = mTemplate.get(t.getTemplateId());
                // 没有绑定模板
                if (template == null) return;

                EptResolution resolution = mResolution.get(t.getTagResolution());

                String data = template.getTemplateData();

                JSONObject json = JSONObject.parseObject(data);

                try {
                    // 绘制静态模板
                    BufferedImage image = ImageDrawUtils.json2image(json, false);
                    // 动态属性
                    List<EmbeddedRegion> templateList = ImageDrawUtils.json2templates(json);
                    // 颜色
                    int color = findColor(t.getTagColor());
                    // 绘制动态属性
                    ImageDrawUtils.json2image(templateList, obj, image);
                    // 更新到价签
                    tagUpdate(image, t, resolution, ip, color);

                } catch (NoSuchFieldException | IllegalAccessException | IOException | WriterException e) {
                    throw new CustomException("商品修改:动态模板绘制错误", e);
                }
                // 更新价签
                if (!eptPriceTagService.updateById(t)) {
                    log.error("价签更新错误 {}", t);
                    return;
                }
                String num = mStation.get(t.getStationId());
                if (num == null || num.length() == 0) {
                    log.error("没有对应的基站编码 {}", t);
                    return;
                }
                TagSend topic = new TagSend();

                topic.setTagCode(t.getTagCode());

                topic.setImageStr(t.getTagPhoto());

                topic.setTagResolution(t.getTagResolution());

                topic.setGoodId(t.getGoodsId());

                topic.setGoods(goods);

                topic.setStationNum(num);

                sendQueue(topic);

            }, 10, TimeUnit.MILLISECONDS);

        }
    }

    @Override
    public void bachBindExcel(byte[] bytes) {
        LambdaExecute.parse(mBytes -> {
            List<EptPriceTagBindVo> list = excelCommonService.parseExcelData(mBytes, EptPriceTagBindVo.class, "价签批量绑定");
            // empty rows
            if (list.size() == 0) return true;

            // 查询商品
            List<String> goods = list.stream().map(EptPriceTagBindVo::getGoodLineCode).collect(Collectors.toList());
            // goods codes invalid
            if (goods.size() == 0) return true;

            LambdaQueryWrapper<EptGoods> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(EptGoods::getBarCode, goods);
            List<EptGoods> eptGoods = goodsService.list(wrapper);
            // goods not found
            if (eptGoods == null || eptGoods.size() == 0) return true;

            Map<String, EptGoods> mGoods = eptGoods.stream().collect(Collectors.toMap(EptGoods::getBarCode, t -> t, (v1, v2) -> v1));

            // 查询模板
            List<String> templates = list.stream().map(EptPriceTagBindVo::getTemplateName).collect(Collectors.toList());
            // templates invalid
            if (templates.size() == 0) return true;

            LambdaQueryWrapper<EptTemplate> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.in(EptTemplate::getTemplateName, templates);
            List<EptTemplate> eptTemplates = templateService.list(queryWrapper);
            // templates not found
            if (eptTemplates == null || eptTemplates.size() == 0) return true;

            Map<String, EptTemplate> mTemplate = eptTemplates.stream().collect(Collectors.toMap(EptTemplate::getTemplateName, t -> t, (v1, v2) -> v1));
            // 查询价签
            List<String> priceTags = list.stream().map(EptPriceTagBindVo::getTagCode).filter(org.apache.commons.lang.StringUtils::isNotEmpty).distinct().collect(Collectors.toList());
            // priceTag invalid
            if (priceTags.size() == 0) return true;

            List<EptPriceTag> eptPriceTags = eptPriceTagService.list(new LambdaQueryWrapper<EptPriceTag>().in(EptPriceTag::getTagCode, priceTags));
            // priceTag not found
            if (eptPriceTags == null || eptPriceTags.size() == 0) return true;

            Map<String, EptPriceTag> mPriceTag = eptPriceTags.stream().collect(Collectors.toMap(EptPriceTag::getTagCode, t -> t, (v1, v2) -> v1));
            // 尺寸
            Map<Long, EptResolution> mResolution = resolutionService.list().stream().collect(Collectors.toMap(EptResolution::getResolutionId, t -> t, (v1, v2) -> v1));
            // 服务器前缀
            String ip = config.getUrlInIP();
            // match
            list.stream().filter(t -> mGoods.containsKey(t.getGoodLineCode()) && mTemplate.containsKey(t.getTemplateName()) && mPriceTag.containsKey(t.getTagCode())).forEach(t -> {

                executorService.schedule(() -> {
                    // goods
                    EptGoods goodsObj = mGoods.get(t.getGoodLineCode());
                    // goods info
                    Map<String, Object> obj = goodsUtils.goodsExpands(goodsObj);
                    // priceTag
                    EptPriceTag tag = mPriceTag.get(t.getTagCode());
                    // template
                    EptTemplate template = mTemplate.get(t.getTemplateName());

                    tag.setGoodsId(goodsObj.getGoodsId());

                    tag.setTemplateId(template.getTemplateId());

                    EptResolution resolution = mResolution.get(template.getTemplateResolution());

                    String data = template.getTemplateData();

                    JSONObject json = JSONObject.parseObject(data);
                    try {
                        // 绘制静态模板
                        BufferedImage image = ImageDrawUtils.json2image(json, false);
                        // 动态属性
                        List<EmbeddedRegion> templateList = ImageDrawUtils.json2templates(json);
                        // 颜色
                        int color = findColor(tag.getTagColor());
                        // 绘制动态属性
                        ImageDrawUtils.json2image(templateList, obj, image);
                        // 更新到价签
                        tagUpdate(image, tag, resolution, ip, color);

                    } catch (NoSuchFieldException | IllegalAccessException | IOException | WriterException e) {
                        throw new CustomException("商品修改:动态模板绘制错误", e);
                    }
                    // 更新价签
                    if (!eptPriceTagService.updateById(tag)) {
                        log.error("价签更新错误 {}", t);
                        return;
                    }

                    EptStation station = stationService.getOne(new LambdaQueryWrapper<EptStation>().eq(EptStation::getStationId, tag.getStationId()));

                    if (station == null || station.getStationNum().length() == 0) {
                        log.error("没有对应的基站编码 {}", t);
                        return;
                    }

                    TagSend topic = new TagSend();

                    topic.setTagCode(t.getTagCode());

                    topic.setImageStr(tag.getTagPhoto());

                    topic.setTagResolution(tag.getTagResolution());

                    topic.setGoodId(tag.getGoodsId());

                    topic.setGoods(goodsObj);

                    topic.setStationNum(station.getStationNum());

                    sendQueue(topic);

                }, 10, TimeUnit.MILLISECONDS);

            });

            return true;
        }, bytes);
    }
}
