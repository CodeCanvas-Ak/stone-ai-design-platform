package com.tombstone.backend.module.llm.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tombstone.backend.config.ApiProperties;
import com.tombstone.backend.module.llm.dto.LlmChatRequest;
import com.tombstone.backend.module.llm.service.LlmService;
import com.tombstone.backend.module.mcp.dto.McpResponse;
import com.tombstone.backend.module.mcp.dto.ToolCallRequest;
import com.tombstone.backend.module.mcp.dto.ToolCallResponse;
import com.tombstone.backend.module.mcp.service.McpService;
import com.tombstone.backend.module.mcp.tool.McpTool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

/**
 * LLM 服务实现类
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Slf4j
@Service
public class LlmServiceImpl implements LlmService {

  private static final String MCP_VERSION = "2024-11-05";

  private final RestTemplate restTemplate;

  private final ApiProperties apiProperties;

  private final ObjectMapper objectMapper;

  /**
   * 使用 @Lazy 解决循环依赖问题
   */
  private final McpService mcpService;

  /**
   * 注入所有实现了 McpTool 接口的工具
   */
  private final List<McpTool> tools;

  /**
   * 构造函数注入，使用 @Lazy 解决循环依赖
   */
  public LlmServiceImpl(
      RestTemplate restTemplate,
      ApiProperties apiProperties,
      ObjectMapper objectMapper,
      @Lazy McpService mcpService,
      List<McpTool> tools) {
    this.restTemplate = restTemplate;
    this.apiProperties = apiProperties;
    this.objectMapper = objectMapper;
    this.mcpService = mcpService;
    this.tools = tools;
  }

  @Override
  public McpResponse chatWithTools(LlmChatRequest request) {
    log.info("处理 LLM 聊天请求: message={}, requestId={}", 
        request.getMessage(), request.getRequestId());

    McpResponse response = new McpResponse();
    response.setVersion(MCP_VERSION);
    response.setId(request.getRequestId() != null ? request.getRequestId() : "llm-" + System.currentTimeMillis());

    try {
      String message = request.getMessage();
      // designId 固定为 1，大模型没有训练 designId
      Long designId = 1L;
      
      if (message == null || message.isBlank()) {
        throw new IllegalArgumentException("message 不能为空");
      }

      // 调用大模型
      Map<String, Object> llmResponse = callChatCompletions(message, designId);
      Map<String, Object> parsedResponse = extractToolCallFromConversations(llmResponse);
      
      if (parsedResponse == null) {
        McpResponse.McpError error = new McpResponse.McpError();
        error.setCode(-32603);
        error.setMessage("大模型未返回有效内容");
        response.setError(error);
        return response;
      }

      String toolName = (String) parsedResponse.get("tool_calls");
      if (toolName != null && !toolName.isBlank()) {
        // 提取工具名称，移除 tool_calls 字段
        Map<String, Object> arguments = new HashMap<>(parsedResponse);
        arguments.remove("tool_calls");
        
        // designId 固定为 1，添加到参数中
          arguments.put("designId", designId);

        ToolCallRequest toolRequest = new ToolCallRequest();
        toolRequest.setName(toolName);
        toolRequest.setArguments(arguments);
        toolRequest.setId(request.getRequestId());

        ToolCallResponse toolResponse = mcpService.callTool(toolRequest);

        // 构建符合要求的响应格式
        response.setResult(toolResponse);
      } else {
        // 否则直接返回模型文本
        Map<String, Object> result = new HashMap<>();
        result.put("message", parsedResponse.get("message"));
        result.put("rawResponse", llmResponse);
        response.setResult(result);
      }

    } catch (Exception e) {
      log.error("处理 LLM 聊天请求失败", e);
      McpResponse.McpError error = new McpResponse.McpError();
      error.setCode(-32603);
      error.setMessage("Internal error: " + e.getMessage());
      response.setError(error);
    }

    return response;
  }

  @Override
  @SuppressWarnings("unchecked")
  public Map<String, Object> callChatCompletions(String message, Object designId) {
    Map<String, Object> payload = buildOpenAiPayload(message, designId);
    String url = apiProperties.getBaseUrl() + apiProperties.getChatPath();
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);

    HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);
    return restTemplate.postForObject(url, entity, Map.class);
  }

  /**
   * 构造 OpenAI 格式的请求负载
   * 直接传递自然语言给大模型，不包含 designId（designId 固定为 1，在后续步骤中添加）
   * @param message 用户消息
   * @param designId 设计ID（固定为 1，此参数不会被使用，仅保持方法签名一致性）
   */
  private Map<String, Object> buildOpenAiPayload(String message, Object designId) {
    Map<String, Object> payload = new HashMap<>();
    payload.put("model", apiProperties.getModel());

    // 构建用户消息：直接使用自然语言，不包含 designId
    List<Map<String, Object>> messages = new ArrayList<>();
    messages.add(Map.of("role", "user", "content", message));
    payload.put("messages", messages);

    // 可选：如果需要工具定义来帮助大模型理解，可以保留
    // 但如果大模型已经训练好了，也可以不传
    // payload.put("tools", buildOpenAiTools());
    // payload.put("tool_choice", "auto");
    
    return payload;
  }

  /**
   * 将本地工具转换成 OpenAI tools 数组
   */
  private List<Map<String, Object>> buildOpenAiTools() {
    return tools.stream()
        .filter(tool -> tool.getName() != null)
        .map(tool -> {
          Map<String, Object> function = new HashMap<>();
          function.put("name", tool.getName());
          function.put("description", tool.getDescription());
          function.put("parameters", tool.getInputSchema());

          Map<String, Object> toolMap = new HashMap<>();
          toolMap.put("type", "function");
          toolMap.put("function", function);
          return toolMap;
        })
        .collect(Collectors.toList());
  }

  /**
   * 从大模型响应中提取工具调用信息
   * 支持两种格式：
   * 1) OpenAI 兼容格式：
   * {
   *   "choices": [
   *     {
   *       "message": {
   *         "content": "\n{\"tool_calls\":\"zoom_image\",\"scaleFactor\":1.3}",
   *         "tool_calls": null
   *       }
   *     }
   *   ]
   * }
   *
   * 2) conversations 自定义格式（旧兼容）：
   * {
   *   "conversations": [
   *     {"from": "human", "value": "文本变大"},
   *     {"from": "gpt",   "value": "{\"tool_calls\":\"increase_font_size\",\"increment\": 10}"}
   *   ]
   * }
   */
  @SuppressWarnings("unchecked")
  private Map<String, Object> extractToolCallFromConversations(Map<String, Object> llmResponse) {
    if (llmResponse == null) {
      return null;
    }
    
    log.debug("大模型响应: {}", llmResponse);

    // 情况 0: 如果响应本身就是工具调用对象（没有包装在 choices 或 conversations 中）
    // 例如: {"tool_calls": "scale_overlay", "overlayId": "overlay1", "scaleX": 1.2, "scaleY": 1.2}
    if (llmResponse.containsKey("tool_calls")) {
      Object toolCallsObj = llmResponse.get("tool_calls");
      if (toolCallsObj != null) {
        // 直接返回，因为响应本身就是工具调用格式
        return llmResponse;
      }
    }

    // 优先解析 OpenAI 兼容格式 (choices[0].message.content)
    Object choicesObj = llmResponse.get("choices");
    if (choicesObj instanceof List && !((List<?>) choicesObj).isEmpty()) {
      Map<String, Object> firstChoice = (Map<String, Object>) ((List<?>) choicesObj).get(0);
      Map<String, Object> message = (Map<String, Object>) firstChoice.get("message");
      if (message != null) {
        // 1) 如果 tool_calls 是 List（标准 OpenAI function 调用）
        Object messageToolCallsObj = message.get("tool_calls");
        if (messageToolCallsObj instanceof List && !((List<?>) messageToolCallsObj).isEmpty()) {
          Map<String, Object> firstToolCall = (Map<String, Object>) ((List<?>) messageToolCallsObj).get(0);
          Map<String, Object> function = (Map<String, Object>) firstToolCall.get("function");
          String toolName = function != null ? (String) function.get("name") : null;
          String argumentsJson = function != null ? (String) function.get("arguments") : null;

          Map<String, Object> arguments = parseArguments(argumentsJson);
          Map<String, Object> result = new HashMap<>(arguments);
          result.put("tool_calls", toolName);
          return result;
        }

        // 2) 如果 tool_calls 为空，但 content 中包含 JSON（可能是字符串或对象）
        Object contentObj = message.get("content");
        if (contentObj instanceof String) {
          // 情况 A: content 是转义的 JSON 字符串，例如: "{\"tool_calls\":\"zoom_image\"}"
          String contentStr = ((String) contentObj).trim();
          Map<String, Object> parsed = tryParseToolCallJson(contentStr);
          if (parsed != null) {
            return parsed;
          }
          // 如果 content 不是 JSON，但有纯文本，返回 message 文本
          Map<String, Object> result = new HashMap<>();
          result.put("message", contentStr);
          return result;
        } else if (contentObj instanceof Map) {
          // 情况 B: content 已经是解析好的 JSON 对象（没有转义字符）
          // 例如: {"tool_calls": "zoom_image", "scaleFactor": 1.3}
          @SuppressWarnings("unchecked")
          Map<String, Object> contentMap = (Map<String, Object>) contentObj;
          // 检查是否包含 tool_calls 字段
          Object contentToolCallsObj = contentMap.get("tool_calls");
          if (contentToolCallsObj != null) {
            // 直接返回，因为已经是 Map 格式
            return contentMap;
          }
          // 如果没有 tool_calls，尝试作为普通消息处理
          Map<String, Object> result = new HashMap<>();
          result.put("message", contentMap.toString());
          return result;
        }
      }
    }

    // 兼容 conversations 格式
    Object conversationsObj = llmResponse.get("conversations");
    if (conversationsObj instanceof List) {
      List<Map<String, Object>> conversations = (List<Map<String, Object>>) conversationsObj;
      
      // 找到最后一个 gpt 的回复
      for (int i = conversations.size() - 1; i >= 0; i--) {
        Map<String, Object> conv = conversations.get(i);
        String from = (String) conv.get("from");
        if ("gpt".equals(from)) {
          Object valueObj = conv.get("value");
          
          // value 可能是字符串、Map 对象或其他类型
          if (valueObj instanceof Map) {
            // 情况 A: value 已经是解析好的 JSON 对象（没有转义字符）
            @SuppressWarnings("unchecked")
            Map<String, Object> valueMap = (Map<String, Object>) valueObj;
            // 检查是否包含 tool_calls 字段
            if (valueMap.containsKey("tool_calls")) {
              return valueMap;
            }
            // 如果没有 tool_calls，作为普通消息返回
            Map<String, Object> result = new HashMap<>();
            result.put("message", valueMap.toString());
            return result;
          } else if (valueObj instanceof String) {
            // 情况 B: value 是转义的 JSON 字符串
            String value = (String) valueObj;
            if (!value.isBlank()) {
            try {
              Map<String, Object> toolCallInfo = tryParseToolCallJson(value);
              if (toolCallInfo != null) {
                return toolCallInfo;
              }
              // 如果没有工具调用，返回消息内容
              Map<String, Object> result = new HashMap<>();
              result.put("message", value);
              return result;
            } catch (Exception e) {
              log.warn("解析 GPT 返回的 value 失败，value={}", value, e);
              // 如果解析失败，尝试将整个 value 作为 JSON 解析
              try {
                // 可能是纯 JSON 对象字符串，直接解析
                if (value.trim().startsWith("{")) {
                  Map<String, Object> parsed = objectMapper.readValue(value, new TypeReference<Map<String, Object>>() {});
                  if (parsed.containsKey("tool_calls")) {
                    return parsed;
                  }
                }
              } catch (Exception ex) {
                log.debug("二次解析也失败", ex);
              }
              
              // 如果解析失败，将 value 作为普通消息返回
                Map<String, Object> result = new HashMap<>();
                result.put("message", value);
                return result;
              }
            }
          } else if (valueObj != null) {
            // 情况 C: value 是其他类型，转换为字符串处理
            String value = valueObj.toString();
            if (!value.isBlank()) {
              Map<String, Object> result = new HashMap<>();
              result.put("message", value);
              return result;
            }
          }
        }
      }
    }
    
    log.warn("无法从大模型响应中提取有效信息: {}", llmResponse);
    return null;
  }

  /**
   * 尝试解析 content/value 字符串中的工具调用 JSON
   * 示例: "{\"tool_calls\":\"zoom_image\",\"scaleFactor\":1.3}"
   */
  private Map<String, Object> tryParseToolCallJson(String value) {
    try {
      // 仅当以 { 开头时尝试解析
      if (value.startsWith("{")) {
        Map<String, Object> toolCallInfo = objectMapper.readValue(value, new TypeReference<Map<String, Object>>() {});
        String toolCalls = (String) toolCallInfo.get("tool_calls");
        if (toolCalls != null && !toolCalls.isBlank()) {
          return toolCallInfo;
        }
      }
    } catch (Exception ignored) {
      // 解析失败返回 null
    }
    return null;
  }

  /**
   * 将工具参数 JSON 字符串解析成 Map
   */
  private Map<String, Object> parseArguments(String argumentsJson) {
    if (argumentsJson == null || argumentsJson.isBlank()) {
      return new HashMap<>();
    }
    try {
      return objectMapper.readValue(argumentsJson, new TypeReference<>() {});
    } catch (Exception e) {
      log.error("解析工具参数失败, arguments={}", argumentsJson, e);
      return Map.of("raw", argumentsJson);
    }
  }
}

