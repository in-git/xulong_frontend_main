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
    public void execute(JobExecutionContext context) {
        long timestamp = System.currentTimeMillis();
        try {
            doExecute(context);
            doComplete(context, timestamp);
        } catch (Exception e) {
            doComplete(context, timestamp, e);
        }
    }

    /**
     * @return 数据索引
     */
    protected abstract String key();

    /**
     * 读取任务数据
     *
     * @param context 上下文对象
     */
    protected Object getObject(JobExecutionContext context) {
        return context.getJobDetail().getJobDataMap().get(key());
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
    protected abstract void doComplete(JobExecutionContext context, long timestamp, Exception... exceptions);
}
