package com.tombstone.backend.module.mcp.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 调大字体工具
 * 只返回指令，不直接修改数据库，由前端执行指令
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 2.0
 */
@Slf4j
@Component
public class IncreaseFontSizeTool implements McpTool {
  
  @Override
  public String getName() {
    return "increase_font_size";
  }
  
  @Override
  public String getDescription() {
    return "调大指定文本的字体大小";
  }
  
  @Override
  public Map<String, Object> getInputSchema() {
    return Map.of(
        "type", "object",
        "properties", Map.of(
            "designId", Map.of("type", "integer", "description", "设计ID（必需）"),
            "textId", Map.of("type", "string", "description", "文本ID（可选，不提供则调整所有文本）"),
            "increment", Map.of("type", "number", "description", "字体增量（可选，默认值为5）")
        ),
        "required", List.of("designId")
    );
  }
  
  @Override
  public Map<String, Object> execute(Map<String, Object> arguments) {
    try {
      // 获取参数
      Long designId = Long.valueOf(1);
      String textId = arguments.containsKey("textId") ? arguments.get("textId").toString() : null;
      Double increment = arguments.containsKey("increment") 
          ? Double.valueOf(arguments.get("increment").toString()) 
          : 5.0;
      
      log.info("生成调大字体指令: designId={}, textId={}, increment={}", designId, textId, increment);
      
      // 构建指令对象，不直接修改数据库，由前端执行
      Map<String, Object> instruction = new HashMap<>();
      instruction.put("type", "instruction");
      instruction.put("action", "increase_font_size");
      instruction.put("designId", designId);
      instruction.put("message", String.format("调整字体大小，增量: %.1f", increment));
      
      // 构建具体的操作指令
      Map<String, Object> operation = new HashMap<>();
      operation.put("operation", "updateTextFontSize");
      operation.put("textId", textId); // null 表示更新所有文本
      operation.put("increment", increment);
      
      instruction.put("operation", operation);
      
      // 返回指令，前端需要执行此指令
      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("instruction", instruction);
      result.put("message", "指令已生成，等待前端执行");
      
      return result;
    } catch (Exception e) {
      log.error("生成调大字体指令失败", e);
      throw new RuntimeException("生成调大字体指令失败: " + e.getMessage(), e);
    }
  }
}

