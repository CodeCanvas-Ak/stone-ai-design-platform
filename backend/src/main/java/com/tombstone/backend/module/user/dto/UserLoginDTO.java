package com.tombstone.backend.module.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 这个类是：
 *
 * @author: song sing
 * @date: 2025/11/19 13:48
 * @version: 1.0
 */

@Data
public class UserLoginDTO {

  @NotBlank(message = "账号不能为空")
  private String account;

  @NotBlank(message = "密码不能为空")
  private String password;
}
