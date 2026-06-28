package com.tombstone.backend.module.mcp.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * MCP 响应对象
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class McpResponse {
  
  /**
   * MCP 协议版本
   */
  private String version;
  
  /**
   * 请求ID（与请求中的ID对应）
   */
  private String id;
  
  /**
   * 响应结果
   */
  private Object result;
  
  /**
   * 错误信息
   */
  private McpError error;
  
  /**
   * 响应类型
   */
  private String type;
  
  @Data
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public static class McpError {
    private Integer code;
    private String message;
    private Object data;
  }
}

