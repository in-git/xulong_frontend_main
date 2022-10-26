package com.vanvov.modules.sendqueue.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.constant.TopicConstants;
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
import com.vanvov.mqtt.client.MqttService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 下发队列Service业务层处理
 *
 * @author vanv
 * @date 2021-10-12
 */
@Service
public class EptSendQueueServiceImpl extends ServiceImpl<EptSendQueueMapper, EptSendQueue> implements IEptSendQueueService {

    @Autowired
    private IEptPriceTagService iEptPriceTagService;
    @Autowired
    private IEptGoodsService iEptGoodsService;
    @Autowired
    private IEptGoodsExpandService iEptGoodsExpandService;
    //@Autowired
    //private SendQueueTask task;
    @Autowired
    private MqttService mqttService;
    @Autowired
    private IEptSendQueueService iEptSendQueueService;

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
        info.setTagCode(tagCode);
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
        return JSONObject.toJSONString(info, SerializerFeature.WriteMapNullValue);
    }

    /**
     * @param tagId   价签Id
     * @param goodsId 商品Id
     * @remark （Oct 24，2022 Mon）例会中决定，改为立即下发，不作逻辑判断
     * Modified by zsj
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

        // 查询商品信息
        EptGoods eptGoods = iEptGoodsService.getById(goodsId);

        for (EptPriceTag priceTag : priceTags) {
            //Added by zsj On Oct 24，2022 Mon 15:18/53 beigin ...
            //【保存&下发】时，作废掉同一个价签（tagId）已在任何处理流程中的队列-全部置为“已过期”状态；【批量更新】时，作废掉同一个模板下所有价签（tagId）的已在任何处理流程中的队列-全部置为“已过期”状态
            if (ObjectUtil.isNotNull(tagId)) { //修改商品也会调用本方法（tagId传的是null）进行下发，on Oct 26, 2022 Wed 17:40
                wrapperPt = new LambdaQueryWrapper<>();
                wrapperPt.eq(EptPriceTag::getTemplateId, priceTag.getTemplateId());
                List<EptPriceTag> lstPriceTagByTplId = iEptPriceTagService.list(wrapperPt);

                for (EptPriceTag priceTagTemp : lstPriceTagByTplId) {

                    LambdaQueryWrapper<EptSendQueue> qryWrapperQueue = new LambdaQueryWrapper<>();

                    qryWrapperQueue.eq(EptSendQueue::getTagCode, priceTagTemp.getTagCode()); //tag_code在价签表是唯一的（tag_id与其一一对应）
                    qryWrapperQueue.in(EptSendQueue::getStatus, Arrays.asList(QueueStatus.TODO.getVal(), QueueStatus.UPDATING.getVal()));

                    List<EptSendQueue> preQueueByTagId = iEptSendQueueService.list(qryWrapperQueue);

                    for (EptSendQueue sendQueueTemp : preQueueByTagId) {
                        sendQueueTemp.setStatus(QueueStatus.OVERDUE.getVal());

                        iEptSendQueueService.updateById(sendQueueTemp);
                    }
                }
                //Added by zsj On Oct 24，2022 Mon 15:53/56 end.
            } else { //On Oct 26, 2022 Wed 17:40
                //Added by zsj On Oct 26, 2022 Wed 17:41 begin ...
                wrapperPt = new LambdaQueryWrapper<>();
                wrapperPt.eq(EptPriceTag::getGoodsId, priceTag.getGoodsId());
                List<EptPriceTag> lstPriceTagByGoodsId = iEptPriceTagService.list(wrapperPt);

                for (EptPriceTag priceTagTemp : lstPriceTagByGoodsId) {

                    LambdaQueryWrapper<EptSendQueue> qryWrapperQueue = new LambdaQueryWrapper<>();

                    qryWrapperQueue.eq(EptSendQueue::getTagCode, priceTagTemp.getTagCode()); //...
                    qryWrapperQueue.in(EptSendQueue::getStatus, Arrays.asList(QueueStatus.TODO.getVal(), QueueStatus.UPDATING.getVal()));

                    List<EptSendQueue> preQueueByTagId = iEptSendQueueService.list(qryWrapperQueue);

                    for (EptSendQueue sendQueueTemp : preQueueByTagId) {
                        sendQueueTemp.setStatus(QueueStatus.OVERDUE.getVal());

                        iEptSendQueueService.updateById(sendQueueTemp);
                    }
                }
                //Added by zsj On Oct 26, 2022 Wed 17:43 end
            }

            EptSendQueue eptSendQueue = new EptSendQueue();

            long queueId = IdUtil.getSnowflake(1, 1).nextId();

            //Oct 24，2022 Mon 14:00
            String sendJson = genSendJson(eptGoods, queueId, priceTag.getTagCode(), priceTag.getTagPhoto());

            eptSendQueue.setQueueId(queueId);
            eptSendQueue.setBarCode(eptGoods.getBarCode());
            eptSendQueue.setGoodsId(goodsId);
            eptSendQueue.setGoodsName(eptGoods.getGoodsName());
            eptSendQueue.setRetailPrice(eptGoods.getRetailPrice());
            eptSendQueue.setSendJson(sendJson);
            eptSendQueue.setStatus(QueueStatus.UPDATING.getVal()); //modified to "2"（原为："1"）on Oct 24，2022 Mon 14:00
            eptSendQueue.setTagCode(priceTag.getTagCode());
            eptSendQueue.setTagResolution(priceTag.getTagResolution());
            eptSendQueue.setSendTime(new Date()); //added on Oct 24，2022 Mon 14:00

            this.baseMapper.insert(eptSendQueue);

            mqttService.send(TopicConstants.PRICE_TAG_UPDATE, sendJson); //added on Oct 24，2022 Mon 14:00
        }

        //task.send(0, 1); //commented on Oct 24，2022 Mon
    }
}
