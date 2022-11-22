package com.vanvov.modules.sendqueue.service;

import com.vanvov.common.core.page.IServicePlus;
import com.vanvov.common.core.page.TableDataInfo;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.sendqueue.bo.EptSendQueueQueryBo;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.vo.EptSendQueueVo;
import com.vanvov.modules.template.vo.TagPhotoVo;

import java.util.List;

/**
 * 下发队列Service接口
 *
 * @author vanv
 * @date 2021-10-12
 */
public interface IEptSendQueueService extends IServicePlus<EptSendQueue> {

    /**
     * 查询列表
     */
    TableDataInfo<EptSendQueueVo> queryPageList(EptSendQueueQueryBo bo);
    /**
     * 查询列表
     */
    List<EptSendQueueVo> queryList(EptSendQueueQueryBo bo);

    /**
     * 生成价签刷新的下发数据
     * @param goods 商品信息 包含expend
     * @param queueId 下发队列的主键
     * @param tagCode 价签编号
     * @param imageStr 模板图base64
     * @return
     */
    String genSendJson(EptGoods goods, Long queueId, String tagCode, String imageStr);

    /**
     * 生成价签刷新的下发数据
     * @param goods 商品信息 包含expend
     * @param queueId 下发队列的主键
     * @param tagCode 价签编号
     * @param imageStr 模板图base64
     * @param packetSN 包流号
     * @return String 待发送的更新价签的数据（json格式）
     * @remark Added by zsj on Nov 11, 2022 Fri 13:44
     */
    String genSendJson(EptGoods goods, Long queueId, String tagCode, String imageStr, int packetSN);

    /**  
    * @author mds 
    * @DateTime 2021年10月14日 上午10:45:48 
    * @serverComment 
    *			保存价签下发队列
    * @param tagId 价签Id
    * @param goodsId 商品Id
    */
    void saveSendQueue(Long tagId, Long goodsId);

    /**
    * @author zsj
    * @DateTime 2022年11月07日 上午11:08
    * @serverComment
    *			保存价签下发队列
    * @param tagPhotoVos TagPhotoVo对象列表
    */
    void saveSendQueue(List<TagPhotoVo> tagPhotoVos);

    /**
    * @author zsj
    * @DateTime 2022年11月07日 上午11:09
    * @serverComment
    *			保存价签下发队列
    * @param eptPriceTag 单个价签（例如，【保存&下发】使用）
    */
    void saveSendQueue(EptPriceTag eptPriceTag);
}
