package com.tombstone.backend.module.message.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 创建消息DTO
 */
@Data
public class CreateMessageDTO {

  @NotNull(message = "接收者ID不能为空")
  private Long receiverId;

  @NotBlank(message = "消息内容不能为空")
  private String content;

  @NotBlank(message = "消息类型不能为空")
  private String type;

  private Long relatedOrderId;
}