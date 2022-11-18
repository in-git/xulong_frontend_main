package com.vanvov.modules.priceTag.service;

import com.google.zxing.WriterException;
import com.vanvov.common.core.page.IServicePlus;
import com.vanvov.common.core.page.TableDataInfo;
import com.vanvov.modules.priceTag.bo.EptPriceTagEditBo;
import com.vanvov.modules.priceTag.bo.EptPriceTagQueryBo;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.vo.EptPriceTagImportVo;
import com.vanvov.modules.priceTag.vo.EptPriceTagVo;
import com.vanvov.modules.template.vo.TagPhotoVo;

import java.io.IOException;
import java.util.List;

/**
 * 价签管理Service接口
 *
 * @author vanv
 * @date 2021-10-12
 */

public interface IEptPriceTagService extends IServicePlus<EptPriceTag> {

    /**
     * 查询列表
     */
    TableDataInfo<EptPriceTagVo> queryPageList(EptPriceTagQueryBo bo);

    /**
     * 查询列表
     */
    List<EptPriceTagVo> queryList(EptPriceTagQueryBo bo);

    /**
     * @param tagId
     * @param tagCode
     * @return
     * @author mds
     * @DateTime 2021年10月12日 下午3:22:48
     * @serverComment 验证商品条形码唯一
     */
    boolean verifyTagCode(Long tagId, String tagCode);

    /**
     * @param tagsList      价签数据列表
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName      操作用户
     * @return
     * @author mds
     * @DateTime 2021年10月13日 上午10:55:06
     * @serverComment
     */
    String importTags(List<EptPriceTagImportVo> tagsList, boolean updateSupport, String operName);

    /**
     * @param bo          价签编辑对象
     * @param toSendQueue 是否下发
     * @return
     * @author mds
     * @DateTime 2022年3月16日 上午10:22:08
     * @serverComment 更新价签令牌
     * @remark 添加参数toSendQueue（By zsj on Nov 14, 2022 Mon 18:03）
     */
    boolean updatePriceTag(EptPriceTagEditBo bo, boolean toSendQueue);

    /**
     * @param tagPhotos 价签图片对象TagPhotoVo的列表
     * @return
     * @author mds
     * @DateTime 2022年3月17日 下午4:51:31
     * @serverComment 更新价签图片
     */
    boolean updatePriceTagPhoto(List<TagPhotoVo> tagPhotos);

    /**
     * 价签模块-绑定模板和商品形成价签实例（紧接着下发到价签设备）
     *
     * @param tplId    模板标识
     * @param goodsId  商品标识
     * @param toRotate 价签图片是否需要旋转
     * @param degree   价签图片旋转的度数（单位：角度）
     * @return 图片的url和图片的Base64串表示（返给前端）
     * 0: 图片的url；1:图片的Base64串表示
     * @throws IOException
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws WriterException
     * @author zsj
     * @remark Oct 02, 2022 Sun 21:17
     */
    String[] bindTplAndGoods(Long tplId, Long goodsId, boolean toRotate, int degree) throws IOException, NoSuchFieldException, IllegalAccessException, WriterException;

    /**
     * 价签模块-绑定模板和商品形成价签实例（紧接着下发到价签设备）
     *
     * @param tplId   模板标识
     * @param goodsId 商品标识
     * @return 图片的url（返给前端）
     * @throws IOException
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     * @throws WriterException
     * @author zsj
     * @remark Oct 09, 2022 Sun 16:31
     */
    String clickTplPreviewWithGoods(Long tplId, Long goodsId) throws IOException, NoSuchFieldException, IllegalAccessException, WriterException;

    /**
     * 统计指定模板下绑定了多少个价签
     *
     * @param tplId 模板标识
     * @return 指定模板下绑定的价签的数量
     * @author zsj
     * @reamark Oct 03, 2022 Mon 16:24
     */
    Long countPriceTagByTplId(Long tplId);

    /**
     * 处理升级价签固件请求
     *
     * @param fwCode     升级到的版本号（例如，v2211170001）
     * @param tagCodes   待升级的价签的编码（数组）
     * @param upgradeAll 是否升级全部价签的固件（此时，前端可不提供tagCodes参数）
     * @return 操作结果（true：成功；false：失败）
     * @author zsj
     * @datetime Nov 17，2022 Thu 15:17
     */
    boolean priceTagUpgrade(String fwCode, String[] tagCodes, boolean upgradeAll);
}
