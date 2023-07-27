package com.vanvov.quartz.controller;

import com.vanvov.common.exception.CustomTipsException;
import com.vanvov.common.exception.job.TaskException;
import com.vanvov.common.utils.SecurityUtils;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.quartz.domain.SysJob;
import com.vanvov.quartz.service.ISysJobService;
import com.vanvov.quartz.util.CronUtils;
import lombok.RequiredArgsConstructor;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 调度任务信息操作处理
 *
 * @author vanv
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/monitor/job")
public class SysJobController {
    private final ISysJobService jobService;

    /**
     * 查询定时任务列表
     */
    @SuccessHandle(2)
    @PreAuthorize("@ss.hasPermi('monitor:job:list')")
    @GetMapping("/list")
    public Object list(SysJob sysJob) {
        return jobService.selectPageJobList(sysJob);
    }

    /**
     * 获取定时任务详细信息
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('monitor:job:query')")
    @GetMapping(value = "/{jobId}")
    public Object getInfo(@PathVariable("jobId") Long jobId) {
        return jobService.selectJobById(jobId);
    }

    /**
     * 新增定时任务
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('monitor:job:add')")
    @PostMapping
    public Object add(@RequestBody SysJob sysJob) throws SchedulerException, TaskException {
        if (!CronUtils.isValid(sysJob.getCronExpression())) {
            throw new CustomTipsException("cron表达式不正确");
        }
        sysJob.setCreateBy(SecurityUtils.getUsername());
        return jobService.insertJob(sysJob);
    }

    /**
     * 修改定时任务
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('monitor:job:edit')")
    @PutMapping
    public Object edit(@RequestBody SysJob sysJob) throws SchedulerException, TaskException {
        if (!CronUtils.isValid(sysJob.getCronExpression())) {
            throw new CustomTipsException("cron表达式不正确");
        }
        sysJob.setUpdateBy(SecurityUtils.getUsername());
        return jobService.updateJob(sysJob);
    }

    /**
     * 定时任务状态修改
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('monitor:job:changeStatus')")
    @PutMapping("/changeStatus")
    public Object changeStatus(@RequestBody SysJob job) throws SchedulerException {
        SysJob newJob = jobService.selectJobById(job.getJobId());
        newJob.setStatus(job.getStatus());
        return jobService.changeStatus(newJob);
    }

    /**
     * 定时任务立即执行一次
     */
    @SuccessHandle(1)
    @PreAuthorize("@ss.hasPermi('monitor:job:changeStatus')")
    @PutMapping("/run")
    public Object run(@RequestBody SysJob job) throws SchedulerException {
        jobService.run(job);
        return "SUCCESS";
    }

    /**
     * 删除定时任务
     */
    @SuccessHandle
    @PreAuthorize("@ss.hasPermi('monitor:job:remove')")
    @DeleteMapping("/{jobIds}")
    public Object remove(@PathVariable Long[] jobIds) throws SchedulerException, TaskException {
        jobService.deleteJobByIds(jobIds);
        return "SUCCESS";
    }
}
