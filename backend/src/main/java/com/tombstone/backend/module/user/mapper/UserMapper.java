package com.tombstone.backend.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tombstone.backend.module.user.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 这个类是：
 *
 * @author: song sing
 * @date: 2025/11/19 14:00
 * @version: 1.0
 */

@Mapper
public interface UserMapper extends BaseMapper<User> {
  // 一般登录用 BaseMapper 自带的查询就够了，不用额外写 SQL
}
