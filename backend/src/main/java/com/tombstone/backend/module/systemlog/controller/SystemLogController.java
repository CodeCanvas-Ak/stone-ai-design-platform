package com.tombstone.backend.module.systemlog.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tombstone.backend.common.response.ApiResponse;
import com.tombstone.backend.module.systemlog.entity.SystemLog;
import com.tombstone.backend.module.systemlog.service.SystemLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tombstone/api/admin/system-logs")
@RequiredArgsConstructor
public class SystemLogController {

    private final SystemLogService systemLogService;

    @GetMapping
    public ApiResponse<List<SystemLog>> getLogs() {
        // Return latest 100 logs by default
        return ApiResponse.success(systemLogService.list(
            new LambdaQueryWrapper<SystemLog>()
                .orderByDesc(SystemLog::getCreateTime)
                .last("LIMIT 100")
        ));
    }

    @DeleteMapping
    public ApiResponse<Void> clearLogs() {
        systemLogService.remove(null);
        return ApiResponse.success(null);
    }
}
