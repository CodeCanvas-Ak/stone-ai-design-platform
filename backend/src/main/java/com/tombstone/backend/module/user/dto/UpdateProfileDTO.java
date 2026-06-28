package com.tombstone.backend.module.user.dto;

import jakarta.validation.constraints.Email;
import lombok.Data;

/**
 * 更新个人信息DTO
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
public class UpdateProfileDTO {

  @Email(message = "邮箱格式不正确")
  private String email;

  private String phone;

  private String locale;

  /**
   * 用户头像URL
   * 前端上传图片后从对象存储获取的URL
   */
  private String avatarUrl;
}

