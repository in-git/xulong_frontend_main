package com.vanvov.modules.goods.goods.service;

import com.alibaba.fastjson2.JSONObject;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.modules.common.domain.SimilarResult;
import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.modules.goods.expand.domain.EptGoodsExpand;
import com.vanvov.modules.goods.goods.domain.EptGoods;
import com.vanvov.modules.goods.goods.vo.EptGoodsVo;
import com.vanvov.system.domain.SysUser;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.stream.Stream;

/**
 * @author vanv
 * @version 1.0
 * @description 商品业务层接口
 * @date 2022-12-23
 */
public interface IEptGoodsService extends ICommonService<EptGoods, EptGoodsVo> {
    /**
     * @param obj 商品本地信息
     */
    EptGoodsVo getGoods(EptGoods obj);

    /**
     * 批量改价
     *
     * @param sysUser 用户
     * @param bytes   表格数据
     */
    String priceUpdate(SysUser sysUser, byte[] bytes) throws IOException;

    /**
     * @param sysUser 用户
     * @param bytes   表格数据
     */
    String goodsUpdate(SysUser sysUser, byte[] bytes) throws IOException;

    /**
     * 扩展校验去重
     */
    List<EptGoodsExpand> mExpands(Stream<EptGoodsExpand> stream);

    /**
     * 批量操作商品
     *
     * @param deptId  门店ID
     * @param objects 商品
     */
    <T> T batchGoods(Long deptId, List<JSONObject> objects, BiFunction<List<Map<String, String>>, List<EptGoodsVo>, T> func);

    /**
     * saas批量新增
     *
     * @param list 商品数据
     */
    @Deprecated
    Map<String, Object> saasGoodsList(EptGoodsVo vo, List<EptGoodsVo> list);

    /**
     * saas批量改价
     *
     * @param list 商品数据
     */
    Map<String, Object> saasGoodsPriceList(EptGoodsVo vo, List<EptGoodsVo> list);

    /**
     * 商品共享属性切换
     *
     * @param id    商品ID
     * @param share 0:私有 1共享
     */
    int selectShare(Long[] id, String share);

    /**
     * 一键共享/取消共享
     */
    int ounTouchShare(LoginUser loginUser, String share);

    /**
     * 自动给商品匹配素材
     *
     * @param deptId 门店ID
     */
    List<SimilarResult<String>> similarResource(Long deptId);

    /**
     * 原始数据
     *
     * @param goodsId 商品ID
     */
    EptGoodsVo rawData(Long goodsId);

    /**
     * 记录变价数据
     *
     * @param username 用户名
     * @param nickName 昵称
     * @param platform 来源标识
     * @param rawList  原始数据
     */
    void recordData(String username, String nickName, String platform, EptGoodsVo... rawList);

    /**
     * 清空素材
     *
     * @param id 商品ID
     */
    int clearResource(Long... id);
}