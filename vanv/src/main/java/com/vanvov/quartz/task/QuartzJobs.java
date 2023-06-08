package com.vanvov.quartz.task;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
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
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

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
        jobDataMap.put(ScheduleConstants.TASK_PROPERTIES, jobs.getId() + "_" + i);

        // 变价&还原
        LocalTime localTime = "0".equals(i) ? jobs.getStart() : jobs.getStop();

        TriggerBuilder<Trigger> builder = TriggerBuilder.newTrigger().withIdentity(name, group);
        JobDetail detail = JobBuilder.newJob(InvokeQuartzJob.class).withIdentity(name, group).storeDurably().setJobData(jobDataMap).build();
        // 执行类型
        String type = jobs.getType();
        // corn表达式时间部分
        String corn = localTime.getSecond() + " " + localTime.getMinute() + " " + localTime.getHour() + " ";
        // 日期&周
        String work = JSON.parseObject(jobs.getDetails()).getString("work");
        // 日期正则
        final Pattern tPattern = Pattern.compile("^\\d{4}-\\d{1,2}-\\d{1,2}");
        // 单次触发
        if ("0".equals(type)) {
            // 执行时间
            LocalDate localDate = Optional.ofNullable(work).map(t1 -> t1.split(",")).filter(t1 -> t1.length == 2).map(t1 -> "0".equals(i) ? t1[0] : t1[1]).filter(t1 -> tPattern.matcher(t1).matches()).map(LocalDate::parse).orElse(LocalDate.now());
            Date t = new Date(LocalDateTime.of(localDate, localTime).toInstant(ZoneOffset.ofHours(8)).toEpochMilli());
            SimpleTrigger trigger = builder.startAt(t).withSchedule(SimpleScheduleBuilder.simpleSchedule()).build();
            scheduler.scheduleJob(detail, trigger);
            return;
        }
        // 周期任务
        if ("1".equals(type)) {
            corn = corn + " * * ?"; // 每天
        } else if ("2".equals(type)) {
            //String[] strings = Optional.ofNullable(work).map(t1 -> t1.split(",")).orElse(new String[]{});
            //Arrays.stream(strings).filter(t1->tPattern.matcher(t1).matches()).map(LocalDate::parse).
            //List<String> date = JSON.parseObject(jobs.getDetails()).getObject("date", new TypeReference<List<String>>() {});
            //date.stream().filter(str -> date.matcher(str).matches()).map(str -> str.split("-"))
            corn = corn + " 6,8,9 6 ?"; // 指定日期
        } else if ("3".equals(type)) {
            List<String> week = JSON.parseObject(jobs.getDetails()).getObject("week", new TypeReference<List<String>>() {
            });
            final Pattern pattern = Pattern.compile("^[1-7]$");
            corn = corn + " ? * " + week.stream().filter(str -> pattern.matcher(str).matches()).collect(Collectors.joining(",")); // 指定星期
        } else {
            // 时段执行
        }

        log.info("定时器表达式 {}", corn);
        CronTrigger trigger = builder.withSchedule(CronScheduleBuilder.cronSchedule(corn)).build();
        //scheduler.scheduleJob(detail, trigger);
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
