package com.tombstone.backend.module.mcp.tool;

import java.util.Map;

/**
 * MCP 工具接口
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 1.0
 */
public interface McpTool {
  
  /**
   * 获取工具名称
   *
   * @return 工具名称
   */
  String getName();
  
  /**
   * 获取工具描述
   *
   * @return 工具描述
   */
  String getDescription();
  
  /**
   * 获取工具输入模式定义
   *
   * @return 输入模式定义
   */
  Map<String, Object> getInputSchema();
  
  /**
   * 执行工具
   *
   * @param arguments 工具参数
   * @return 执行结果
   */
  Map<String, Object> execute(Map<String, Object> arguments);
}

