package com.tombstone.backend.module.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 销售员注册请求DTO
 * 需要绑定至少一个陵园
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
public class SalespersonRegisterDTO {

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

  @NotBlank(message = "邀请码不能为空")
  private String inviteCode;

  @NotNull(message = "陵园ID不能为空")
  private Long branchId;
}

