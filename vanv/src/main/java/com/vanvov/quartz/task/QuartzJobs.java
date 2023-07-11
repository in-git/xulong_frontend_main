package com.vanvov.quartz.task;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vanvov.common.constant.ScheduleConstants;
import com.vanvov.common.enums.TriggerType;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.modules.common.service.IModuleService;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.jobs.domain.EptJobs;
import com.vanvov.modules.jobs.mapper.EptJobsMapper;
import com.vanvov.modules.jobs.vo.EptJobsVo;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.quartz.jobs.InvokeQuartzJob;
import com.vanvov.quartz.util.CronUtils;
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
    private final IModuleService iModuleService;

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
    private void trigger(EptJobs jobs, String i) throws SchedulerException {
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
        jobDataMap.put(ScheduleConstants.TASK_PROPERTIES, jobs);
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
            // 没有设置日期时,变价时间在当前时间之前则日期往后延迟一天
            if (dates.length == 0 && jobs.getStart().isBefore(LocalTime.now())) {
                date = date.plusDays(1);
            }
            // 触发时间
            LocalDateTime dateTime = LocalDateTime.of(date, time);
            Date t = new Date(dateTime.toInstant(ZoneOffset.ofHours(8)).toEpochMilli());
            // 触发器
            SimpleTrigger trigger = builder.startAt(t).withSchedule(SimpleScheduleBuilder.simpleSchedule()).build();
            scheduler.scheduleJob(detail, trigger);
            // 暂停任务
            if (jobs.getStatus().equals("1")) {
                scheduler.pauseJob(JobKey.jobKey(name, group));
            }
            return;
        }
        // 定时器表达式
        corn = corn + corn(type, strings);
        if (CronUtils.isValid(corn)) {
            Date date = CronUtils.getNextExecution(corn);
            if (date == null) {
                log.info("已过期的表达式 {}", corn);
                return;
            }
            CronTrigger trigger = builder.withSchedule(CronScheduleBuilder.cronSchedule(corn)).build();
            scheduler.scheduleJob(detail, trigger);
            // 暂停任务
            if (jobs.getStatus().equals("1")) {
                scheduler.pauseJob(JobKey.jobKey(name, group));
            }
        } else {
            log.info("无效的表达式 {}", corn);
        }
    }

    /**
     * 增加定时任务
     */
    public void join(EptJobsVo vo) throws SchedulerException {
        EptJobs jobs = CglibBeanCopierUtils.copyProperties(vo, EptJobs.class);
        // 改价
        trigger(jobs, "0");
        // 还原
        trigger(jobs, "1");
    }

    /**
     * 计划任务启用
     */
    public void change(EptJobsVo vo) throws SchedulerException {
        EptJobs job = CglibBeanCopierUtils.copyProperties(vo, EptJobs.class);
        String status = job.getStatus();
        String group = "TIMER_" + job.getDeptId();
        // 清除旧任务
        for (int i = 0; i < 2; i++) {
            JobKey jobKey = JobKey.jobKey(job.getName() + "_" + i, group);
            if (scheduler.checkExists(jobKey)) {
                if ("0".equals(status)) {
                    scheduler.resumeJob(jobKey);
                } else {
                    scheduler.pauseJob(jobKey);
                }
            }
        }
    }

    /**
     * 删除定时任务
     */
    public void remove(EptJobs... jobs) throws SchedulerException {
        if (jobs == null) return;
        for (EptJobs job : jobs) {
            String group = "TIMER_" + job.getDeptId();
            // 清除旧任务
            for (int i = 0; i < 2; i++) {
                JobKey jobKey = JobKey.jobKey(job.getName() + "_" + i, group);
                if (scheduler.checkExists(jobKey)) {
                    scheduler.deleteJob(jobKey);
                }
            }
        }
    }

    /**
     * 初始化计划任务
     */
    public void startup() throws SchedulerException {
        List<EptJobs> list = jobsMapper.selectList(new LambdaQueryWrapper<>());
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
    public void execute(Long id, String type) {
        EptJobs jobs = jobsMapper.selectById(id);
        if (jobs == null) {
            log.info("计划任务不存在 {}", id);
            return;
        }
        if (!JSON.isValid(jobs.getDetails())) {
            log.warn("无效的任务明细");
            return;
        }
        JSONObject object = JSON.parseObject(jobs.getDetails());
        // 商品
        String[] strings = object.getObject("goods", new TypeReference<String[]>() {
        });
        List<EptPriceTag> tagList = new ArrayList<>();
        for (String string : strings) {
            tagList.addAll(iModuleService.relationTagList(EptPriceTag::getGoodsId, string));
        }
        if (tagList.size() == 0) {
            log.info("没有相关的价签");
            return;
        }
        Long[] ids = tagList.stream().map(EptPriceTag::getTagId).toArray(Long[]::new);
        // 变更字段
        List<Map<String, Object>> mFields = object.getObject("fields", new TypeReference<List<Map<String, Object>>>() {
        });
        Map<String, String> fields = mFields.stream().filter(Objects::nonNull).filter(t -> t.get("label") != null).filter(t -> StrUtils.isFloat(t.get("value"))).collect(Collectors.toMap(t -> String.valueOf(t.get("label")), t -> String.valueOf(t.get("value")), (v1, v2) -> v1));
        // 变价
        if ("0".equals(type)) {
            iModuleService.renderBachBind(fields, TriggerType.TIMER_UPDATE, ids);
            return;
        }
        // 还原
        Map<String, String> map = fields.entrySet().stream().peek(t -> fields.put(t.getKey(), "1.00")).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (v1, v2) -> v1));
        iModuleService.renderBachBind(map, TriggerType.TIMER_UPDATE, ids);
    }
}