package com.tombstone.backend.module.design.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 设计更新 DTO
 *
 * @author: song sing
 * @date: 2025/11/23
 * @version: 1.0
 */
@Data
public class DesignUpdateDTO {

  /**
   * 要更新的设计主键 ID
   */
  @NotNull(message = "设计ID不能为空")
  private Long id;

  /**
   * 设计名称，可选；如果不为空则更新
   */
  private String name;

  /**
   * 设计状态，可选；如果不为空则更新
   */
  private String status;

  /**
   * 设计配置 JSON，可选；如果不为空则更新
   */
  private String config;

  /**
   * 是否为模板，可选；如果不为空则更新
   */
  private Boolean isTemplate;
}


