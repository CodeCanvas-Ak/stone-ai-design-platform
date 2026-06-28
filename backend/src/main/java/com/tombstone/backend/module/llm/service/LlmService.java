package com.tombstone.backend.module.llm.service;

import com.tombstone.backend.module.llm.dto.LlmChatRequest;
import com.tombstone.backend.module.mcp.dto.McpResponse;
import com.tombstone.backend.module.mcp.dto.ToolCallResponse;

/**
 * LLM 服务接口
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 1.0
 */
public interface LlmService {
  
  /**
   * 处理 LLM 聊天请求，调用大模型并返回工具调用结果
   *
   * @param request LLM 聊天请求
   * @return MCP 格式的响应，包含工具调用结果
   */
  McpResponse chatWithTools(LlmChatRequest request);
  
  /**
   * 调用大模型 chat-completions 接口
   *
   * @param message 用户消息
   * @param designId 设计ID（可选）
   * @return 大模型返回的原始响应
   */
  java.util.Map<String, Object> callChatCompletions(String message, Object designId);
}

