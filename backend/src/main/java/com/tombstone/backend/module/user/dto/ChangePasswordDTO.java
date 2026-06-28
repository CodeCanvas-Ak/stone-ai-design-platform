package com.tombstone.backend.module.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 修改密码请求DTO
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
public class ChangePasswordDTO {

  /**
   * 旧密码
   */
  @NotBlank(message = "旧密码不能为空")
  private String oldPassword;

  /**
   * 新密码
   */
  @NotBlank(message = "新密码不能为空")
  private String newPassword;

  /**
   * 确认新密码
   */
  @NotBlank(message = "确认密码不能为空")
  private String confirmPassword;
}

