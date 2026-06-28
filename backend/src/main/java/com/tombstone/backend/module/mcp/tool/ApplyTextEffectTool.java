package com.tombstone.backend.module.mcp.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 应用文字效果工具
 * 为文字添加特殊效果（如阴影、描边等）
 * 只返回指令，不直接修改数据库，由前端执行指令
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 2.0
 */
@Slf4j
@Component
public class ApplyTextEffectTool implements McpTool {
  
  @Override
  public String getName() {
    return "apply_text_effect";
  }
  
  @Override
  public String getDescription() {
    return "为文字应用特殊效果（如shadow阴影、stroke描边、glow发光等）";
  }
  
  @Override
  public Map<String, Object> getInputSchema() {
    return Map.of(
        "type", "object",
        "properties", Map.of(
            "designId", Map.of("type", "integer", "description", "设计ID（必需）"),
            "textId", Map.of("type", "string", "description", "文字ID（可选，不提供则应用到所有文字）"),
            "effectType", Map.of("type", "string", "description", "效果类型（shadow、stroke、glow等，必需）"),
            "effectParams", Map.of("type", "object", "description", "效果参数（可选，根据效果类型不同而不同）")
        ),
        "required", List.of("designId", "effectType")
    );
  }
  
  @Override
  public Map<String, Object> execute(Map<String, Object> arguments) {
    try {
      Object designIdObj = arguments.get("designId");
      if (designIdObj == null) {
        throw new IllegalArgumentException("designId 不能为空");
      }
      Long designId = Long.valueOf(designIdObj.toString());
      String textId = arguments.containsKey("textId") 
          ? arguments.get("textId").toString() 
          : null;
      String effectType = arguments.get("effectType").toString();
      Map<String, Object> effectParams = arguments.containsKey("effectParams") 
          ? (Map<String, Object>) arguments.get("effectParams")
          : new HashMap<>();
      
      log.info("生成应用文字效果指令: designId={}, textId={}, effectType={}, effectParams={}", 
          designId, textId, effectType, effectParams);
      
      // 构建指令对象，不直接修改数据库，由前端执行
      Map<String, Object> instruction = new HashMap<>();
      instruction.put("type", "instruction");
      instruction.put("action", "apply_text_effect");
      instruction.put("designId", designId);
      instruction.put("message", String.format("应用文字效果: %s", effectType));
      
      // 构建具体的操作指令
      Map<String, Object> operation = new HashMap<>();
      operation.put("operation", "applyTextEffect");
      operation.put("textId", textId);
      operation.put("effectType", effectType);
      if (!effectParams.isEmpty()) {
        operation.put("effectParams", effectParams);
      }
      
      instruction.put("operation", operation);
      
      // 返回指令，前端需要执行此指令
      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("instruction", instruction);
      result.put("message", "指令已生成，等待前端执行");
      
      return result;
    } catch (Exception e) {
      log.error("生成应用文字效果指令失败", e);
      throw new RuntimeException("生成应用文字效果指令失败: " + e.getMessage(), e);
    }
  }
}

