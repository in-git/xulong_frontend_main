package com.vanvov.modules.publicize.service;

import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.modules.publicize.domain.EptPublicize;
import com.vanvov.modules.publicize.vo.EptPublicizeVo;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 广告投放业务层接口
 * @date 2024-05-17
 */
public interface IEptPublicizeService extends ICommonService<EptPublicize, EptPublicizeVo> {
    /**
     * 清除广告
     *
     * @param list 广告ID
     */
    void dropPublicize(HttpServletRequest request, List<Long> list);
}