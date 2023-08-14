package com.vanvov.quartz.task;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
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
import org.apache.commons.lang3.StringUtils;
import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.*;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/6/6
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component("quartzJobs")
public class QuartzJobs {
    private static final Logger logger = LoggerFactory.getLogger("quartz-jobs");
    private final EptJobsMapper jobsMapper;
    private final Scheduler scheduler;
    private final IModuleService iModuleService;

    /**
     * @param strings 日期字符串
     */
    private LocalDate[] string2date(String[] strings) {
        // 日期
        final Pattern tPattern = Pattern.compile("^\\d{4}-\\d{1,2}-\\d{1,2}");
        // 有效日期
        return Arrays.stream(strings).filter(t1 -> tPattern.matcher(t1).matches()).map(LocalDate::parse).sorted(LocalDate::compareTo).toArray(LocalDate[]::new);
    }

    /**
     * 时区转换
     *
     * @param dateTime 日期时间
     * @param tZone    时区
     */
    private LocalDateTime dateTimeZone(LocalDateTime dateTime, ZoneId tZone) {
        return dateTime.atZone(tZone).withZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
    }

    /**
     * @param dateTime 时间
     */
    private Date dateTimeZoneToDate(LocalDateTime dateTime) {
        ZoneOffset offset = OffsetDateTime.now().getOffset();
        long time = dateTime.toInstant(offset).toEpochMilli();
        return new Date(time);
    }

    /**
     * 创建计划任务
     */
    private void trigger(EptJobs jobs, String i) throws SchedulerException {
        // 校验JSON格式
        if (!JSON.isValidObject(jobs.getDetails())) {
            logger.error("无效的JSON格式 {}", jobs.getDetails());
            return;
        }
        // 时区
        ZoneId zoneId = Optional.ofNullable(jobs.getTimeZone()).filter(t -> ZoneId.getAvailableZoneIds().contains(t)).map(ZoneId::of).orElse(ZoneId.systemDefault());

        String name = jobs.getName() + "_" + i;
        String group = "TIMER_" + jobs.getDeptId();

        // 清除旧任务
        scheduler.deleteJob(JobKey.jobKey(name, group));
        if ("1".equals(i) && !scheduler.checkExists(JobKey.jobKey(jobs.getName() + "_0", group))) {
            // 已丢弃
            jobsMapper.update(new EptJobs(), new LambdaUpdateWrapper<EptJobs>().set(EptJobs::getExecState, "4").eq(EptJobs::getId, jobs.getId()));

            logger.debug("变价任务不存在，中止还原任务. {} {}", name, group);
            return;
        }
        // 变价&还原
        LocalTime time;
        if ("0".equals(i)) {
            time = Optional.of(jobs.getStart()).orElse(LocalTime.parse("08:00:00"));
        } else {
            time = Optional.of(jobs.getStop()).orElse(LocalTime.parse("22:00:00"));
        }
        // 计划类型(0单次 1每天 2自定义日期 3星期)
        String type = jobs.getType();
        // 任务触发器
        TriggerBuilder<Trigger> builder = TriggerBuilder.newTrigger().withIdentity(name, group);

        JobDataMap jobDataMap = new JobDataMap();
        jobDataMap.put(ScheduleConstants.TASK_PROPERTIES, jobs);
        JobDetail details = JobBuilder.newJob(InvokeQuartzJob.class).withIdentity(name, group).storeDurably().setJobData(jobDataMap).build();
        // 反序列化
        JSONObject jo = JSON.parseObject(jobs.getDetails());
        // 日期、周
        String[] strings = Optional.of(jo).map(t -> t.getString("work")).filter(JSON::isValid).map(t1 -> JSON.parseObject(t1, new TypeReference<String[]>() {
        })).orElse(new String[0]);
        // 简单触发器
        if ("0".equals(type)) {
            LocalDate[] dates = string2date(strings);
            // 触发时间
            LocalDateTime dateTime;
            if (dates.length == 0) {
                dateTime = LocalDateTime.of(LocalDate.now(), time);
            } else {
                dateTime = LocalDateTime.of("0".equals(i) ? dates[0] : dates[dates.length - 1], time);
            }
            // 时区转换
            dateTime = dateTimeZone(dateTime, zoneId);
            // 设置的时间比当前时间早
            if (dateTime.isBefore(LocalDateTime.now())) {
                // 已过期
                jobsMapper.update(new EptJobs(), new LambdaUpdateWrapper<EptJobs>().set(EptJobs::getExecState, "3").eq(EptJobs::getId, jobs.getId()));

                logger.warn("{} {} 触发时间已过期 {}", name, zoneId, dateTime);
                return;
            }
            logger.debug("单次:{} {} {} 状态:{}", name, zoneId, dateTime, "0".equals(jobs.getStatus()) ? "正常" : "暂停");
            // 触发器
            SimpleTrigger trigger = builder.startAt(dateTimeZoneToDate(dateTime)).withSchedule(SimpleScheduleBuilder.simpleSchedule()).build();
            scheduler.scheduleJob(details, trigger);
            // 暂停任务
            if (jobs.getStatus().equals("1")) {
                scheduler.pauseJob(JobKey.jobKey(name, group));
            }
            return;
        }
        // 区间触发器
        if ("2".equals(type)) {
            LocalDate[] dates = string2date(strings);
            LocalDateTime t1, t2;
            if (dates.length == 0) {
                t2 = t1 = dateTimeZone(LocalDateTime.of(LocalDate.now(), time), zoneId);
            } else {
                t1 = dateTimeZone(LocalDateTime.of(dates[0], time), zoneId);
                t2 = dateTimeZone(LocalDateTime.of(dates[dates.length - 1], time), zoneId);
            }
            // 结束节点延迟10分钟
            t2 = t2.plusMinutes(10);
            logger.debug("自定义:{} {} {}<->{} 状态:{}", name, zoneId, t1, t2, "0".equals(jobs.getStatus()) ? "正常" : "暂停");
            // 触发器
            SimpleTrigger trigger = builder.startAt(dateTimeZoneToDate(t1)).endAt(dateTimeZoneToDate(t2)).withSchedule(SimpleScheduleBuilder.repeatHourlyForever(24)).build();
            scheduler.scheduleJob(details, trigger);
            // 暂停任务
            if (jobs.getStatus().equals("1")) {
                scheduler.pauseJob(JobKey.jobKey(name, group));
            }
            return;
        }
        // 时区转换
        time = dateTimeZone(LocalDateTime.of(LocalDate.now(), time), zoneId).toLocalTime();
        // corn表达式秒分时
        String corn = time.getSecond() + " " + time.getMinute() + " " + time.getHour() + " ";
        // 指定星期循环
        if ("3".equals(type)) {
            Pattern tPattern = Pattern.compile("^[1-7]$");
            String week = Arrays.stream(strings).filter(t1 -> tPattern.matcher(t1).matches()).collect(Collectors.joining(","));
            corn = corn + ((week.length() > 0) ? " ? * " + week : "* * ?");
        } else {
            corn = corn + "* * ?";
        }
        logger.debug("星期/每天:{} {} {} 表达式:{} 状态:{}", name, zoneId, strings, corn, "0".equals(jobs.getStatus()) ? "正常" : "暂停");
        if (CronUtils.isValid(corn)) {
            Date date = CronUtils.getNextExecution(corn);
            if (date == null) {
                // 已过期
                jobsMapper.update(new EptJobs(), new LambdaUpdateWrapper<EptJobs>().set(EptJobs::getExecState, "3").eq(EptJobs::getId, jobs.getId()));

                logger.warn("已过期的表达式 {} {}", zoneId, corn);
                return;
            }
            CronTrigger trigger = builder.withSchedule(CronScheduleBuilder.cronSchedule(corn)).build();
            scheduler.scheduleJob(details, trigger);
            // 暂停任务
            if (jobs.getStatus().equals("1")) {
                scheduler.pauseJob(JobKey.jobKey(name, group));
            }
        } else {
            // 已丢弃
            jobsMapper.update(new EptJobs(), new LambdaUpdateWrapper<EptJobs>().set(EptJobs::getExecState, "4").eq(EptJobs::getId, jobs.getId()));

            logger.warn("无效的表达式 {}", corn);
        }
    }

    /**
     * 增加定时任务
     */
    public void join(EptJobsVo vo) throws SchedulerException {
        EptJobs jobs = CglibBeanCopierUtils.copyProperties(vo, EptJobs.class);
        // 默认为启用状态
        if (StringUtils.isBlank(jobs.getStatus())) {
            jobs.setStatus("0");
        }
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
            logger.info("计划任务不存在 {}_{}", id, type);
            return;
        }
        if (!JSON.isValid(jobs.getDetails())) {
            // 已丢弃
            jobsMapper.update(new EptJobs(), new LambdaUpdateWrapper<EptJobs>().set(EptJobs::getExecState, "4").eq(EptJobs::getId, jobs.getId()));

            logger.warn("无效的任务明细 {}", jobs);
            return;
        }
        JSONObject object = JSON.parseObject(jobs.getDetails());

        LambdaUpdateWrapper<EptJobs> wrapper = new LambdaUpdateWrapper<EptJobs>().eq(EptJobs::getId, jobs.getId());
        if ("0".equals(type)) {// 已执行
            wrapper.set(EptJobs::getExecState, "1");
        } else {
            if ("0".equals(jobs.getType())) {// 已终止
                wrapper.set(EptJobs::getExecState, "2");
            } else if ("1".equals(jobs.getType()) || "3".equals(jobs.getType())) {// 待执行
                wrapper.set(EptJobs::getExecState, "0");
            } else {
                String[] strings = Optional.of(object.getString("work")).filter(JSON::isValid).map(t1 -> JSON.parseObject(t1, new TypeReference<String[]>() {
                })).orElse(new String[0]);
                if (strings.length == 0) {//已终止
                    wrapper.set(EptJobs::getExecState, "2");
                } else {
                    // 时区
                    ZoneId zoneId = Optional.ofNullable(object.getString("timeZone")).filter(t -> ZoneId.getAvailableZoneIds().contains(t)).map(ZoneId::of).orElse(ZoneId.systemDefault());
                    LocalDate localDate = LocalDate.parse(strings[strings.length - 1]);
                    LocalTime time = Optional.of(jobs.getStop()).orElse(LocalTime.now()).plusMinutes(10);
                    LocalDateTime dateTime = dateTimeZone(LocalDateTime.of(localDate, time), zoneId);
                    // 已终止/待执行
                    wrapper.set(EptJobs::getExecState, dateTime.isAfter(LocalDateTime.now()) ? "2" : "0");
                }
            }
        }
        jobsMapper.update(new EptJobs(), wrapper);
        // 商品
        String[] strings = object.getObject("goods", new TypeReference<String[]>() {
        });
        List<EptPriceTag> tagList = new ArrayList<>();
        for (String string : strings) {
            tagList.addAll(iModuleService.relationTagList(EptPriceTag::getGoodsId, string));
        }
        if (tagList.size() == 0) {
            logger.info("没有相关的价签");
            return;
        }
        Long[] ids = tagList.stream().map(EptPriceTag::getTagId).toArray(Long[]::new);
        // 变更字段
        List<Map<String, Object>> mFields = object.getObject("fields", new TypeReference<List<Map<String, Object>>>() {
        });
        Map<String, String> fields = mFields.stream().filter(Objects::nonNull).filter(t -> t.get("label") != null).filter(t -> StrUtils.isFloat(t.get("value"))).collect(Collectors.toMap(t -> String.valueOf(t.get("label")), t -> String.valueOf(t.get("value")), (v1, v2) -> v1));
        // 变价
        if ("0".equals(type)) {
            logger.info("变价 {} => {}", jobs.getName(), fields);
            iModuleService.renderBachBind(fields, TriggerType.TIMER_UPDATE, ids);
            return;
        }
        // 还原
        Map<String, String> map = fields.entrySet().stream().peek(t -> fields.put(t.getKey(), "1.00")).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (v1, v2) -> v1));
        logger.info("还原 {} => {}", jobs.getName(), map);
        iModuleService.renderBachBind(map, TriggerType.TIMER_UPDATE, ids);
    }
}