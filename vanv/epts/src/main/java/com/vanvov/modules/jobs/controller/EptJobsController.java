package com.vanvov.modules.jobs.controller;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.jobs.domain.EptJobs;
import com.vanvov.modules.jobs.service.IEptJobsService;
import com.vanvov.modules.jobs.vo.EptJobsVo;
import com.vanvov.quartz.task.QuartzJobs;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * @author vanv
 * @version 1.0
 * @description 计划任务控制器
 * @date 2023-05-23
 */

@Api(value = "计划任务控制器", tags = {"计划任务管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/jobs/jobs")
public class EptJobsController {
    private final IEptJobsService iEptJobsService;
    private final QuartzJobs quartzJobs;

    /**
     * 查询计划任务
     */
    @ApiOperation("查询计划任务")
    @PreAuthorize("hasAuthority('jobs:jobs:list')")
    @GetMapping("/list")
    public Object list(EptJobsVo param) {
        return iEptJobsService.mListPage(param);
    }

    /**
     * 获取计划任务详细信息
     */
    @ApiOperation("获取计划任务详细信息")
    @PreAuthorize("hasAuthority('jobs:jobs:query')")
    @GetMapping("/{id}")
    public Object getInfo(@NotNull(message = "form.input.key.empty") @PathVariable("id") Long id) {
        EptJobs obj = iEptJobsService.getById(id);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", id);
        }
        return obj;
    }

    /**
     * 新增计划任务
     */
    @ApiOperation("新增计划任务")
    @PreAuthorize("hasAuthority('jobs:jobs:add')")
    @PostMapping
    public Object add(@RequestBody EptJobsVo vo) throws SchedulerException {
        if (!iEptJobsService.addVo(vo, EptJobs.class)) {
            throw new CustomI18nException();
        }
        quartzJobs.join(vo);
        return vo;
    }

    /**
     * 修改计划任务
     */
    @ApiOperation("修改计划任务")
    @PreAuthorize("hasAuthority('jobs:jobs:edit')")
    @PutMapping
    public Object edit(@RequestBody EptJobsVo vo) throws SchedulerException {
        if (!iEptJobsService.editVo(vo, EptJobs.class)) {
            throw new CustomI18nException();
        }
        quartzJobs.join(vo);
        return vo;
    }

    @SuccessHandle
    @PreAuthorize("hasAuthority('jobs:jobs:edit')")
    @PutMapping("enable")
    public Object enable(@RequestBody JSONObject object) throws SchedulerException {
        Long id = object.getLong("id");
        Long deptId = object.getLong("deptId");
        String value = "0".equals(object.getString("status")) ? "0" : "1";
        LambdaUpdateChainWrapper<EptJobs> wrapper = iEptJobsService.lambdaUpdate().set(EptJobs::getStatus, value).eq(EptJobs::getId, id).eq(EptJobs::getDeptId, deptId);
        if (!wrapper.update()) {
            throw new CustomI18nException();
        }
        EptJobs jobs = iEptJobsService.getById(id);
        quartzJobs.change(jobs);
        return jobs;
    }


    /**
     * 删除计划任务
     */
    @ApiOperation("删除计划任务")
    @PreAuthorize("hasAuthority('jobs:jobs:remove')")
    @DeleteMapping("/{ids}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable Long[] ids) throws SchedulerException {
        List<EptJobs> eptJobs = iEptJobsService.listByIds(Arrays.asList(ids));
        if (!iEptJobsService.removeByIds(Arrays.asList(ids))) {
            throw new CustomI18nException();
        }
        // 移除计划任务
        quartzJobs.remove(eptJobs.toArray(EptJobs[]::new));
        return "SUCCESS";
    }
}
