package com.tombstone.backend.module.mcp.controller;

import com.tombstone.backend.common.response.ApiResponse;
import com.tombstone.backend.module.mcp.dto.McpRequest;
import com.tombstone.backend.module.mcp.dto.McpResponse;
import com.tombstone.backend.module.mcp.dto.ToolCallRequest;
import com.tombstone.backend.module.mcp.dto.ToolCallResponse;
import com.tombstone.backend.module.mcp.service.McpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * MCP 控制器
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 1.0
 */
@RestController
@RequestMapping("/tombstone/api/mcp")
@RequiredArgsConstructor
public class McpController {
  
  private final McpService mcpService;
  
  /**
   * 处理 MCP 请求
   * POST /tombstone/api/mcp/request
   */
  @PostMapping("/request")
  public ApiResponse<McpResponse> handleRequest(@Valid @RequestBody McpRequest request) {
    McpResponse response = mcpService.handleRequest(request);
    return ApiResponse.success(response);
  }
  
  /**
   * 列出所有可用工具
   * GET /tombstone/api/mcp/tools/list
   */
  @GetMapping("/tools/list")
  public ApiResponse<List<Map<String, Object>>> listTools() {
    List<Map<String, Object>> tools = mcpService.listTools();
    return ApiResponse.success(tools);
  }
  
  /**
   * 获取工具定义
   * GET /tombstone/api/mcp/tools/{toolName}
   */
  @GetMapping("/tools/{toolName}")
  public ApiResponse<Map<String, Object>> getToolDefinition(@PathVariable String toolName) {
    Map<String, Object> definition = mcpService.getToolDefinition(toolName);
    return ApiResponse.success(definition);
  }
  
  /**
   * MCP 健康检查
   * GET /tombstone/api/mcp/health
   */
  @GetMapping("/health")
  public ApiResponse<Map<String, Object>> health() {
    return ApiResponse.success(Map.of(
        "status", "ok",
        "version", "2024-11-05",
        "service", "MCP Service"
    ));
  }
}

