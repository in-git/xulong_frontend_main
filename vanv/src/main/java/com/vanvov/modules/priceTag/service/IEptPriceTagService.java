package com.vanvov.modules.priceTag.service;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.vo.EptPriceTagVo;
import com.vanvov.modules.resolution.domain.EptResolution;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @author vanv
 * @version 1.0
 * @description 价签业务层接口
 * @date 2022-12-25
 */
public interface IEptPriceTagService extends ICommonService<EptPriceTag, EptPriceTagVo> {
    /**
     * @param key    索引值
     * @param target 价签
     * @param mMap   尺寸数据
     */
    EptPriceTag parseTagRule(String key, EptPriceTag target, Map<String, EptResolution> mMap);

    /**
     * 绑定与下发
     *
     * @param vo 操作的价签
     */
    void bind(EptPriceTagVo vo);

    /**
     * 批量导入
     *
     * @param bytes 字节
     */
    void bachWrite(byte[] bytes, Long deptId);

    /**
     * 批量绑定价签
     *
     * @param bytes 字节流
     */
    int bachBind(byte[] bytes, Long deptId, String originalFilename);

    /**
     * 电量提醒
     *
     * @param t 参数集
     */
    List<Map<String, Object>> powerState(EptPriceTag t);

    /**
     * 解绑
     *
     * @param column       模版或商品ID
     * @param serializable 关联的ID
     */
    void refObject(SFunction<EptPriceTag, ?> column, Serializable[] serializable);

    /**
     * 闪灯
     *
     * @param color   颜色
     * @param times   次数
     * @param tagCode 价签编号
     */
    void light(int color, int times, String[] tagCode);
}