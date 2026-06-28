package com.tombstone.backend.module.mcp.dto;

import lombok.Data;
import java.util.Map;

/**
 * MCP 工具调用请求
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
public class ToolCallRequest {
  
  /**
   * 工具名称
   */
  private String name;
  
  /**
   * 工具参数
   */
  private Map<String, Object> arguments;
  
  /**
   * 请求ID
   */
  private String id;
}

