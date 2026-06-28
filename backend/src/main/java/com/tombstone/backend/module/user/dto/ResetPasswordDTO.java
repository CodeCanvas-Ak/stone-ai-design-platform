package com.tombstone.backend.module.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 重置密码请求DTO
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
public class ResetPasswordDTO {

  @NotBlank(message = "邮箱不能为空")
  @Email(message = "邮箱格式不正确")
  private String email;

  @NotBlank(message = "验证码不能为空")
  private String code;

  @NotBlank(message = "新密码不能为空")
  private String newPassword;

  @NotBlank(message = "确认密码不能为空")
  private String confirmPassword;
}

