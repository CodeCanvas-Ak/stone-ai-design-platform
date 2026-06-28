package com.tombstone.backend.module.user.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * 用户信息VO
 */
@Data
public class UserVO {

  @JsonSerialize(using = ToStringSerializer.class)
  private Long id;

  private String account;

  private Integer role;

  private String email;

  private String phone;

  /**
   * 用户头像URL
   */
  private String avatarUrl;
}
