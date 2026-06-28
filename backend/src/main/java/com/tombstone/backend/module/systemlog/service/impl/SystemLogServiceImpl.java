package com.tombstone.backend.module.systemlog.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tombstone.backend.module.systemlog.entity.SystemLog;
import com.tombstone.backend.module.systemlog.mapper.SystemLogMapper;
import com.tombstone.backend.module.systemlog.service.SystemLogService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SystemLogServiceImpl extends ServiceImpl<SystemLogMapper, SystemLog> implements SystemLogService {

    @Async
    @Override
    public void recordLog(String level, String module, String action, String message, String operator) {
        SystemLog log = new SystemLog();
        log.setLevel(level);
        log.setModule(module);
        log.setAction(action);
        log.setMessage(message);
        log.setOperator(operator);
        log.setCreateTime(LocalDateTime.now());
        this.save(log);
    }
}
