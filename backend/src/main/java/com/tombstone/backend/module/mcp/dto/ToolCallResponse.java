package com.tombstone.backend.module.mcp.dto;

import lombok.Data;
import java.util.Map;

/**
 * MCP 工具调用响应
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
public class ToolCallResponse {
  
  /**
   * 工具名称
   */
  private String name;
  
  /**
   * 工具执行结果
   */
  private Object content;
  
  /**
   * 是否执行成功
   */
  private Boolean isError;
  
  /**
   * 错误信息（如果有）
   */
  private String errorMessage;
  
  /**
   * 元数据
   */
  private Map<String, Object> metadata;
}

