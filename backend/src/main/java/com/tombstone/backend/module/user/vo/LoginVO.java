package com.tombstone.backend.module.user.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * 这个类是：
 *
 * @author: song sing
 * @date: 2025/11/19 13:50
 * @version: 1.0
 */

@Data
public class LoginVO {

  /**
   * 使用字符串返回，避免前端 JS 精度丢失
   */
  @JsonSerialize(using = ToStringSerializer.class)
  private Long userId;

  private String account;

  private Integer role;

  /**
   * 用户头像URL
   */
  private String avatarUrl;

  // 登录后的 token（可用 UUID 或 JWT）
  private String token;
}
