package com.vanvov.mqtt.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.vanvov.modules.goods.goods.mapper.EptGoodsMapper;
import com.vanvov.modules.priceTag.bo.PriceTag;
import com.vanvov.modules.priceTag.bo.PriceTagInfo;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.enums.UpgradeResult;
import com.vanvov.modules.priceTag.mapper.EptPriceTagMapper;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.sendqueue.bo.PriceTagUpdate;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.enums.QueueStatus;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.quartz.task.SendQueueTask;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 处理上报的价签信息
 * @author: Mao
 * @create: 2021-10-11 13:47
 */
@Service("priceTagInfo")
public class PriceTagInfoHandler implements MqttMessageHandler {

    @Autowired
    private IEptStationService stationService;

    @Autowired
    private EptPriceTagMapper priceTagMapper;

    @Autowired
    private IEptSendQueueService iEptSendQueueService;

    @Autowired
    private SendQueueTask task;

    @Autowired
    private EptGoodsMapper goodsMapper;

    @Autowired
    private IEptPriceTagService iEptPriceTagService;

    @Override
    public void process(JSONObject jo) {
        PriceTagInfo info = JSONUtil.toBean(jo, PriceTagInfo.class);

        String strStationNum = info.getStationNum(); //反馈的基站编号（By zsj On Nov 16，2022 Wed 11:35）

        // 更新上报的每个价签对应的下发队列的状态，及其自身的在线状态（By zsj on Nov 11/15, 2022 Fri/Tue 9:49/14:56）......

        List<PriceTag> tags = info.getTags();

        if (CollUtil.isNotEmpty(tags)) {
            String strTagCode; //后端收到的价签上报信息中的价签编码

            for (PriceTag tagLocal : tags) { //现在设备端（基站+价签）提供了包流号Field，故无须判断tagLocal.getPacketSn()是否为空
                /**
                 * 逻辑一：更新下发队列每条下发任务（注意，tagCode须作截断匹配处理）的...
                 * 1、修改更新状态
                 * 2、修改完成时间
                 */

                //下面屏蔽的实现方式运行报错：**.BuilderException: Error evaluating expression 'ew.sqlSegment != null and ew.sqlSegment != '' and ew.nonEmptyOfWhere' ... Didn't start with 'is', 'get' or 'set'.
                //SFunction<EptSendQueue, String> sFunction = new SFunction<EptSendQueue, String>() {
                //    private static final long serialVersionUID = -7239843351974194033L;

                //    @Override
                //    public String apply(EptSendQueue queue) {
                //        return CharSequenceUtil.subSufByLength(queue.getTagCode(), Math.min(queue.getTagCode().length(), 10));
                //    }
                //};
                //抑或，简化为Lambda表达式方式：
                //SFunction<EptSendQueue, String> sFunction = (SFunction<EptSendQueue, String>) queue -> CharSequenceUtil.subSufByLength(queue.getTagCode(), Math.min(queue.getTagCode().length(), 10));

                //EptSendQueue oneSendQueue = iEptSendQueueService.lambdaQuery()
                //        .eq(sFunction, tagLocal.getTagCode())
                //        .eq(EptSendQueue::getStatus, QueueStatus.UPDATING.getVal())
                //        .eq(EptSendQueue::getPacketSn, tagLocal.getPacketSn() - 1)
                //        .one();
                strTagCode = tagLocal.getTagCode();
                QueryWrapper<EptSendQueue> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("status", QueueStatus.UPDATING.getVal())
                        .eq("packet_sn", tagLocal.getPacketSn() - 1)
                        .apply("substring(tag_code, GREATEST(-1 * char_length(tag_code), -1 * {0})) = {1}", strTagCode.length(), strTagCode); //下发给价签的更新数据中，价签编码长度已截取为10位（设备端回馈信息也是10位-即，{0}处可写作10）
                EptSendQueue oneSendQueue = iEptSendQueueService.getOne(queryWrapper);

                if (oneSendQueue != null) {
                    oneSendQueue.setStatus(QueueStatus.UPDATED.getVal());
                    oneSendQueue.setDoneTime(new Date());
                    iEptSendQueueService.updateById(oneSendQueue);

                    // 更新价签最近更新时间
                    //priceTagMapper.updateTimesAdd(oneSendQueue.getTagCode());
                    // 更新价签刷新的总次数
                    //priceTagMapper.refreshTimesAdd(oneSendQueue.getTagCode());
                    //合2为1：
                    priceTagMapper.refreshTimeAndTimes(oneSendQueue.getTagCode());

                    // 更新商品刷新次数
                    goodsMapper.updateTimesAdd(oneSendQueue.getGoodsId());
                }

                /**
                 * 逻辑二：根据（基站连接此价签的）信号强度刷新其关联的基站（on Nov 16，2022 Wed AM）......
                 * 1、按照反馈的基站连接价签的信号强度更新价签（表）的所属基站（为后续下发作准备）及其信号强度
                 * 2、同时更新每个“待更新”状态的下发队列（表）的目标基站编号为最强信号的基站（为马上下发作准备）
                 */

                EptStation stationOne = stationService.getOne(new QueryWrapper<EptStation>().eq("station_num", strStationNum));

                // 有可能多于一个（因为有可能前端操作删除了价签而实际仍有价签上报心跳数据，此时可能匹配到多个这种“意外”的数据，此时对于系统库中这种没有的价签不应处理）
                List<EptPriceTag> lstMatchedEPT = iEptPriceTagService.lambdaQuery()
                        .apply("substring(tag_code, GREATEST(-1 * char_length(tag_code), -1 * {0})) = {1}", strTagCode.length(), strTagCode)
                        .lt(EptPriceTag::getRssi, tagLocal.getRssi()).list();

                if ((lstMatchedEPT != null) && (lstMatchedEPT.size() == 1)) {
                    EptPriceTag priceTag = lstMatchedEPT.get(0);

                    // 1、及时更新价签表中此价签的隶属基站为（当前）更强信号的基站（为该价签的稳定下发作准备），除此之外，
                    priceTag.setStationId(stationOne.getStationId());
                    priceTag.setRssi(Byte.parseByte(tagLocal.getRssi()));
                    iEptPriceTagService.updateById(priceTag);

                    // 2、还要更新关联此价签的、状态为“待更新”的所有（即将）下发队列的send_json字段中的station_num信息

                    queryWrapper.clear();
                    queryWrapper.apply("substring(tag_code, GREATEST(-1 * char_length(tag_code), -1 * {0})) = {1}", strTagCode.length(), strTagCode)
                            .eq("status", QueueStatus.TODO.getVal())
                            .select("send_json");
                    List<EptSendQueue> todoQueues = iEptSendQueueService.getBaseMapper().selectList(queryWrapper);

                    if (CollUtil.isNotEmpty(todoQueues)) {
                        for (EptSendQueue queueLocal : todoQueues) {
                            PriceTagUpdate tagUpdate = JSON.parseObject(queueLocal.getSendJson(), PriceTagUpdate.class);
                            tagUpdate.setStationNum(strStationNum);

                            queueLocal.setSendJson(JSON.toJSONString(tagUpdate));
                        }

                        iEptSendQueueService.updateBatchById(todoQueues);
                    }
                }

                /**
                 * 逻辑三：处理价签固件升级的反馈信息（Nov 18，2022 Fri 9:34）...
                 * 1、更改价签的当前固件版本号为反馈的版本号
                 * 2、写入请求刷新的固件版本号
                 * 3、更新固件升级结果
                 */

                if (tagLocal.getFlag() != null) { //当硬件侧提供此信息后，可免去判断
                    EptPriceTag eptUpgrade = iEptPriceTagService.lambdaQuery()
                            .apply("substring(tag_code, GREATEST(-1 * char_length(tag_code), -1 * {0})) = {1}", strTagCode.length(), strTagCode)
                            .one();

                    switch (tagLocal.getFlag()) {
                        case 1: //信息类型：电量+温度+功率+速率
                            //...
                            break;
                        case 2: //信息类型：固件版本
                            String strCurrentFwcode = eptUpgrade.getCurrentFwcode();
                            String strRequestedFwcode = eptUpgrade.getRequestedFwcode();
                            String feedbackFwCode = tagLocal.getFwCode();

                            if (strCurrentFwcode == null || !strCurrentFwcode.equalsIgnoreCase(feedbackFwCode)) {
                                eptUpgrade.setCurrentFwcode(feedbackFwCode);
                            }

                            if (strRequestedFwcode == null) {
                                eptUpgrade.setRequestedFwcode(feedbackFwCode);
                            } else if (strRequestedFwcode.equalsIgnoreCase(feedbackFwCode)) {
                                eptUpgrade.setUpgradeResult(UpgradeResult.SUCCEED.getVal());
                            } else {
                                eptUpgrade.setUpgradeResult(UpgradeResult.FAILED.getVal());
                            }

                            iEptPriceTagService.updateById(eptUpgrade);

                            break;
                        case 3: //信息类型：屏参数（尺寸+IC+颜色+温度）
                            //...
                            break;
                        case 4: //信息类型：硬件参数（IC+NFC+灯颜色）
                            //...
                            break;
                        default:
                    }
                }

                // 更新价签在线（与否的）状态
                List<PriceTag> collect = tags.stream().filter(x -> !"0".equals(x.getRssi())).collect(Collectors.toList());
                priceTagMapper.updateTagStatus(collect);
            }
        }

        // 更新基站价签数量
        stationService.lambdaUpdate().set(EptStation::getRangeTag, info.getRangeTag())
                .eq(EptStation::getStationNum, strStationNum).update();

        task.send(0, 1);
    }
}
