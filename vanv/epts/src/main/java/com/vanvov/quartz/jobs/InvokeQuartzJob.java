package com.vanvov.quartz.jobs;

import cn.hutool.core.exceptions.ExceptionUtil;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.constant.ScheduleConstants;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.modules.jobs.domain.EptJobs;
import com.vanvov.modules.publicize.domain.EptPublicize;
import com.vanvov.quartz.domain.SysJob;
import com.vanvov.quartz.domain.SysJobLog;
import com.vanvov.quartz.service.ISysJobLogService;
import com.vanvov.quartz.task.QuartzJobs;
import com.vanvov.quartz.util.JobInvokeUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.quartz.JobExecutionContext;
import org.quartz.JobKey;

import java.util.Date;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/6/5
 */
@Slf4j
public class InvokeQuartzJob extends AbstractQuartzJob {
    @Override
    protected String key() {
        return ScheduleConstants.TASK_PROPERTIES;
    }

    @Override
    protected void doExecute(JobExecutionContext context) throws Exception {
        Object o = getObject(context);
        if (o == null) {
            log.warn("未设置任务参数 {}", context);
            return;
        }
        // 解析待执行的方法
        if (o instanceof SysJob) {
            JobInvokeUtil.invokeMethod((SysJob) o);
            return;
        }
        // 计划任务
        if (o instanceof EptJobs) {
            String[] strings = context.getJobDetail().getKey().getName().split("_");
            ((QuartzJobs) SpringUtils.getBean("quartzJobs")).execute(((EptJobs) o).getId(), strings[strings.length - 1]);
            return;
        }
        // 广告推送
        if (o instanceof EptPublicize) {
            String[] strings = context.getJobDetail().getKey().getName().split("_");
            ((QuartzJobs) SpringUtils.getBean("quartzJobs")).publicize((EptPublicize) o, strings[strings.length - 1]);
        }
    }

    @Override
    protected void doComplete(JobExecutionContext context, long timestamp, Exception... exceptions) {
        Object o = getObject(context);
        if (o == null) return;
        // 解析待执行的方法
        if (o instanceof SysJob) {
            if (!"SYSTEM".equals(((SysJob) o).getJobGroup())) { //系统级别的频繁任务不记录数据库日志
                SysJobLog sysJobLog = new SysJobLog();
                sysJobLog.setJobName(((SysJob) o).getJobName());
                sysJobLog.setJobGroup(((SysJob) o).getJobGroup());
                sysJobLog.setInvokeTarget(((SysJob) o).getInvokeTarget());
                sysJobLog.setStartTime(new Date(timestamp));
                sysJobLog.setStopTime(new Date());
                long runMs = sysJobLog.getStopTime().getTime() - sysJobLog.getStartTime().getTime();
                sysJobLog.setJobMessage(sysJobLog.getJobName() + " 耗时：" + runMs + "ms");

                sysJobLog.setStatus(exceptions == null ? Constants.SUCCESS : Constants.FAIL);
                if (exceptions != null && exceptions.length > 0) {
                    log.error("InvokeQuartz =>", exceptions[0]);
                    sysJobLog.setExceptionInfo(StringUtils.substring(ExceptionUtil.stacktraceToString(exceptions[0]), 0, 2000));
                }
                // 写入数据库中
                SpringUtils.getBean(ISysJobLogService.class).save(sysJobLog);
            }
            return;
        }
        if (o instanceof EptJobs) {
            JobKey jobKey = context.getTrigger().getJobKey();
            SysJobLog sysJobLog = new SysJobLog();
            sysJobLog.setJobName(jobKey.getName());
            sysJobLog.setJobGroup(jobKey.getGroup());
            sysJobLog.setInvokeTarget("quartzJob_" + ((EptJobs) o).getId());
            sysJobLog.setStartTime(new Date(timestamp));
            sysJobLog.setStopTime(new Date());

            long runMs = sysJobLog.getStopTime().getTime() - sysJobLog.getStartTime().getTime();
            sysJobLog.setJobMessage(sysJobLog.getJobName() + " 耗时：" + runMs + "ms");

            sysJobLog.setStatus(exceptions == null ? Constants.SUCCESS : Constants.FAIL);
            if (exceptions != null && exceptions.length > 0) {
                sysJobLog.setExceptionInfo(StringUtils.substring(ExceptionUtil.stacktraceToString(exceptions[0]), 0, 2000));
            }
            // 写入数据库中
            SpringUtils.getBean(ISysJobLogService.class).save(sysJobLog);
        }
    }
}