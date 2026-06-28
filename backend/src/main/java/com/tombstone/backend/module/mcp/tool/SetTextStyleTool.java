package com.tombstone.backend.module.mcp.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 设置文字样式工具
 * 设置文字的粗体（B）、下划线（U）、竖排（坚）等样式
 * 只返回指令，不直接修改数据库，由前端执行指令
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 2.0
 */
@Slf4j
@Component
public class SetTextStyleTool implements McpTool {
  
  @Override
  public String getName() {
    return "set_text_style";
  }
  
  @Override
  public String getDescription() {
    return "设置文字的样式（粗体、下划线、竖排等）";
  }
  
  @Override
  public Map<String, Object> getInputSchema() {
    return Map.of(
        "type", "object",
        "properties", Map.of(
            "designId", Map.of("type", "integer", "description", "设计ID（必需）"),
            "textId", Map.of("type", "string", "description", "文字ID（可选，不提供则应用到所有文字）"),
            "bold", Map.of("type", "boolean", "description", "是否粗体（可选）"),
            "underline", Map.of("type", "boolean", "description", "是否下划线（可选）"),
            "vertical", Map.of("type", "boolean", "description", "是否竖排（可选）"),
            "italic", Map.of("type", "boolean", "description", "是否斜体（可选）")
        ),
        "required", List.of("designId")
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
      
      Map<String, Object> styles = new HashMap<>();
      if (arguments.containsKey("bold")) {
        styles.put("bold", Boolean.valueOf(arguments.get("bold").toString()));
      }
      if (arguments.containsKey("underline")) {
        styles.put("underline", Boolean.valueOf(arguments.get("underline").toString()));
      }
      if (arguments.containsKey("vertical")) {
        styles.put("vertical", Boolean.valueOf(arguments.get("vertical").toString()));
      }
      if (arguments.containsKey("italic")) {
        styles.put("italic", Boolean.valueOf(arguments.get("italic").toString()));
      }
      
      log.info("生成设置文字样式指令: designId={}, textId={}, styles={}", 
          designId, textId, styles);
      
      // 构建指令对象，不直接修改数据库，由前端执行
      Map<String, Object> instruction = new HashMap<>();
      instruction.put("type", "instruction");
      instruction.put("action", "set_text_style");
      instruction.put("designId", designId);
      instruction.put("message", "设置文字样式: " + styles);
      
      // 构建具体的操作指令
      Map<String, Object> operation = new HashMap<>();
      operation.put("operation", "setTextStyle");
      operation.put("textId", textId);
      operation.put("styles", styles);
      
      instruction.put("operation", operation);
      
      // 返回指令，前端需要执行此指令
      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("instruction", instruction);
      result.put("message", "指令已生成，等待前端执行");
      
      return result;
    } catch (Exception e) {
      log.error("生成设置文字样式指令失败", e);
      throw new RuntimeException("生成设置文字样式指令失败: " + e.getMessage(), e);
    }
  }
}

