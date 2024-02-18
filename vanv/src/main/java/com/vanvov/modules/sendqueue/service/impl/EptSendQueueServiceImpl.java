package com.vanvov.modules.sendqueue.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.enums.TriggerType;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.mqtt.topic.hardware.PriceTagPacket;
import com.vanvov.modules.common.mqtt.topic.hardware.PriceTagQueues;
import com.vanvov.modules.common.mqtt.topic.hardware.TagQueue;
import com.vanvov.modules.common.service.RedisCacheService;
import com.vanvov.modules.common.utils.FileUtils;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.mapper.EptSendQueueMapper;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.sendqueue.vo.EptSendQueueVo;
import com.vanvov.modules.sendqueue.vo.SendQueueGroup;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.service.IEptStoreService;
import com.vanvov.mqtt.client.MqttService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 下发队列业务层处理
 * @date 2022-12-23
 */
@RequiredArgsConstructor
@Service
public class EptSendQueueServiceImpl extends ServiceImpl<EptSendQueueMapper, EptSendQueue> implements IEptSendQueueService {
    private final static Logger logger = LoggerFactory.getLogger("mqtt-logs");

    private final RedisCacheService redisCacheService;

    private final MqttService mqttService;

    private final TokenService tokenService;

    private final IEptStationService iEptStationService;

    /**
     * 下发队列 分页查询接口
     *
     * @param vo 查询条件
     */
    @GenParamValue
    @Override

    public IPage<EptSendQueueVo> mListPage(EptSendQueueVo vo) {
        IPage<EptSendQueueVo> page = new Page<>();
        if (vo == null) {
            vo = new EptSendQueueVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptSendQueueVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @GenParamValue
    @Override
    public List<EptSendQueueVo> mList(EptSendQueueVo vo) {
        if (vo == null) new EptSendQueueVo();
        List<EptSendQueueVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    private int reissue(LambdaQueryWrapper<EptSendQueue> wrapper) {
        List<EptSendQueue> queues = list(wrapper);
        if (queues == null || queues.isEmpty()) return 0;
        // 前置URL
        final String httpPre = VanvConfig.getHttpPre();
        final String basedir = VanvConfig.getTemplateTagPath();

        final IEptPriceTagService tagService = SpringUtils.getBean(IEptPriceTagService.class);

        return (int) queues.stream().map(t -> {
            // 重发次数
            int retryTimes = t.getRetryTimes() == null ? 1 : (t.getRetryTimes() + 1);
            t.setSendTime(new Date());
            t.setStatus(QueueStatus.READY);
            t.setRetryTimes(retryTimes);
            if (updateById(t)) return t;
            return null;
        }).filter(Objects::nonNull).map(t -> {
            EptPriceTag tag = tagService.lambdaQuery().eq(EptPriceTag::getTagCode, t.getTagCode()).one();
            if (tag != null) {
                StringBuilder builder = new StringBuilder();
                for (int i = 1; i <= 2; i++) {
                    String rename = StrUtils.subAfterStr(tag.getTagCode(), 10);
                    String path = String.format("%s/%s_%d.bmp", basedir, rename, i);
                    if (new File(path).exists()) {
                        String str = FileUtils.relativePath(path, VanvConfig.getProfile());
                        builder.append(httpPre).append(str).append(i < 2 ? "#" : "");
                    }
                }
                if (builder.length() == 0) return null;

                return issued(t, builder.toString(), "REISSUE ID") ? t : null;
            }
            return null;
        }).filter(Objects::nonNull).count();
    }

    @Override
    public int reissue(String batch) {
        LambdaQueryWrapper<EptSendQueue> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptSendQueue::getBatchName, batch).eq(EptSendQueue::getStatus, QueueStatus.TIMEOUT);
        return reissue(wrapper);
    }

    @Override
    public int reissue(Long... queueId) {
        if (queueId == null || queueId.length == 0) return 0;
        LambdaQueryWrapper<EptSendQueue> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(queueId.length == 1, EptSendQueue::getQueueId, queueId[0]).in(queueId.length > 1, EptSendQueue::getQueueId, Arrays.asList(queueId));
        return reissue(wrapper);
    }

    @Override
    public int reissue(Integer time) {
        LoginUser loginUser = tokenService.getLoginUser(ServletUtils.getRequest());

        LocalDateTime dateTime = LocalDateTime.now().minusMinutes(time);
        LambdaQueryWrapper<EptSendQueue> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptSendQueue::getDeptId, loginUser.getUser().getDeptId()).eq(EptSendQueue::getStatus, QueueStatus.TIMEOUT).ge(EptSendQueue::getSendTime, dateTime);
        return reissue(wrapper);
    }

    @Override
    public boolean issued(EptSendQueue t, String photo, String trigger) {
        if (t == null) return false;
        String stationNum = t.getStationNum();
        // 基站版本号
        String gw = iEptStationService.lambdaQuery().select(EptStation::getFwVersion).eq(EptStation::getStationNum, stationNum).oneOpt().map(t1 -> {
            Matcher matcher = Pattern.compile("(?<=Gw:)(\\d+[.]?)+").matcher(t1.getFwVersion());
            if (matcher.find()) {
                return matcher.group();
            }
            return "1.0.0";
        }).orElse("1.0.0");

        // 使用新协议基站
        if (StrUtils.version2integer(gw) >= StrUtils.version2integer("1.3.0")) {
            PriceTagPacket packet = new PriceTagPacket(t.getTagCode(), t.getPacketSn());
            packet.setQueueId("" + t.getQueueId());
            redisCacheService.publish(stationNum, Constants.STASH_QUEUE_NOTIFY, packet);
            return true;
        }
        // 构建下发数据
        TagQueue topic = new TagQueue(t.getTagCode());
        // 任务ID
        topic.setQueueId(String.valueOf(t.getQueueId()));
        // 标识
        topic.setPacketSn(t.getPacketSn());
        // 基站编号
        topic.setStationNum(t.getStationNum());
        // 下发图片
        topic.setImageStr(photo);
        // 发送标识
        topic.setStatus((byte) 0);

        redisCacheService.setExpireObjectCache(RedisKey.QUEUE_CACHE + t.getQueueId(), topic, 1, TimeUnit.HOURS);
        if (mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, JSONWriter.Feature.NotWriteDefaultValue))) {
            // 设置状态为更新中
            lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.SENDING).set(EptSendQueue::getPacketSn, topic.getPacketSn()).eq(EptSendQueue::getQueueId, t.getQueueId()).update();
            logger.info("[REISSUE ID] 主题：{}  内容:{}", topic.sendAddr(), JSON.toJSONString(topic));

            String sn = topic.getTagCode() + "_" + topic.getPacketSn();
            // 价签映射队列
            redisCacheService.setExpireObjectCache(RedisKey.TAG_QUEUE + sn, topic.getQueueId(), 1, TimeUnit.HOURS);
            // 队列映射价签
            redisCacheService.setExpireObjectCache(RedisKey.QUEUE_TAG + topic.getQueueId(), t.getTagCode(), 1, TimeUnit.HOURS);
            // 下发次数
            redisCacheService.increment(RedisKey.TAG_COUNT_SVR + topic.getTagCode(), 1, 1);
            return true;
        }
        return false;
    }

    @Override
    public boolean issued(PriceTagQueues queue) {
        redisCacheService.setExpireObjectCache(RedisKey.QUEUE_CACHE + queue.getQueueId(), queue, 1, TimeUnit.HOURS);
        if (mqttService.send(queue.sendAddr(), JSON.toJSONBytes(queue, JSONWriter.Feature.NotWriteDefaultValue))) {
            logger.info("[GROUP REISSUE ID] 主题：{}  内容:{}", queue.sendAddr(), JSON.toJSONString(queue));

            for (PriceTagPacket topic : queue.getTags()) {
                // 设置状态为更新中
                lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.SENDING).set(EptSendQueue::getPacketSn, topic.getPacketSn()).eq(EptSendQueue::getQueueId, topic.getQueueId()).update();

                String sn = topic.getTagCode() + "_" + topic.getPacketSn();
                // 价签映射队列
                redisCacheService.setExpireObjectCache(RedisKey.TAG_QUEUE + sn, topic.getQueueId(), 1, TimeUnit.HOURS);
                // 队列映射价签
                redisCacheService.setExpireObjectCache(RedisKey.QUEUE_TAG + topic.getQueueId(), topic.getTagCode(), 1, TimeUnit.HOURS);
                // 下发次数
                redisCacheService.increment(RedisKey.TAG_COUNT_SVR + topic.getTagCode(), 1, 1);
            }
            return true;
        }
        logger.info("[GROUP REISSUE ID] 主题：{}  内容:{}", queue.sendAddr(), JSON.toJSONString(queue));
        return false;
    }

    @GenParamValue
    @Override
    public Map<String, Object> groupsList(EptSendQueueVo vo) {
        IPage<EptSendQueueVo> page = new Page<>();
        if (vo == null) {
            vo = new EptSendQueueVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());

        IPage<SendQueueGroup> iPage = baseMapper.groupsList(page, vo);

        // 查询当前门店
        EptStore eptStore = SpringUtils.getBean(IEptStoreService.class).getById(vo.getDeptId());
        final String object = Optional.ofNullable(eptStore).map(EptStore::getStoreName).orElse("");

        List<SendQueueGroup> groups = iPage.getRecords().stream().peek(t -> {
            t.setStoreName(object);
            t.setTriggerDesc(TriggerType.findTrigger(t.getTriggerType()));
        }).collect(Collectors.toList());

        Map<String, Object> map = new HashMap<>();
        map.put("code", HttpStatus.OK.value());
        map.put("msg", "SUCCESS");
        map.put("total", (int) iPage.getTotal());
        map.put("rows", groups);

        return map;
    }
}