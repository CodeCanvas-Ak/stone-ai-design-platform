package com.tombstone.backend.module.pattern.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import java.time.OffsetDateTime;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 图案返回 VO
 */
@Data
public class PatternVO {

  @JsonSerialize(using = ToStringSerializer.class)
  private Long id;

  private String name;

  private String category;

  private String imageUrl;

  private Long createdBy;

   private OffsetDateTime createTime;
}
