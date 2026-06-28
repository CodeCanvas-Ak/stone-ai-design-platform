package com.tombstone.backend.module.pattern.dto;

import lombok.Data;

/**
 * 图案创建 DTO
 */
@Data
public class PatternCreateDTO {

  /**
   * 名称
   */
  private String name;

  /**
   * 类别
   */
  private String category;

  /**
   * 上传者 ID（一般是当前登录用户）
   */
  private Long createdBy;
}
