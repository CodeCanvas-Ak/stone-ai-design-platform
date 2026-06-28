package com.tombstone.backend.module.branch.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 分支DTO
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
public class BranchDTO {

  private Long id;

  @NotBlank(message = "分支名称不能为空")
  private String name;

  private String region;

  private String regulation;

  @JsonSerialize(using = ToStringSerializer.class)
  private Long managerId;
}

