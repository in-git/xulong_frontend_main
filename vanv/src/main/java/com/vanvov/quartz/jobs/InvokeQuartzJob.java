package com.vanvov.quartz.jobs;

import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.util.StrUtil;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.constant.ScheduleConstants;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.quartz.domain.SysJob;
import com.vanvov.quartz.domain.SysJobLog;
import com.vanvov.quartz.service.ISysJobLogService;
import com.vanvov.quartz.util.JobInvokeUtil;
import org.quartz.JobExecutionContext;

import java.util.Date;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/6/5
 */
public class InvokeQuartzJob extends AbstractQuartzJob {
    @Override
    protected void doExecute(JobExecutionContext context) throws Exception {
        Object o = context.getJobDetail().getJobDataMap().get(ScheduleConstants.TASK_PROPERTIES);
        if (o == null) return;
        // 解析待执行的方法
        if (o instanceof SysJob) JobInvokeUtil.invokeMethod((SysJob) o);
    }

    @Override
    protected void complete(JobExecutionContext context, long timestamp, Exception... exceptions) {
        Object o = context.getJobDetail().getJobDataMap().get(ScheduleConstants.TASK_PROPERTIES);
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
                    sysJobLog.setExceptionInfo(StrUtil.sub(ExceptionUtil.stacktraceToString(exceptions[0]), 0, 2000));
                }
                // 写入数据库当中
                SpringUtils.getBean(ISysJobLogService.class).addJobLog(sysJobLog);
            }
        }
    }
}