package com.tombstone.backend.module.mcp.service;

import com.tombstone.backend.module.mcp.dto.McpRequest;
import com.tombstone.backend.module.mcp.dto.McpResponse;
import com.tombstone.backend.module.mcp.dto.ToolCallRequest;
import com.tombstone.backend.module.mcp.dto.ToolCallResponse;
import java.util.List;
import java.util.Map;

/**
 * MCP 服务接口
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 1.0
 */
public interface McpService {
  
  /**
   * 处理 MCP 请求
   *
   * @param request MCP 请求
   * @return MCP 响应
   */
  McpResponse handleRequest(McpRequest request);
  
  /**
   * 调用工具
   *
   * @param request 工具调用请求
   * @return 工具调用响应
   */
  ToolCallResponse callTool(ToolCallRequest request);
  
  /**
   * 列出所有可用的工具
   *
   * @return 工具列表
   */
  List<Map<String, Object>> listTools();
  
  /**
   * 获取工具定义
   *
   * @param toolName 工具名称
   * @return 工具定义
   */
  Map<String, Object> getToolDefinition(String toolName);
}

