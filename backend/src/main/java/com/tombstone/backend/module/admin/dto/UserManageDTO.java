package com.tombstone.backend.module.admin.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户管理DTO
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
public class UserManageDTO {

  private Long id;

  @NotBlank(message = "账号不能为空")
  private String account;

  private String password;

  private String email;

  private String phone;

  private String locale;

  private Integer role;
}

