package com.tombstone.backend.module.mcp.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 设置文字字体工具
 * 选择字体类型（如宋体）和大小
 * 只返回指令，不直接修改数据库，由前端执行指令
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 2.0
 */
@Slf4j
@Component
public class SetTextFontTool implements McpTool {
  
  @Override
  public String getName() {
    return "set_text_font";
  }
  
  @Override
  public String getDescription() {
    return "设置文字的字体类型和大小";
  }
  
  @Override
  public Map<String, Object> getInputSchema() {
    return Map.of(
        "type", "object",
        "properties", Map.of(
            "designId", Map.of("type", "integer", "description", "设计ID（必需）"),
            "textId", Map.of("type", "string", "description", "文字ID（可选，不提供则应用到所有文字）"),
            "fontFamily", Map.of("type", "string", "description", "字体类型（如宋体、黑体等，可选）"),
            "fontSize", Map.of("type", "number", "description", "字体大小（可选）")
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
      String fontFamily = arguments.containsKey("fontFamily") 
          ? arguments.get("fontFamily").toString() 
          : null;
      Double fontSize = arguments.containsKey("fontSize") 
          ? Double.valueOf(arguments.get("fontSize").toString()) 
          : null;
      
      log.info("生成设置文字字体指令: designId={}, textId={}, fontFamily={}, fontSize={}", 
          designId, textId, fontFamily, fontSize);
      
      // 构建指令对象，不直接修改数据库，由前端执行
      Map<String, Object> instruction = new HashMap<>();
      instruction.put("type", "instruction");
      instruction.put("action", "set_text_font");
      instruction.put("designId", designId);
      instruction.put("message", String.format("设置文字字体%s%s", 
          fontFamily != null ? "类型: " + fontFamily : "", 
          fontSize != null ? "，大小: " + fontSize : ""));
      
      // 构建具体的操作指令
      Map<String, Object> operation = new HashMap<>();
      operation.put("operation", "setTextFont");
      operation.put("textId", textId);
      if (fontFamily != null) {
        operation.put("fontFamily", fontFamily);
      }
      if (fontSize != null) {
        operation.put("fontSize", fontSize);
      }
      
      instruction.put("operation", operation);
      
      // 返回指令，前端需要执行此指令
      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("instruction", instruction);
      result.put("message", "指令已生成，等待前端执行");
      
      return result;
    } catch (Exception e) {
      log.error("生成设置文字字体指令失败", e);
      throw new RuntimeException("生成设置文字字体指令失败: " + e.getMessage(), e);
    }
  }
}

