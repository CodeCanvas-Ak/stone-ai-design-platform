package com.tombstone.backend.module.chat.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 聊天请求DTO
 *
 * @author: song sing
 * @date: 2026/1/6
 * @version: 1.0
 */
@Data
public class ChatRequestDTO {

  @NotBlank(message = "消息内容不能为空")
  private String text;
}

