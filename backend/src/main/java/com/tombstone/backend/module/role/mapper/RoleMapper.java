package com.tombstone.backend.module.role.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tombstone.backend.module.role.entity.Role;
import org.apache.ibatis.annotations.Mapper;

/**
 * 角色表 Mapper
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Mapper
public interface RoleMapper extends BaseMapper<Role> {
}

