package com.tombstone.backend.module.systemlog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("system_logs")
public class SystemLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String level;
    private String module;
    private String action;
    private String message;
    private String operator;
    private LocalDateTime createTime;
}
