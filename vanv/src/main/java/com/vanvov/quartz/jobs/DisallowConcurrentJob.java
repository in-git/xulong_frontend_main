package com.vanvov.quartz.jobs;

import org.quartz.DisallowConcurrentExecution;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/6/5
 */
@DisallowConcurrentExecution
public class DisallowConcurrentJob extends InvokeQuartzJob {
}