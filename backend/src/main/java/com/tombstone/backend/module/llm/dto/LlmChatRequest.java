package com.tombstone.backend.module.llm.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * LLM 聊天请求
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
public class LlmChatRequest {
  
  /**
   * 用户消息
   */
  @NotBlank(message = "消息不能为空")
  private String message;
  
  /**
   * 设计ID（可选）
   */
  private Object designId;
  
  /**
   * 请求ID（可选，不提供则自动生成）
   */
  private String requestId;
}

