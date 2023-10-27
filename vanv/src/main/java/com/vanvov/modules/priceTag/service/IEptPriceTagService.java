package com.vanvov.modules.priceTag.service;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.priceTag.vo.EptPriceTagVo;
import com.vanvov.modules.resolution.domain.EptResolution;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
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
        return StringUtils.isBlank(target) || (target.equals(version));
    }

    /**
     * 绑定与下发
     *
     * @param vo 操作的价签
     */
    void bind(EptPriceTagVo vo);

    /**
     * @param to           目标
     * @param serializable 数据
     */
    int refModify(Long to, Long[] serializable);

    /**
     * @param from 数据来源
     * @param to   目标
     */
    int refModify(Long from, Long to);

    /**
     * 模版表头
     */
    <T, R> R excelTitle(Class<T> tClass, SFunction<Map<String, String>, R> func);

    /**
     * 尺寸列表
     */
    Map<String, EptResolution> mSizeList();

    /**
     * 批量导入
     *
     * @param bytes 字节
     */
    int bachWrite(byte[] bytes, Long deptId) throws IOException;

    /**
     * 批量绑定价签
     *
     * @param bytes 字节流
     */
    int bachBind(byte[] bytes, Long deptId, String originalFilename) throws IOException;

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
}