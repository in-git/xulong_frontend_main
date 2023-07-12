package com.vanvov.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.system.domain.SysOperaLog;
import com.vanvov.system.mapper.SysOperaLogMapper;
import com.vanvov.system.service.ISysOperaLogService;
import org.springframework.stereotype.Service;

/**
 * @author vanv
 * @version 1.0
 * @description 操作日志记录业务层处理
 * @date 2023-06-02
 */
@Service
public class SysOperaLogServiceImpl extends ServiceImpl<SysOperaLogMapper, SysOperaLog> implements ISysOperaLogService {

}
