package com.vanvov.quartz.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.quartz.domain.SysJobLog;
import com.vanvov.quartz.mapper.SysJobLogMapper;
import com.vanvov.quartz.service.ISysJobLogService;
import org.springframework.stereotype.Service;

/**
 * 定时任务调度日志信息 服务层
 *
 * @author vanv
 */
@Service
public class SysJobLogServiceImpl extends ServiceImpl<SysJobLogMapper, SysJobLog> implements ISysJobLogService {

}
