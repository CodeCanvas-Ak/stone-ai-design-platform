package com.tombstone.backend.module.pattern.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 图案更新 DTO
 */
@Data
public class PatternUpdateDTO {

  /**
   * 要更新的图案主键 ID
   */
  @NotNull(message = "图案ID不能为空")
  private Long id;

  /**
   * 名称，可选；不为空则更新
   */
  private String name;

  /**
   * 类别，可选；不为空则更新
   */
  private String category;
}


