package com.tombstone.backend.module.mcp.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * MCP 请求对象
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class McpRequest {
  
  /**
   * MCP 协议版本
   */
  private String version;
  
  /**
   * 请求方法/工具名称
   */
  private String method;
  
  /**
   * 请求参数
   */
  private Object params;
  
  /**
   * 请求ID（用于匹配请求和响应）
   */
  private String id;
  
  /**
   * 请求类型（tool_call, resource_read 等）
   */
  private String type;
}

