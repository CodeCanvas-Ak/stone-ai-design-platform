package com.tombstone.backend.module.pattern.dto;

import lombok.Data;

/**
 * 图案下载 DTO
 */
@Data
public class PatternDownloadDTO {

  /**
   * 图案ID（可选，如果提供则通过ID查询图案的imageUrl）
   */
  private Long id;

  /**
   * 资源URL（可选，如果提供则直接使用该URL下载）
   */
  private String resourceUrl;
}

