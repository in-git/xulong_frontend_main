package com.vanvov.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.system.domain.SysLoginLog;
import com.vanvov.system.mapper.SysLoginLogMapper;
import com.vanvov.system.service.ISysLoginLogService;
import org.springframework.stereotype.Service;

/**
 * @author vanv
 * @version 1.0
 * @description 系统访问记录业务层处理
 * @date 2023-06-02
 */
@Service
public class SysLoginLogServiceImpl extends ServiceImpl<SysLoginLogMapper, SysLoginLog> implements ISysLoginLogService {
}
