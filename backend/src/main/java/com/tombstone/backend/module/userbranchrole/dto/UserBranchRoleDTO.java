package com.tombstone.backend.module.userbranchrole.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 用户分支角色关联DTO
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
public class UserBranchRoleDTO {

  @NotNull(message = "用户ID不能为空")
  @JsonSerialize(using = ToStringSerializer.class)
  private Long userId;

  @NotNull(message = "分支ID不能为空")
  @JsonSerialize(using = ToStringSerializer.class)
  private Long branchId;

  @NotNull(message = "角色ID不能为空")
  private Integer roleId;
}

