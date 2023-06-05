package com.vanvov.quartz.jobs;

import org.quartz.Job;
import org.quartz.JobExecutionContext;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/6/5
 */
public abstract class AbstractQuartzJob implements Job {
    @Override
    public void execute(JobExecutionContext jobExecutionContext) {
        long timestamp = System.currentTimeMillis();
        try {
            doExecute(jobExecutionContext);
            complete(jobExecutionContext, timestamp);
        } catch (Exception e) {
            complete(jobExecutionContext, timestamp, e);
        }
    }

    /**
     * 执行任务
     *
     * @param context 上下文对象
     */
    protected abstract void doExecute(JobExecutionContext context) throws Exception;

    /**
     * 任务执行完成
     *
     * @param context    上下文对象
     * @param timestamp  时间戳
     * @param exceptions 异常
     */
    protected abstract void complete(JobExecutionContext context, long timestamp, Exception... exceptions);
}
