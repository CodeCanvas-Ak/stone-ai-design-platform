package com.tombstone.backend.module.user.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 审批请求DTO
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
public class ApprovalRequestDTO {

  @NotNull(message = "ID不能为空")
  private Long id;

  @NotNull(message = "审批结果不能为空")
  private Boolean approved;
}

