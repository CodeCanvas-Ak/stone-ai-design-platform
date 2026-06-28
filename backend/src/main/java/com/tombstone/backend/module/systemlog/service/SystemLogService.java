package com.tombstone.backend.module.systemlog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tombstone.backend.module.systemlog.entity.SystemLog;

public interface SystemLogService extends IService<SystemLog> {
    void recordLog(String level, String module, String action, String message, String operator);
}
