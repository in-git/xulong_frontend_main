package com.vanvov.quartz.jobs;

import lombok.extern.slf4j.Slf4j;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.JobExecutionContext;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 自定义执行
 * @date 2023/6/5
 */
@Slf4j
@DisallowConcurrentExecution
public final class CustomQuartzJob extends AbstractQuartzJob {
    @Override
    protected void doExecute(JobExecutionContext context) {

    }

    @Override
    protected void complete(JobExecutionContext context, long timestamp, Exception... exceptions) {

    }
}
