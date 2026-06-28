package com.tombstone.backend.module.mcp.service.impl;

import com.tombstone.backend.module.llm.dto.LlmChatRequest;
import com.tombstone.backend.module.llm.service.LlmService;
import com.tombstone.backend.module.mcp.dto.McpRequest;
import com.tombstone.backend.module.mcp.dto.McpResponse;
import com.tombstone.backend.module.mcp.dto.ToolCallRequest;
import com.tombstone.backend.module.mcp.dto.ToolCallResponse;
import com.tombstone.backend.module.mcp.service.McpService;
import com.tombstone.backend.module.mcp.tool.McpTool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * MCP 服务实现类
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Slf4j
@Service
public class McpServiceImpl implements McpService {

  private static final String MCP_VERSION = "2024-11-05";

  /**
   * 注入所有实现了 McpTool 接口的工具
   */
  private final List<McpTool> tools;

  /**
   * LLM 服务（用于处理 model/chat 请求）
   * 使用 @Lazy 解决循环依赖问题
   */
  private final LlmService llmService;

  /**
   * 构造函数注入，使用 @Lazy 解决循环依赖
   */
  public McpServiceImpl(List<McpTool> tools, @Lazy LlmService llmService) {
    this.tools = tools;
    this.llmService = llmService;
  }

  /**
   * 工具名称到工具实例的映射
   */
  private Map<String, McpTool> toolMap;

  @Override
  public McpResponse handleRequest(McpRequest request) {
    log.info("处理 MCP 请求: method={}, id={}", request.getMethod(), request.getId());

    McpResponse response = new McpResponse();
    response.setVersion(MCP_VERSION);
    response.setId(request.getId());

    try {
      String method = request.getMethod();
      Object params = request.getParams();

      switch (method) {
        case "tools/list":
          response.setResult(listTools());
          break;
        case "tools/call":
          if (params instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> paramsMap = (Map<String, Object>) params;
            String toolName = (String) paramsMap.get("name");
            @SuppressWarnings("unchecked")
            Map<String, Object> arguments = (Map<String, Object>) paramsMap.get("arguments");
            String requestId = request.getId();

            ToolCallRequest toolRequest = new ToolCallRequest();
            toolRequest.setName(toolName);
            toolRequest.setArguments(arguments != null ? arguments : new HashMap<>());
            toolRequest.setId(requestId);

            ToolCallResponse toolResponse = callTool(toolRequest);
            response.setResult(toolResponse);
          }
          break;
        case "model/chat":
          if (params instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> paramsMap = (Map<String, Object>) params;
            String message = (String) paramsMap.get("message");
            // designId 固定为 1，大模型没有训练 designId
            Long designId = 1L;
            
            LlmChatRequest llmRequest = new LlmChatRequest();
            llmRequest.setMessage(message);
            llmRequest.setDesignId(designId);
            llmRequest.setRequestId(request.getId());
            
            // 调用 LLM 服务处理聊天请求
            McpResponse llmResponse = llmService.chatWithTools(llmRequest);
            // 合并响应信息（保持 requestId 一致）
            response.setVersion(llmResponse.getVersion());
            response.setId(llmResponse.getId());
            response.setResult(llmResponse.getResult());
            response.setError(llmResponse.getError());
            response.setType(llmResponse.getType());
          }
          break;
        default:
          McpResponse.McpError error = new McpResponse.McpError();
          error.setCode(-32601);
          error.setMessage("Method not found: " + method);
          response.setError(error);
      }
    } catch (Exception e) {
      log.error("处理 MCP 请求失败", e);
      McpResponse.McpError error = new McpResponse.McpError();
      error.setCode(-32603);
      error.setMessage("Internal error: " + e.getMessage());
      response.setError(error);
    }

    return response;
  }

  @Override
  public ToolCallResponse callTool(ToolCallRequest request) {
    log.info("调用工具: name={}, id={}", request.getName(), request.getId());

    ToolCallResponse response = new ToolCallResponse();
    response.setName(request.getName());

    try {
      // 获取工具实例
      McpTool tool = getToolMap().get(request.getName());

      if (tool == null) {
        response.setIsError(true);
        response.setErrorMessage("Unknown tool: " + request.getName());
        response.setContent(Map.of("error", "Unknown tool: " + request.getName()));
        return response;
      }

      // 执行工具
      Map<String, Object> result = tool.execute(request.getArguments());
      response.setContent(result);
      response.setIsError(false);

    } catch (Exception e) {
      log.error("工具调用失败: name={}", request.getName(), e);
      response.setIsError(true);
      response.setErrorMessage(e.getMessage());
      response.setContent(Map.of("error", e.getMessage()));
    }

    return response;
  }

  /**
   * 获取工具映射表（延迟初始化）
   */
  private Map<String, McpTool> getToolMap() {
    if (toolMap == null) {
      toolMap = tools.stream()
          .filter(tool -> tool.getName() != null)
          .collect(Collectors.toMap(McpTool::getName, tool -> tool));
    }
    return toolMap;
  }

  @Override
  public List<Map<String, Object>> listTools() {
    return tools.stream()
        .map(this::createToolDefinition)
        .collect(Collectors.toList());
  }

  @Override
  public Map<String, Object> getToolDefinition(String toolName) {
    McpTool tool = getToolMap().get(toolName);
    if (tool == null) {
      return Map.of("error", "Tool not found: " + toolName);
    }
    return createToolDefinition(tool);
  }

  /**
   * 根据工具实例创建工具定义
   */
  private Map<String, Object> createToolDefinition(McpTool tool) {
    Map<String, Object> toolDef = new HashMap<>();
    toolDef.put("name", tool.getName());
    toolDef.put("description", tool.getDescription());
    toolDef.put("inputSchema", tool.getInputSchema());
    return toolDef;
  }

}

