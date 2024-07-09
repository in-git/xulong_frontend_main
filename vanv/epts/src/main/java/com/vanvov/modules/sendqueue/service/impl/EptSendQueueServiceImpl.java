package com.vanvov.modules.sendqueue.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.enums.TriggerType;
import com.vanvov.common.utils.DateTimeUtils;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.config.properties.AliProperties;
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
import com.vanvov.modules.sendqueue.domain.EptSendQueueH;
import com.vanvov.modules.sendqueue.mapper.EptSendQueueHMapper;
import com.vanvov.modules.sendqueue.mapper.EptSendQueueMapper;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.sendqueue.vo.EptSendQueueVo;
import com.vanvov.modules.sendqueue.vo.SendQueueGroup;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.store.domain.EptStore;
import com.vanvov.modules.store.service.IEptStoreService;
import com.vanvov.mqtt.client.MqttService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.TimeUnit;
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

    private final VanvConfig config;

    private final AliProperties properties;

    private final EptSendQueueHMapper hMapper;

    private final RedisCacheService redisCacheService;

    private final MqttService mqttService;

    private final TokenService tokenService;

    private final IEptStationService iEptStationService;
    private volatile int date;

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

        IPage<EptSendQueueVo> iPage;
        if ((boolean) vo.getParams().get("history")) {
            iPage = hMapper.mListPage(page, vo);
        } else {
            iPage = baseMapper.mListPage(page, vo);
        }
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @GenParamValue
    @Override
    public List<EptSendQueueVo> mList(EptSendQueueVo vo) {
        if (vo == null) {
            vo = new EptSendQueueVo();
        }
        List<EptSendQueueVo> list;
        if ((boolean) vo.getParams().get("history")) {
            list = hMapper.mListPage(vo);
        } else {
            list = baseMapper.mListPage(vo);
        }

        return list == null ? new ArrayList<>() : list;
    }

    private int reissue(LambdaQueryWrapper<EptSendQueue> wrapper) {
        List<EptSendQueue> queues = list(wrapper);
        if (queues == null || queues.isEmpty()) return 0;
        boolean bmpSvr = config.isBmp() && config.isOss();
        // 云存储配置
        String bucket = properties.getBucket();
        // 存储节点
        String endpoint = properties.getOssEndpoint();
        // 前置URL
        final String httpPre = bmpSvr ? ("http://" + bucket + "." + endpoint) : VanvConfig.getHttpPre();
        // 相对路径
        final String relativePath = FileUtils.relativePath(VanvConfig.getTemplateTagPath(), VanvConfig.getProfile());

        final IEptPriceTagService priceTagService = SpringUtils.getBean(IEptPriceTagService.class);

        return (int) queues.stream().map(t -> {
            // 重发次数
            int retryTimes = t.getRetryTimes() == null ? 1 : (t.getRetryTimes() + 1);
            t.setErr(null);
            t.setSendTime(new Date());
            t.setStatus(QueueStatus.READY);
            t.setRetryTimes(retryTimes);
            if (updateById(t)) return t;
            return null;
        }).filter(Objects::nonNull).map(t -> {
            String tagCode = t.getTagCode();

            LambdaQueryWrapper<EptPriceTag> tWrapper = new LambdaQueryWrapper<>();
            tWrapper.eq(EptPriceTag::getTagCode, tagCode);

            if (priceTagService.count(tWrapper) > 0) {
                // 价签编号截取
                String rename = StrUtils.subAfterStr(tagCode, 10);

                StringBuilder builder = new StringBuilder();
                for (int i = 1; i <= 2; i++) {
                    builder.append(httpPre).append(relativePath).append("/").append(rename).append("_").append(i).append(".bmp").append(i < 2 ? "#" : "");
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

        String num = t.getStationNum();
        // 使用新协议基站
        if (iEptStationService.isNewProto(num)) {
            PriceTagPacket packet = new PriceTagPacket(t.getTagCode(), t.getPacketSn());
            packet.setQueueId("" + t.getQueueId());
            redisCacheService.publish(num, RedisKey.GROUP_SEND_QUEUE, packet);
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

        redisCacheService.setObjectCache(RedisKey.JSON_REF_PRICE_TAG_SEND_QUEUE + t.getQueueId(), topic, 1, TimeUnit.HOURS);
        if (mqttService.send(topic.sendAddr(), JSON.toJSONBytes(topic, JSONWriter.Feature.NotWriteDefaultValue))) {
            String sn = topic.getTagCode() + "_" + topic.getPacketSn();
            // 价签映射队列
            redisCacheService.setObjectCache(RedisKey.PRICE_TAG_CALL_QUEUE_ID + sn, topic.getQueueId(), 1, TimeUnit.HOURS);
            // 队列映射价签
            redisCacheService.setObjectCache(RedisKey.PRICE_TAG_REF_QUEUE_ID + topic.getQueueId(), t.getTagCode(), 1, TimeUnit.HOURS);
            // 设置状态为更新中
            lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.SENDING).set(EptSendQueue::getPacketSn, topic.getPacketSn()).eq(EptSendQueue::getQueueId, t.getQueueId()).update();
            logger.info("[REISSUE ID] 主题：{}  内容:{}", topic.sendAddr(), JSON.toJSONString(topic));
            return true;
        }
        return false;
    }

    @Override
    public boolean issued(PriceTagQueues queue) {
        // 延时1秒发布
        if (mqttService.sendEx("$delayed/1/" + queue.sendAddr(), JSON.toJSONBytes(queue, JSONWriter.Feature.NotWriteDefaultValue))) {
            //logger.info("[GROUP REISSUE ID] 主题：{}  内容:{}", queue.sendAddr(), JSON.toJSONString(queue));
            // 价签映射队列
            Map<String, String> object = new HashMap<>();

            for (PriceTagPacket topic : queue.getTags()) {
                // DISPLAY_BEGIN
                TagQueue _topic = new TagQueue(topic.getTagCode());
                // 任务ID
                _topic.setQueueId(String.valueOf(topic.getQueueId()));
                // 标识
                _topic.setPacketSn(topic.getPacketSn());
                // 基站编号
                _topic.setStationNum(queue.getStationNum());
                // 下发图片
                StringBuilder builder = new StringBuilder();
                for (int i = 1; i <= 2; i++) {
                    builder.append(queue.getImageStr()).append("/").append(_topic.getTagCode()).append("_").append(i).append(".bmp").append(i < 2 ? "#" : "");
                }
                _topic.setImageStr(builder.toString());
                // 发送标识
                _topic.setStatus(queue.getStatus());
                logger.info("[DISPLAY{} REISSUE ID] 主题：{}  内容:{}", (byte) 0 == _topic.getStatus() ? "" : " RE", _topic.sendAddr(), JSON.toJSONString(_topic));
                //DISPLAY_END

                String key = RedisKey.PRICE_TAG_CALL_QUEUE_ID + topic.getTagCode() + "_" + topic.getPacketSn();
                object.put(key, topic.getQueueId());
            }

            if (!object.isEmpty()) {
                // 价签映射队列
                redisCacheService.multiObjectCache(object, 1, TimeUnit.HOURS);

                List<Long> values = object.values().stream().map(Long::parseLong).collect(Collectors.toList());
                LambdaUpdateWrapper<EptSendQueue> wrapper = new LambdaUpdateWrapper<>();
                wrapper.set(EptSendQueue::getStatus, QueueStatus.SENDING).ne(EptSendQueue::getStatus, QueueStatus.UPDATING).eq(values.size() == 1, EptSendQueue::getQueueId, values.get(0)).in(values.size() > 1, EptSendQueue::getQueueId, values);
                // 设置状态为更新中
                baseMapper.update(wrapper);
            }
            return true;
        }
        logger.warn("[GROUP REISSUE ID] 主题：{}  内容:{}", queue.sendAddr(), JSON.toJSONString(queue));
        return false;
    }

    @GenParamValue
    @Override
    public IPage<SendQueueGroup> groupsList(EptSendQueueVo vo) {
        IPage<EptSendQueueVo> page = new Page<>();
        if (vo == null) {
            vo = new EptSendQueueVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());

        IPage<SendQueueGroup> iPage;
        if ((boolean) vo.getParams().get("history")) {
            iPage = hMapper.groupsList(page, vo);
        } else {
            iPage = baseMapper.groupsList(page, vo);
        }
        // 时区
        String timeZone = ServletUtils.getRequest().getHeader("Timezone");
        ZoneId zoneId = Optional.ofNullable(timeZone).filter(t -> ZoneId.getAvailableZoneIds().contains(t)).map(ZoneId::of).orElse(ZoneId.systemDefault());
        // 查询当前门店
        EptStore eptStore = SpringUtils.getBean(IEptStoreService.class).getById(vo.getDeptId());
        final String object = Optional.ofNullable(eptStore).map(EptStore::getStoreName).orElse("");

        List<SendQueueGroup> groups = iPage.getRecords().stream().peek(t -> {
            t.setStoreName(object);
            t.setTriggerDesc(TriggerType.findTrigger(t.getTriggerType()));
            if (t.getCreateTime() == null) return;
            LocalDateTime dateTime = DateTimeUtils.dateToDateTime(t.getCreateTime());
            LocalDateTime time = DateTimeUtils.browseTime(dateTime, zoneId);
            t.setCreateTime(DateTimeUtils.dateTimeToDate(time));
        }).collect(Collectors.toList());

        iPage.setRecords(groups);
        return iPage;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void moveToHistory(int num) {
        LocalDateTime time = LocalDateTime.now();

        if (time.getDayOfMonth() != date) {
            date = time.getDayOfMonth();
            // N天前
            time = time.minusDays(num <= 0 ? 7 : num);

            LambdaQueryWrapper<EptSendQueue> wrapper = new LambdaQueryWrapper<>();
            wrapper.le(EptSendQueue::getCreateTime, time);

            List<EptSendQueue> queues = baseMapper.selectList(wrapper);
            if (queues == null || queues.isEmpty()) return;

            for (EptSendQueue t : queues) {
                EptSendQueueH item = CglibBeanCopierUtils.copyProperties(t, EptSendQueueH.class);
                if (hMapper.insert(item) > 0) {
                    baseMapper.deleteById(item.getQueueId());
                } else {
                    System.out.println(item.getQueueId() + "INSERT ERROR!");
                }
            }
        }
    }
}