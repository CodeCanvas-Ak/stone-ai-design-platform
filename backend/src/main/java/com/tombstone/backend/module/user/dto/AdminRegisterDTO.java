package com.tombstone.backend.module.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理员注册请求DTO
 * 通过邮箱验证码注册，需要超级用户生成的邀请码（roleType="admin"）
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
public class AdminRegisterDTO {

  @NotBlank(message = "账号不能为空")
  @Size(min = 4, max = 20, message = "账号长度为4-20")
  private String account;

  @NotBlank(message = "密码不能为空")
  private String password;

  @NotBlank(message = "确认密码不能为空")
  private String confirmPassword;

  @NotBlank(message = "邮箱不能为空")
  @Email(message = "邮箱格式不正确")
  private String email;

  @NotBlank(message = "邮箱验证码不能为空")
  private String emailCode;

  @NotBlank(message = "管理员邀请码不能为空")
  private String qualificationCode; // 实际是邀请码，保持字段名兼容
}

