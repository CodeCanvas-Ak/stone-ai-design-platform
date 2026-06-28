package com.tombstone.backend.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tombstone.backend.module.user.entity.PasswordHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 密码历史记录 Mapper
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Mapper
public interface PasswordHistoryMapper extends BaseMapper<PasswordHistory> {

  /**
   * 查询用户最近 N 条密码历史记录（按时间倒序）
   *
   * @param userId 用户ID
   * @param limit  查询数量
   * @return 密码历史记录列表
   */
  @Select("SELECT * FROM password_history WHERE user_id = #{userId} ORDER BY create_time DESC LIMIT #{limit}")
  List<PasswordHistory> selectRecentByUserId(@Param("userId") Long userId, @Param("limit") Integer limit);
}

