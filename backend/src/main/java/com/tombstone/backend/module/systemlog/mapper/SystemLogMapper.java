package com.tombstone.backend.module.systemlog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tombstone.backend.module.systemlog.entity.SystemLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SystemLogMapper extends BaseMapper<SystemLog> {
}
