package com.vanvov.modules.jobs.service;

import com.vanvov.modules.common.service.ICommonService;
import com.vanvov.modules.jobs.domain.EptJobs;
import com.vanvov.modules.jobs.vo.EptJobsVo;

/**
 * @author vanv
 * @version 1.0
 * @description 计划任务业务层接口
 * @date 2023-05-23
 */
public interface IEptJobsService extends ICommonService<EptJobs, EptJobsVo> {
    /**
     * @param vo 参数
     */
    String flatFields(EptJobsVo vo);
}
