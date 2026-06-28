package com.tombstone.backend.module.message.vo;

import java.time.OffsetDateTime;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import lombok.Data;

/**
 * 消息VO
 */
@Data
public class MessageVO {

  @JsonSerialize(using = ToStringSerializer.class)
  private Long id;

  @JsonSerialize(using = ToStringSerializer.class)
  private Long senderId;

  private String senderName;

  @JsonSerialize(using = ToStringSerializer.class)
  private Long receiverId;

  private String content;

  private String type;

  private String status;

  @JsonSerialize(using = ToStringSerializer.class)
  private Long relatedOrderId;

  private OffsetDateTime createdAt;

  private OffsetDateTime updatedAt;
}