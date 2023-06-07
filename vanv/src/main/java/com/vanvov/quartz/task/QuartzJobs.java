package com.vanvov.quartz.task;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.constant.ScheduleConstants;
import com.vanvov.modules.jobs.domain.EptJobs;
import com.vanvov.modules.jobs.mapper.EptJobsMapper;
import com.vanvov.quartz.jobs.InvokeQuartzJob;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/6/6
 */
@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component("quartzJobs")
public class QuartzJobs {
    private final EptJobsMapper jobsMapper;
    private final Scheduler scheduler;

    /**
     * 创建计划任务
     */
    public void trigger(EptJobs jobs, String i) throws SchedulerException {
        String name = jobs.getName() + "_" + i;
        String group = "TIMER_" + jobs.getDeptId();
        // 清除旧任务
        scheduler.deleteJob(JobKey.jobKey(name, group));
        // 校验JSON数据
        if (!JSON.isValidObject(jobs.getDetails())) {
            log.error("无效的JSON格式 {}", jobs.getDetails());
            return;
        }
        JobDataMap jobDataMap = new JobDataMap();
        jobDataMap.put(ScheduleConstants.TASK_PROPERTIES, jobs.getId() + "," + i);

        JobDetail detail = JobBuilder.newJob(InvokeQuartzJob.class).withIdentity(name, group).storeDurably().setJobData(jobDataMap).build();

        LocalTime tm = "0".equals(i) ? jobs.getStart() : jobs.getStop();
        // 执行时间
        Date t = new Date(LocalDateTime.of(LocalDate.now(), tm).toInstant(ZoneOffset.ofHours(8)).toEpochMilli());

        TriggerBuilder<Trigger> builder = TriggerBuilder.newTrigger().withIdentity(name, group);
        String type = jobs.getType();
        // 单次触发
        if ("0".equals(type)) {
            SimpleTrigger trigger = builder.startAt(t).withSchedule(SimpleScheduleBuilder.simpleSchedule()).build();
            scheduler.scheduleJob(detail, trigger);
            return;
        }

        String corn = String.format("%d %d %d", tm.getSecond(), tm.getMinute(), tm.getHour());
        // 周期任务
        if ("1".equals(type)) {
            corn = corn + " * * ?"; // 每天
        } else if ("2".equals(type)) {
            corn = corn + " 6,8,9 6 ?"; // 指定日期
        } else {
            corn = corn + " ? * 2,3"; // 指定星期
        }
        log.info("定时器表达式 {}", corn);
        CronTrigger trigger = builder.withSchedule(CronScheduleBuilder.cronSchedule(corn)).build();
        scheduler.scheduleJob(detail, trigger);
    }

    /**
     * 初始化计划任务
     */
    public void startup() throws SchedulerException {
        LambdaQueryWrapper<EptJobs> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EptJobs::getStatus, "0");
        List<EptJobs> list = jobsMapper.selectList(wrapper);
        if (list == null) return;
        // 初始化任务
        for (EptJobs jobs : list) {
            // 开始
            trigger(jobs, "0");
            // 结束
            trigger(jobs, "1");
        }
    }


    /**
     * @param id   计划ID
     * @param type 计划类型 (0变价 1还原)
     */
    public void execute(String id, String type) {
        EptJobs jobs = jobsMapper.selectById(id);
        if (jobs == null) {
            log.info("计划任务不存在 {}", id);
            return;
        }

        // 变价
        if ("0".equals(type)) {

            return;
        }
        // 还原

    }
}
