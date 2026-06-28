package com.tombstone.backend.module.admin.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 邀请码生成请求DTO
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
public class InviteCodeGenerateDTO {

  @NotBlank(message = "角色类型不能为空")
  private String roleType;

  @Min(value = 1, message = "有效期至少为1天")
  private int days = 7; // 默认7天
}
