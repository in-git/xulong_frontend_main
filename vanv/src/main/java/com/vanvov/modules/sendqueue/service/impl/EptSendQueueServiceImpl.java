package com.vanvov.modules.sendqueue.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.core.page.TableDataInfo;
import com.vanvov.common.utils.PageUtils;
import com.vanvov.modules.goods.expand.service.IEptGoodsExpandService;
import com.vanvov.modules.goods.expand.vo.EptGoodsExpandVo;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.service.IEptGoodsService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.sendqueue.bo.EptSendQueueQueryBo;
import com.vanvov.modules.sendqueue.bo.PriceTagUpdate;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.enums.QueueStatus;
import com.vanvov.modules.sendqueue.mapper.EptSendQueueMapper;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.sendqueue.vo.EptSendQueueVo;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.template.vo.TagPhotoVo;
import com.vanvov.quartz.task.SendQueueTask;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 下发队列Service业务层处理
 *
 * @author vanv
 * @date 2021-10-12
 */

@Slf4j
@Service
public class EptSendQueueServiceImpl extends ServiceImpl<EptSendQueueMapper, EptSendQueue> implements IEptSendQueueService {

    @Autowired
    private IEptPriceTagService iEptPriceTagService;
    @Autowired
    private IEptGoodsService iEptGoodsService;
    @Autowired
    private IEptGoodsExpandService iEptGoodsExpandService;
    @Autowired
    private SendQueueTask task;
    @Autowired
    private IEptStationService iEptStationService;

    @Override
    public TableDataInfo<EptSendQueueVo> queryPageList(EptSendQueueQueryBo bo) {
        Page<EptSendQueueVo> result = this.baseMapper.listPage(PageUtils.buildPage(), bo);
        return PageUtils.buildDataInfo(result);
    }

    @Override
    public List<EptSendQueueVo> queryList(EptSendQueueQueryBo bo) {
        Page<EptSendQueueVo> result = this.baseMapper.listPage(PageUtils.buildExcelPage(), bo);
        return result.getRecords();
    }

    @Override
    public String genSendJson(EptGoods goods, Long queueId, String tagCode, String imageStr) {
        PriceTagUpdate info = new PriceTagUpdate();
        BeanUtil.copyProperties(goods, info, "updateTime");
        info.setGoodsId(goods.getGoodsId().toString());
        info.setQueueId(queueId.toString());
        info.setTagCode(CharSequenceUtil.subSufByLength(tagCode, 10)); //因业务需要，截取最长18位价签编码中的后面10位（Nov 09, 2022 Wed 17:01）
        info.setImageStr(imageStr);
        Date date = Optional.ofNullable(goods.getUpdateTime()).orElse(goods.getCreateTime());
        info.setUpdateTime(date.getTime() / 1000);
        //expend转换
        Map<String, Object> expand = new HashMap<>();
        List<EptGoodsExpandVo> expandVos = iEptGoodsExpandService.findExpandGoodsId(goods.getGoodsId(), false);
        for (EptGoodsExpandVo expandVo : expandVos) {
            expand.put(expandVo.getFieldCode(), expandVo.getValue());
        }
        info.setExpand(expand);

        //Begin on Nov 09, 2022 15:06 ...

        QueryWrapper<EptPriceTag> tagQueryWrapper = new QueryWrapper<>();
        tagQueryWrapper.eq("tag_code", tagCode);

        EptPriceTag priceTag = iEptPriceTagService.getOne(tagQueryWrapper);

        if (priceTag != null) {
            EptStation stationOfPriceTag = iEptStationService.getById(priceTag.getStationId());

            if (stationOfPriceTag != null) {
                info.setStationNum(stationOfPriceTag.getStationNum());
            }
        }

        //End on Nov 09, 2022 15:13

        return JSONObject.toJSONString(info, SerializerFeature.WriteMapNullValue);
    }

    /**
     * 生成价签刷新的下发数据
     *
     * @param goods    商品信息 包含expend
     * @param queueId  下发队列的主键
     * @param tagCode  价签编号
     * @param imageStr 模板图base64
     * @param packetSN 包流号
     * @return String 待发送的更新价签的数据（json格式）
     * @remark Added by zsj on Nov 11, 2022 Fri 13:50
     */
    @Override
    public String genSendJson(EptGoods goods, Long queueId, String tagCode, String imageStr, int packetSN) {
        String strWithoutPacketSN = this.genSendJson(goods, queueId, tagCode, imageStr);

        PriceTagUpdate priceTagUpdate = JSON.parseObject(strWithoutPacketSN, PriceTagUpdate.class);

        priceTagUpdate.setPacketSn(packetSN);

        return JSONObject.toJSONString(priceTagUpdate, SerializerFeature.WriteMapNullValue);
    }

    /**
     * @param tagId   价签Id
     * @param goodsId 商品Id
     * @remark （Oct 24，2022 Mon）例会中决定，改为立即下发，不作逻辑判断（详情参见方法体中注释）
     * 更新模板引起的【批量更新】最终调用本方法，或者【保存&下发】（单个价签更新）最终调用本方法，再或者修改商品也会调用本方法（tagId传的是null）进行下发
     * 改为由其他两个重载方法实现（+被调用）
     */
    @Override
    public void saveSendQueue(Long tagId, Long goodsId) {
        // TODO Auto-generated method stub
        if (Validator.isNull(goodsId)) {
            return;
        }

        // 查询商品是否有绑定价签
        LambdaQueryWrapper<EptPriceTag> wrapperPt = new LambdaQueryWrapper<>();
        wrapperPt.eq(Validator.isNotNull(tagId), EptPriceTag::getTagId, tagId);
        wrapperPt.eq(EptPriceTag::getGoodsId, goodsId);
        List<EptPriceTag> priceTags = iEptPriceTagService.list(wrapperPt);

        if (CollUtil.isEmpty(priceTags)) {
            return;
        }

        // （On Nov 01, 2022 Tue）调试发现，会报slow sql问题（通常显示sql执行5000ms+）；下发队列产生重复数据（含“已过期”状态的同样一批数据）
//        //Added by zsj on Oct 24，2022 Mon 15:18/53，Oct 27, 2022 Thu 8:42 begin ...
//
//        /**
//         * 1、绑定价签引起【保存&下发】时，作废掉同一个价签（tagId）已在任何处理流程中的队列-全部置为“已过期”状态
//         * 2、更新模板引起【批量更新】时，作废掉同一个模板下所有价签（tagId）的已在任何处理流程中的队列-全部置为“已过期”状态
//         */
//        if (ObjectUtil.isNotNull(tagId)) { //在priceTags中只可能有一个指定为tagId的价签
//            EptPriceTag priceTag = priceTags.get(0);
//
//            wrapperPt = new LambdaQueryWrapper<>();
//            wrapperPt.eq(EptPriceTag::getTemplateId, priceTag.getTemplateId());
//            List<EptPriceTag> lstPriceTagByTplId = iEptPriceTagService.list(wrapperPt);
//
//            LambdaQueryWrapper<EptSendQueue> qryWrapperQueue = new LambdaQueryWrapper<>();
//
//            for (EptPriceTag priceTagTemp : lstPriceTagByTplId) {
//                qryWrapperQueue.eq(EptSendQueue::getTagCode, priceTagTemp.getTagCode()); //tag_code在价签表是唯一的（tag_id与其一一对应）
//                qryWrapperQueue.in(EptSendQueue::getStatus, Arrays.asList(QueueStatus.TODO.getVal(), QueueStatus.UPDATING.getVal()));
//
//                List<EptSendQueue> preQueueByTplId = iEptSendQueueService.list(qryWrapperQueue);
//
//                for (EptSendQueue sendQueueTemp : preQueueByTplId) {
//                    sendQueueTemp.setStatus(QueueStatus.OVERDUE.getVal());
//                    //iEptSendQueueService.updateById(sendQueueTemp); //接口调用超时，数据库事务长时间无法自解锁
//                }
//
//                //iEptSendQueueService.updateBatchById(preQueueByTplId, 1);
//                iEptSendQueueService.updateBatchById(preQueueByTplId);
//
//                qryWrapperQueue.clear();
//            }
//        } else { //priceTags中可能包含有多个价签（商品信息更改时会调用本方法，且传tagId为null）
//        /**
//         * 3、更新商品引起【批量更新】时，作废掉同一个商品下所有价签（tagId）的已在任何处理流程中的队列-全部置为“已过期”状态[On Oct 26, 2022 Wed 17:40]
//         */
//            LambdaQueryWrapper<EptSendQueue> qryWrapperQueue = new LambdaQueryWrapper<>();
//
//            for (EptPriceTag priceTagLocal : priceTags) {
//                qryWrapperQueue.eq(EptSendQueue::getTagCode, priceTagLocal.getTagCode()); //...同前述...
//                qryWrapperQueue.in(EptSendQueue::getStatus, Arrays.asList(QueueStatus.TODO.getVal(), QueueStatus.UPDATING.getVal()));
//
//                List<EptSendQueue> preQueueByGoodsId = iEptSendQueueService.list(qryWrapperQueue);
//
//                for (EptSendQueue sendQueueTemp : preQueueByGoodsId) {
//                    sendQueueTemp.setStatus(QueueStatus.OVERDUE.getVal());
//                    //iEptSendQueueService.updateById(sendQueueTemp); //...同前述...
//                }
//
//                //iEptSendQueueService.updateBatchById(preQueueByGoodsId, 1);
//                iEptSendQueueService.updateBatchById(preQueueByGoodsId);
//
//                qryWrapperQueue.clear();
//            }
//        }
//        //Added by zsj on Oct 24，2022 Mon 15:53/56，Oct 27, 2022 Thu 12:23 end

//        // 查询商品信息
//        EptGoods eptGoods = iEptGoodsService.getById(goodsId);
//
//        for (EptPriceTag priceTag : priceTags) {
//
//            EptSendQueue eptSendQueue = new EptSendQueue();
//
//            long queueId = IdUtil.getSnowflake(1, 1).nextId();
//
//            //Oct 24，2022 Mon 14:00
//            String sendJson = genSendJson(eptGoods, queueId, priceTag.getTagCode(), priceTag.getTagPhoto());
//
//            eptSendQueue.setQueueId(queueId);
//            eptSendQueue.setBarCode(eptGoods.getBarCode());
//            eptSendQueue.setGoodsId(goodsId);
//            eptSendQueue.setGoodsName(eptGoods.getGoodsName());
//            eptSendQueue.setRetailPrice(eptGoods.getRetailPrice());
//            eptSendQueue.setSendJson(sendJson);
//            eptSendQueue.setStatus(QueueStatus.UPDATING.getVal()); //modified to "2"（原为："1"）on Oct 24，2022 Mon 14:00
//            eptSendQueue.setTagCode(priceTag.getTagCode());
//            eptSendQueue.setTagResolution(priceTag.getTagResolution());
//            eptSendQueue.setSendTime(new Date()); //added on Oct 24，2022 Mon 14:00
//
//            this.baseMapper.insert(eptSendQueue);
//
//            mqttService.send(TopicConstants.PRICE_TAG_UPDATE, sendJson); //added on Oct 24，2022 Mon 14:00
//        }
//
//        //task.send(0, 1); //commented on Oct 24，2022 Mon

        //上面成片屏蔽段恢复为如下...

        //查询商品信息
        EptGoods eptGoods = iEptGoodsService.getById(goodsId);
        for (EptPriceTag priceTag : priceTags) {
            EptSendQueue eptSendQueue = new EptSendQueue();
            long queueId = IdUtil.getSnowflake(1, 1).nextId();
            eptSendQueue.setQueueId(queueId);
            eptSendQueue.setBarCode(eptGoods.getBarCode());
            eptSendQueue.setGoodsId(goodsId);
            eptSendQueue.setGoodsName(eptGoods.getGoodsName());
            eptSendQueue.setRetailPrice(eptGoods.getRetailPrice());
            eptSendQueue.setSendJson(genSendJson(eptGoods, queueId, priceTag.getTagCode(), priceTag.getTagPhoto()));
            eptSendQueue.setStatus("1");
            eptSendQueue.setTagCode(priceTag.getTagCode());
            eptSendQueue.setTagResolution(priceTag.getTagResolution());

            this.baseMapper.insert(eptSendQueue);
        }

        task.send(0, 1);
    }

    /**
     * @param tagPhotoVos TagPhotoVo对象列表
     * @author zsj
     * @remark 批量传递TagPhotoVo，无须像前面saveSendQueue()再度查询
     */
    @Override
    public void saveSendQueue(List<TagPhotoVo> tagPhotoVos) {
        if (CollUtil.isEmpty(tagPhotoVos)) {
            return;
        }

        EptGoods eptGoods;
        long queueId;
        EptSendQueue eptSendQueue;

        Random random = new Random();
        int iBoundOfRandom = 2 * Short.MAX_VALUE;
        int iPacketSN; //包流号

        for (TagPhotoVo tagPhotoLocal : tagPhotoVos) {
            eptGoods = iEptGoodsService.getById(tagPhotoLocal.getGoodsId());

            if (eptGoods == null) {
                log.warn("编码为{}的价签所绑定的标识为{}的商品已不存在，请检查！", tagPhotoLocal.getTagCode(), tagPhotoLocal.getGoodsId());
                continue;
            }

            queueId = IdUtil.getSnowflake(1, 1).nextId();
            iPacketSN = random.nextInt(iBoundOfRandom); //价签设备端，采用尽可能小的空间（2个字节）存放包流号（正整数）[By zsj on Nov 11, 2022 Fri 11:56]

            eptSendQueue = new EptSendQueue();

            eptSendQueue.setQueueId(queueId);
            eptSendQueue.setBarCode(eptGoods.getBarCode());
            eptSendQueue.setGoodsId(tagPhotoLocal.getGoodsId());
            eptSendQueue.setGoodsName(eptGoods.getGoodsName());
            eptSendQueue.setRetailPrice(eptGoods.getRetailPrice());
            eptSendQueue.setSendJson(this.genSendJson(eptGoods, queueId, tagPhotoLocal.getTagCode(), tagPhotoLocal.getTagPhoto(), iPacketSN));
            eptSendQueue.setStatus(QueueStatus.TODO.getVal());
            eptSendQueue.setTagCode(tagPhotoLocal.getTagCode());
            eptSendQueue.setTagResolution(tagPhotoLocal.getTagResolution());
            eptSendQueue.setPacketSn(iPacketSN); //设置初始包流号

            this.baseMapper.insert(eptSendQueue);
        }

        task.send(0, 1);
    }

    /**
     * @param eptPriceTag 单个价签（例如，【保存&下发】使用）
     * @author zsj
     * @remark 单个传递EptPriceTag，无须像前面saveSendQueue()再度查询
     */
    @Override
    public void saveSendQueue(EptPriceTag eptPriceTag) {
        if (ObjectUtil.isNull(eptPriceTag)) {
            return;
        }

        EptGoods eptGoods = iEptGoodsService.getById(eptPriceTag.getGoodsId());

        if (eptGoods == null) {
            log.error("当前编码为{}的价签所绑定的标识为{}的商品已不存在，请检查并重新绑定！", eptPriceTag.getTagCode(), eptPriceTag.getGoodsId());
            return;
        }

        long queueId = IdUtil.getSnowflake(1, 1).nextId();
        int iPacketSN = new Random().nextInt(2 * Short.MAX_VALUE); //价签设备端，...

        EptSendQueue eptSendQueue = new EptSendQueue();

        eptSendQueue.setQueueId(queueId);
        eptSendQueue.setBarCode(eptGoods.getBarCode());
        eptSendQueue.setGoodsId(eptPriceTag.getGoodsId());
        eptSendQueue.setGoodsName(eptGoods.getGoodsName());
        eptSendQueue.setRetailPrice(eptGoods.getRetailPrice());

        eptSendQueue.setSendJson(this.genSendJson(eptGoods, queueId, eptPriceTag.getTagCode(), eptPriceTag.getTagPhoto(), iPacketSN));
        eptSendQueue.setStatus(QueueStatus.TODO.getVal());
        eptSendQueue.setTagCode(eptPriceTag.getTagCode());
        eptSendQueue.setTagResolution(eptPriceTag.getTagResolution());
        eptSendQueue.setPacketSn(iPacketSN); //...

        this.baseMapper.insert(eptSendQueue);

        task.send(0, 1);
    }
}
