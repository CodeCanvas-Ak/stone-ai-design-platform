package com.tombstone.backend.module.design.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 这个类是：
 *
 * @author: song sing
 * @date: 2025/11/23
 * @version: 1.0
 */

@Data
public class DesignDTO {

  @NotBlank(message = "设计名称不能为空")
  private String name;

  @NotNull(message = "创建者ID不能为空")
  private Long creatorId;

  private String status;

  /**
   * 设计配置 JSON，前端传来的 JSON 字符串
   */
  private String config;

  /**
   * 是否为模板
   */
  private Boolean isTemplate;
}

