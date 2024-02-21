package com.vanvov.modules.priceTag.service;

import com.alibaba.fastjson2.JSONObject;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.vo.EptPriceTagVo;
import com.vanvov.modules.resolution.domain.EptResolution;
import org.apache.commons.lang3.StringUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * @author vanv
 * @version 1.0
 * @description 价签业务层接口
 * @date 2022-12-25
 */
public interface IEptPriceTagService extends ICommonService<EptPriceTag, EptPriceTagVo> {
    /**
     * 计算剩余电量
     *
     * @param soc 电压/电量百分比
     * @param id  标签ID
     */
    default int computeSoc(Integer soc, Long id) {
        if (soc == null) return 0;
        int tSoc = soc > 2500 ? (int) ((soc - 2500) / (float) (3200 - 2500) * 100) : soc > 100 ? 100 : soc;
        return Math.min(tSoc, 100);
    }

    /**
     * 固件升级状态
     *
     * @param version 当前版本
     * @param target  升级版本
     */
    default boolean upgraded(String version, String target) {
        return StringUtils.isEmpty(target) || (target.equals(version));
    }

    /**
     * 预览
     *
     * @param jo 预览参数
     */
    String preview(JSONObject jo);

    /**
     * 批量板顶模版下载
     */
    void boundTemplate(HttpServletRequest request, HttpServletResponse resp);

    /**
     * 绑定与下发
     *
     * @param vo 操作的价签
     */
    void bound(EptPriceTagVo vo);

    /**
     * 解除绑定
     *
     * @param vo 价签
     */
    void unbound(EptPriceTagVo vo);

    /**
     * @param to           转入门店
     * @param serializable 转入标签
     */
    int refModify(Long to, Long[] serializable);

    /**
     * @param from 转出门店
     * @param to   转入门店
     */
    int refModify(Long from, Long to);

    /**
     * @param serializable 转入价签
     */
    int recover(Long[] serializable);

    /**
     * @param from 转出门店ID
     */
    int recover(Long from);

    /**
     * 尺寸列表
     */
    Map<String, EptResolution> mSizeList();

    /**
     * 批量绑定价签
     *
     * @param bytes 字节流
     */
    int multi(byte[] bytes, String file) throws IOException;

    /**
     * 入库
     *
     * @param bytes 字节流
     */
    Object warehouse(byte[] bytes, LoginUser user);

    /**
     * 转移
     *
     * @param bytes 字节流
     */
    Object shift(byte[] bytes, LoginUser user);

    /**
     * 电量提醒
     *
     * @param t 参数集
     */
    List<Map<String, Object>> powerState(EptPriceTag t);

    /**
     * 闪灯
     *
     * @param color 颜色
     * @param times 次数
     * @param tags  价签
     */
    int light(int color, int times, EptPriceTag[] tags);

    /**
     * @param id 商品ID
     */
    void permission(LoginUser loginUser, Long id);

    /**
     * 无权限操作列表
     */
    void permissions(LoginUser loginUser, Long[] id);

    /**
     * 多商品映射
     *
     * @param deptId 当前门店ID
     * @param list   当前价签列表
     * @param comma  显示逗号
     */
    List<EptPriceTagVo> refResultMap(Long deptId, List<EptPriceTagVo> list, boolean comma);

    /**
     * 多商品映射
     *
     * @param deptId 当前门店ID
     * @param list   当前价签列表
     */
    List<EptPriceTagVo> refResultMap(Long deptId, List<EptPriceTagVo> list);

    /**
     * @param id    价签编号
     * @param nLast 数据版本标识
     * @param data  数据
     */
    void lcdUpdate(String id, Integer nLast, JSONObject data, Consumer<Integer> func);
}