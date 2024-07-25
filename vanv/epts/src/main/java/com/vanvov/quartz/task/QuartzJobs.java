package com.vanvov.quartz.task;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.vanvov.common.constant.ScheduleConstants;
import com.vanvov.common.enums.TriggerType;
import com.vanvov.common.utils.DateTimeUtils;
import com.vanvov.common.utils.reflect.CglibBeanCopierUtils;
import com.vanvov.modules.common.domain.ModuleConfigure;
import com.vanvov.modules.common.domain.ObjectMeta;
import com.vanvov.modules.common.service.IMediaService;
import com.vanvov.modules.common.service.IModuleService;
import com.vanvov.modules.common.utils.StrUtils;
import com.vanvov.modules.device.service.IEptMediaDeviceService;
import com.vanvov.modules.jobs.domain.EptJobs;
import com.vanvov.modules.jobs.mapper.EptJobsMapper;
import com.vanvov.modules.jobs.vo.EptJobsVo;
import com.vanvov.modules.priceTag.domain.EptPriceTag;
import com.vanvov.modules.publicize.domain.EptPublicize;
import com.vanvov.modules.publicize.mapper.EptPublicizeMapper;
import com.vanvov.modules.publicize.vo.EptPublicizeVo;
import com.vanvov.quartz.jobs.InvokeQuartzJob;
import com.vanvov.quartz.util.CronUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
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
    private final Pattern CHECK_TIME = Pattern.compile("(([0-1][0-9])|(2[0-3]))(:[0-5][0-9]){2}");
    private final EptJobsMapper jobsMapper;
    private final EptPublicizeMapper publicizeMapper;
    private final Scheduler scheduler;
    private final IModuleService iModuleService;
    private final IMediaService iMediaService;
    private final IEptMediaDeviceService iEptMediaDeviceService;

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
     * 创建广告任务
     */
    private void trigger(EptPublicize publicize, String i) throws SchedulerException {
        if (publicize == null || publicize.getObjects() == null || (!publicize.getType().equals("2") && publicize.getObjects().isEmpty()))
            return;
        // 800*1024
        Pattern pattern = Pattern.compile("\\d{1,3}\\*\\d{1,4}");
        if (!pattern.matcher(publicize.getPublicizeSize()).matches()) {
            logger.info("publicize invalid. {}", publicize.getPublicizeSize());
            return;
        }
        // 时区
        ZoneId zoneId = Optional.ofNullable(publicize.getTimeZone()).filter(t -> ZoneId.getAvailableZoneIds().contains(t)).map(ZoneId::of).orElse(ZoneId.systemDefault());

        String group = "TIMER_" + publicize.getDeptId();

        // 时间
        List<JSONObject> jsonObjects = publicize.getPublishTime().toJavaList(JSONObject.class);

        // 计划类型(0单次 1每天 2自定义日期 3星期)
        String type = publicize.getTimeType();

        for (int index = 0; index < jsonObjects.size(); index++) {
            String prefix = "[" + publicize.getName() + "|" + publicize.getDeptId() + "|" + index + "]_";
            String name = prefix + i;

            JSONObject object = jsonObjects.get(index);

            String start = object.getString("start");
            String end = object.getString("end");

            //发布&还原
            LocalTime time;
            if ("0".equals(i)) {
                time = LocalTime.parse(CHECK_TIME.matcher(start).matches() ? start : "08:00:00");
            } else {
                time = LocalTime.parse(CHECK_TIME.matcher(end).matches() ? end : "22:00:00");
            }
            // 日期、周
            String[] strings = Optional.of(object.getString("work")).filter(JSON::isValid).map(t1 -> JSON.parseObject(t1, new TypeReference<String[]>() {
            })).orElse(new String[0]);

            // 任务触发器
            TriggerBuilder<Trigger> builder = TriggerBuilder.newTrigger().withIdentity(name, group);

            JobDataMap jobDataMap = new JobDataMap();
            jobDataMap.put(ScheduleConstants.TASK_PROPERTIES, publicize);
            JobDetail details = JobBuilder.newJob(InvokeQuartzJob.class).withIdentity(name, group).storeDurably().setJobData(jobDataMap).build();

            // 简单触发器
            if ("0".equals(type)) {
                LocalDate[] dates = string2date(strings);
                LocalDate date;
                if (dates.length == 0) {
                    date = LocalDate.now();
                } else {
                    date = "0".equals(i) ? dates[0] : dates[dates.length - 1];
                }
                // 时区转换
                LocalDateTime dateTime = DateTimeUtils.serverTime(LocalDateTime.of(date, time), zoneId);
                // 设置的时间比当前时间早
                if (dateTime.isBefore(LocalDateTime.now())) {
                    logger.warn("{} {} 触发时间已过期 {}", name, zoneId, dateTime);
                    continue;
                }
                // 清除原有任务
                scheduler.deleteJob(JobKey.jobKey(name, group));
                logger.info("单次:{} {} {} 状态:{}", name, zoneId, dateTime, "0".equals(publicize.getPublishStatus()) ? "投放中" : "未投放");
                // 触发器
                SimpleTrigger trigger = builder.startAt(DateTimeUtils.dateTimeToDate(dateTime)).withSchedule(SimpleScheduleBuilder.simpleSchedule()).build();
                scheduler.scheduleJob(details, trigger);

                // 暂停任务
                if (publicize.getPublishStatus().equals("1")) {
                    scheduler.pauseJob(JobKey.jobKey(name, group));
                }
                continue;
            }
            // 清除原有任务
            scheduler.deleteJob(JobKey.jobKey(name, group));
            // 还原任务
            if ("1".equals(i)) {
                // 任务不存在或已过期，终止任务
                if (!scheduler.checkExists(JobKey.jobKey(prefix + "0", group))) {
                    logger.info("广告投放任务不存在，中止任务. {} {}", name, group);
                    continue;
                }
            }

            // 区间循环触发器
            if ("2".equals(type)) {
                LocalDate[] dates = string2date(strings);
                LocalDateTime t1, t2;
                if (dates.length == 0) {
                    t2 = t1 = DateTimeUtils.serverTime(LocalDateTime.of(LocalDate.now(), time), zoneId);
                } else {
                    t1 = DateTimeUtils.serverTime(LocalDateTime.of(dates[0], time), zoneId);
                    t2 = DateTimeUtils.serverTime(LocalDateTime.of(dates[dates.length - 1], time), zoneId);
                }
                // 结束节点延迟10秒
                t2 = t2.plusSeconds(10);

                // 触发器
                SimpleTrigger trigger = builder.startAt(DateTimeUtils.dateTimeToDate(t1)).endAt(DateTimeUtils.dateTimeToDate(t2)).withSchedule(SimpleScheduleBuilder.repeatHourlyForever(24)).build();
                logger.info("自定义:{} {} {}-{} 状态:{}", name, zoneId, t1, t2, "0".equals(publicize.getPublishStatus()) ? "投放中" : "未投放");
                scheduler.scheduleJob(details, trigger);
                // 暂停任务
                if (publicize.getPublishStatus().equals("1")) {
                    scheduler.pauseJob(JobKey.jobKey(name, group));
                }
                continue;
            }
            // 时区转换
            time = DateTimeUtils.serverTime(LocalDateTime.of(LocalDate.now(), time), zoneId).toLocalTime();

            // corn表达式秒分时
            String corn = time.getSecond() + " " + time.getMinute() + " " + time.getHour() + " ";
            // 指定星期循环
            if ("3".equals(type)) {
                Pattern tPattern = Pattern.compile("^[1-7]$");
                String week = Arrays.stream(publicize.getWeek().split(",")).filter(t1 -> tPattern.matcher(t1).matches()).collect(Collectors.joining(","));
                corn = corn + ((!week.isEmpty()) ? " ? * " + week : "* * ?");
            } else {
                corn = corn + "* * ?";
            }
            logger.info("星期/每天:{} {} {} 表达式:{} 状态:{}", name, zoneId, strings, corn, "0".equals(publicize.getPublishStatus()) ? "投放中" : "未投放");
            if (CronUtils.isValid(corn)) {
                Date date = CronUtils.getNextExecution(corn);
                if (date == null) {
                    logger.warn("已过期的表达式 {} {}", zoneId, corn);
                    continue;
                }
                CronTrigger trigger = builder.withSchedule(CronScheduleBuilder.cronSchedule(corn)).build();
                scheduler.scheduleJob(details, trigger);
                // 暂停任务
                if (publicize.getPublishStatus().equals("1")) {
                    scheduler.pauseJob(JobKey.jobKey(name, group));
                }
            } else {
                logger.warn("无效的表达式 {}", corn);
            }
        }
    }

    /**
     * 定时改价任务
     */
    private void trigger(EptJobs jobs, String i) throws SchedulerException {
        // 校验JSON格式
        if (!JSON.isValidObject(jobs.getDetails())) {
            logger.error("无效的JSON格式 {}", jobs.getDetails());
            return;
        }
        // 时区
        ZoneId zoneId = Optional.ofNullable(jobs.getTimeZone()).filter(t -> ZoneId.getAvailableZoneIds().contains(t)).map(ZoneId::of).orElse(ZoneId.systemDefault());
        String name = "[" + jobs.getName() + "|" + jobs.getDeptId() + "]_" + i;

        String group = "TIMER_" + jobs.getDeptId();
        // 变价&还原
        LocalTime time;
        if ("0".equals(i)) {
            time = Optional.of(jobs.getStart()).orElse(LocalTime.parse("08:00:00"));
        } else {
            time = Optional.of(jobs.getStop()).orElse(LocalTime.parse("22:00:00"));
        }
        // 计划类型(0单次 1每天 2自定义日期 3星期)
        String type = jobs.getType();
        // 反序列化
        JSONObject jo = JSON.parseObject(jobs.getDetails());
        // 日期、周
        String[] strings = Optional.of(jo).map(t -> t.getString("work")).filter(JSON::isValid).map(t1 -> JSON.parseObject(t1, new TypeReference<String[]>() {
        })).orElse(new String[0]);

        // 任务触发器
        TriggerBuilder<Trigger> builder = TriggerBuilder.newTrigger().withIdentity(name, group);

        JobDataMap jobDataMap = new JobDataMap();
        jobDataMap.put(ScheduleConstants.TASK_PROPERTIES, jobs);
        JobDetail details = JobBuilder.newJob(InvokeQuartzJob.class).withIdentity(name, group).storeDurably().setJobData(jobDataMap).build();

        // 简单触发器
        if ("0".equals(type)) {
            LocalDate[] dates = string2date(strings);
            LocalDate date;
            if (dates.length == 0) {
                date = LocalDate.now();
            } else {
                date = "0".equals(i) ? dates[0] : dates[dates.length - 1];
            }
            // 时区转换
            LocalDateTime dateTime = DateTimeUtils.serverTime(LocalDateTime.of(date, time), zoneId);
            // 设置的时间比当前时间早
            if (dateTime.isBefore(LocalDateTime.now())) {
                jobsMapper.update(new EptJobs(), new LambdaUpdateWrapper<EptJobs>().set(EptJobs::getExecState, "3").eq(EptJobs::getId, jobs.getId())); // 已过期
                logger.warn("{} {} 触发时间已过期 {}", name, zoneId, dateTime);
                return;
            }
            // 清除原有任务
            scheduler.deleteJob(JobKey.jobKey(name, group));
            logger.info("单次:{} {} {} 状态:{}", name, zoneId, dateTime, "0".equals(jobs.getStatus()) ? "正常" : "暂停");
            // 触发器
            SimpleTrigger trigger = builder.startAt(DateTimeUtils.dateTimeToDate(dateTime)).withSchedule(SimpleScheduleBuilder.simpleSchedule()).build();
            scheduler.scheduleJob(details, trigger);
            // 暂停任务
            if (jobs.getStatus().equals("1")) {
                scheduler.pauseJob(JobKey.jobKey(name, group));
            }
            return;
        }
        // 清除原有任务
        scheduler.deleteJob(JobKey.jobKey(name, group));
        // 还原任务
        if ("1".equals(i)) {
            // 变价任务不存在或已过期，终止任务
            if (!scheduler.checkExists(JobKey.jobKey(jobs.getName() + "_0", group))) {
                LambdaUpdateWrapper<EptJobs> wrapper = new LambdaUpdateWrapper<EptJobs>().set(EptJobs::getExecState, "4").eq(EptJobs::getId, jobs.getId());
                jobsMapper.update(new EptJobs(), wrapper); // 已丢弃
                logger.info("变价任务不存在，中止还原任务. {} {}", name, group);
                return;
            }
        }
        // 区间循环触发器
        if ("2".equals(type)) {
            LocalDate[] dates = string2date(strings);
            LocalDateTime t1, t2;
            if (dates.length == 0) {
                t2 = t1 = DateTimeUtils.serverTime(LocalDateTime.of(LocalDate.now(), time), zoneId);
            } else {
                t1 = DateTimeUtils.serverTime(LocalDateTime.of(dates[0], time), zoneId);
                t2 = DateTimeUtils.serverTime(LocalDateTime.of(dates[dates.length - 1], time), zoneId);
            }
            // 结束节点延迟10秒
            t2 = t2.plusSeconds(10);
            logger.info("自定义:{} {} {} -> {} 状态:{}", name, zoneId, t1, t2, "0".equals(jobs.getStatus()) ? "正常" : "暂停");
            // 触发器
            SimpleTrigger trigger = builder.startAt(DateTimeUtils.dateTimeToDate(t1)).endAt(DateTimeUtils.dateTimeToDate(t2)).withSchedule(SimpleScheduleBuilder.repeatHourlyForever(24)).build();
            scheduler.scheduleJob(details, trigger);
            // 暂停任务
            if (jobs.getStatus().equals("1")) {
                scheduler.pauseJob(JobKey.jobKey(name, group));
            }
            return;
        }
        // 时区转换
        time = DateTimeUtils.serverTime(LocalDateTime.of(LocalDate.now(), time), zoneId).toLocalTime();

        // corn表达式秒分时
        String corn = time.getSecond() + " " + time.getMinute() + " " + time.getHour() + " ";
        // 指定星期循环
        if ("3".equals(type)) {
            Pattern tPattern = Pattern.compile("^[1-7]$");
            String week = Arrays.stream(strings).filter(t1 -> tPattern.matcher(t1).matches()).collect(Collectors.joining(","));
            corn = corn + ((!week.isEmpty()) ? " ? * " + week : "* * ?");
        } else {
            corn = corn + "* * ?";
        }
        logger.info("星期/每天:{} {} {} 表达式:{} 状态:{}", name, zoneId, strings, corn, "0".equals(jobs.getStatus()) ? "正常" : "暂停");
        if (CronUtils.isValid(corn)) {
            Date date = CronUtils.getNextExecution(corn);
            if (date == null) {
                jobsMapper.update(new EptJobs(), new LambdaUpdateWrapper<EptJobs>().set(EptJobs::getExecState, "3").eq(EptJobs::getId, jobs.getId())); // 已过期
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
            jobsMapper.update(new EptJobs(), new LambdaUpdateWrapper<EptJobs>().set(EptJobs::getExecState, "4").eq(EptJobs::getId, jobs.getId())); // 已丢弃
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
    public void change(EptJobs job) throws SchedulerException {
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

    public void join(EptPublicizeVo vo) throws SchedulerException {
        EptPublicize publicize = CglibBeanCopierUtils.copyProperties(vo, EptPublicize.class);
        if (StringUtils.isBlank(publicize.getPublishStatus())) {
            publicize.setPublishStatus("0");
        }
        trigger(publicize, "0");

        trigger(publicize, "1");
    }

    public void change(EptPublicize publicize) throws SchedulerException {
        String status = publicize.getPublishStatus();
        String group = "TIMER_" + publicize.getDeptId();
        JSONArray publishTime = publicize.getPublishTime();
        if (publishTime == null || publishTime.isEmpty()) return;

        String prefix = publicize.getName() + "_";
        for (int i = 0; i < publishTime.size(); i++) {
            for (int j = 0; j < 2; j++) {
                JobKey jobKey = JobKey.jobKey(prefix + i + "_" + j, group);
                if (scheduler.checkExists(jobKey)) {
                    if ("0".equals(status)) {
                        scheduler.resumeJob(jobKey);
                    } else {
                        scheduler.pauseJob(jobKey);
                    }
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
     * 删除广告任务
     */
    public void remove(EptPublicize... publicizes) throws SchedulerException {
        if (publicizes == null) return;
        for (EptPublicize publicize : publicizes) {
            String group = "TIMER_" + publicize.getDeptId();
            // 清除旧任务
            int size = publicize.getPublishTime().size();
            for (int i = 0; i < 2; i++) {
                for (int index = 0; index < size; index++) {
                    String prefix = "[" + publicize.getName() + "|" + publicize.getDeptId() + "|" + index + "]_";
                    JobKey jobKey = JobKey.jobKey(prefix + i, group);
                    if (scheduler.checkExists(jobKey)) {
                        scheduler.deleteJob(jobKey);
                    }
                }
            }
        }
    }

    /**
     * 初始化计划任务
     */
    public void startup() throws SchedulerException {
        List<EptJobs> list = jobsMapper.selectList(new LambdaQueryWrapper<>());
        if (list != null) {
            // 初始化任务
            for (EptJobs jobs : list) {
                // 开始
                trigger(jobs, "0");
                // 结束
                trigger(jobs, "1");
            }
        }
        List<EptPublicize> publicizes = publicizeMapper.selectList(new LambdaQueryWrapper<>());
        if (publicizes != null) {
            // 初始化任务
            for (EptPublicize publicize : publicizes) {
                // 开始
                trigger(publicize, "0");
                // 结束
                trigger(publicize, "1");
            }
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
            jobsMapper.update(new EptJobs(), new LambdaUpdateWrapper<EptJobs>().set(EptJobs::getExecState, "4").eq(EptJobs::getId, jobs.getId())); // 已丢弃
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
                    LocalDateTime dateTime = DateTimeUtils.serverTime(LocalDateTime.of(localDate, time), zoneId);
                    // 已终止/待执行
                    wrapper.set(EptJobs::getExecState, dateTime.isAfter(LocalDateTime.now()) ? "2" : "0");
                }
            }
        }
        jobsMapper.update(new EptJobs(), wrapper);
        // 模版
        List<Map<String, Long>> mTemplates = object.containsKey("template") ? object.getObject("template", new TypeReference<>() {
        }) : new ArrayList<>();

        Map<Long, Long> templates = mTemplates.stream().filter(Objects::nonNull).filter(t -> StrUtils.isInteger(t.get("resolutionId"))).filter(t -> StrUtils.isInteger(t.get("templateId"))).collect(Collectors.toMap(t -> t.get("resolutionId"), t -> t.get("templateId"), (v1, v2) -> v1));
        // 商品
        String[] strings = object.containsKey("goods") ? object.getObject("goods", new TypeReference<>() {
        }) : new String[0];
        // 变更字段
        List<Map<String, Object>> mFields = object.containsKey("fields") ? object.getObject("fields", new TypeReference<>() {
        }) : new ArrayList<>();

        Map<String, Map<String, String>> fields = mFields.stream().filter(Objects::nonNull).filter(t -> t.get("label") != null).filter(t -> StrUtils.isFloat(t.get("value"))).collect(Collectors.toMap(t -> (String) t.get("label"), t -> {
            Map<String, String> tmp = new HashMap<>();
            tmp.put("value", String.valueOf(t.get("value")));
            tmp.put("type", Optional.ofNullable(t.get("type")).map(String::valueOf).orElse("0"));
            return tmp;
        }, (v1, v2) -> v1));

        ModuleConfigure configure = new ModuleConfigure(TriggerType.TIMER_UPDATE, StrUtils.snowId());
        configure.setFields(fields);
        if ("0".equals(type)) {
            configure.setType("1");
            configure.setTemplate(templates);
            logger.info("变价 {} => {}", jobs.getName(), fields);
        } else {
            logger.info("还原 {} => {}", jobs.getName(), fields);
        }
        Object[] objects = Arrays.stream(strings).filter(StrUtils::isInteger).toArray(Object[]::new);
        iModuleService.renderBachBySearch(configure, EptPriceTag::getGoodsId, objects);
        iMediaService.branch(configure, null, objects);
    }

    /**
     * @param type 投放/终止
     */
    public void publicize(EptPublicize publicize, String type) {
        if (publicize == null) {
            logger.info("广告任务不存在 {}", type);
            return;
        }

        String name = publicize.getName();

        String size = publicize.getPublicizeSize();
        String[] strings = size.split("\\*");
        int width = Integer.parseInt(strings[0]);
        int height = Integer.parseInt(strings[1]);

        // 设备列表
        Set<String> objects = new HashSet<>(publicize.getObjects().toJavaList(String.class));

        if ("0".equals(type)) {
            List<ObjectMeta> objectMetas = publicize.getMaterials().toJavaList(JSONObject.class).stream().map(t -> iModuleService.objectMeta(t.getString("url"), t.getInteger("second"))).filter(Objects::nonNull).collect(Collectors.toList());
            iEptMediaDeviceService.publicize(name, width, height, objectMetas, publicize.getType(), objects);
            logger.info("广告推送 {}", publicize.getName());
        } else {
            iEptMediaDeviceService.publicize(name, width, height, new ArrayList<>(), publicize.getType(), objects);
            logger.info("广告结束 {}", publicize.getName());
        }
    }
}