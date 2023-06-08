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
import java.util.*;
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
     * 表达式转换
     *
     * @param type 计划类型 1每天 2自定义日期 3星期
     */
    private String corn(String type, String[] strings) {
        // 日期区间
        if ("2".equals(type)) {
            // 日期
            final Pattern tPattern = Pattern.compile("^\\d{4}-\\d{1,2}-\\d{1,2}");
            Set<String[]> set = Arrays.stream(strings).filter(t1 -> tPattern.matcher(t1).matches()).map(t1 -> t1.split("-")).collect(Collectors.toSet());
            if (set.size() == 0) {
                LocalDateTime now = LocalDateTime.now();
                return now.getDayOfMonth() + " " + now.getMonth() + " ? " + now.getYear();
            }
            // 年
            String year = set.stream().map(t1 -> t1[0]).distinct().collect(Collectors.joining(","));
            // 月
            String month = set.stream().map(t1 -> t1[1]).distinct().collect(Collectors.joining(","));
            // 日
            String day = set.stream().map(t1 -> t1[2]).distinct().collect(Collectors.joining(","));

            return day + " " + month + " ? " + year;
        }
        // 周
        if ("3".equals(type)) {
            Pattern tPattern = Pattern.compile("^[1-7]$");
            String week = Arrays.stream(strings).filter(t1 -> tPattern.matcher(t1).matches()).collect(Collectors.joining(","));
            if (week.length() > 0) {
                return " ? * " + week;
            }
        }
        return "* * ?";
    }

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
        // 变价&还原
        LocalTime time = "0".equals(i) ? jobs.getStart() : jobs.getStop();
        // 执行类型
        String type = jobs.getType();

        TriggerBuilder<Trigger> builder = TriggerBuilder.newTrigger().withIdentity(name, group);

        JobDataMap jobDataMap = new JobDataMap();
        jobDataMap.put(ScheduleConstants.TASK_PROPERTIES, jobs.getId() + "_" + i);
        JobDetail detail = JobBuilder.newJob(InvokeQuartzJob.class).withIdentity(name, group).storeDurably().setJobData(jobDataMap).build();
        // corn表达式秒分时
        String corn = time.getSecond() + " " + time.getMinute() + " " + time.getHour() + " ";
        // 日期、周
        String work = JSON.parseObject(jobs.getDetails()).getString("work");
        String[] strings = Optional.ofNullable(work).filter(JSON::isValid).map(t1 -> JSON.parseObject(t1, new TypeReference<String[]>() {
        })).orElse(new String[0]);
        // 日期
        final Pattern tPattern = Pattern.compile("^\\d{4}-\\d{1,2}-\\d{1,2}");
        // 简单触发器
        if ("0".equals(type)) {
            // 校验日期
            LocalDate[] dates = Arrays.stream(strings).filter(t1 -> tPattern.matcher(t1).matches()).map(LocalDate::parse).toArray(LocalDate[]::new);
            // 执行日期
            LocalDate date = dates.length == 0 ? LocalDate.now() : ("0".equals(i) ? dates[0] : dates[dates.length - 1]);
            // 触发时间
            Date t = new Date(LocalDateTime.of(date, time).toInstant(ZoneOffset.ofHours(8)).toEpochMilli());
            // 触发器
            SimpleTrigger trigger = builder.startAt(t).withSchedule(SimpleScheduleBuilder.simpleSchedule()).build();
            scheduler.scheduleJob(detail, trigger);
            return;
        }
        // 定时器表达式
        corn = corn + corn(type, strings);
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
        System.out.println("id = " + id);
        System.out.println("type = " + type);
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
