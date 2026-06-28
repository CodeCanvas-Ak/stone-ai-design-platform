package com.tombstone.backend.module.mcp.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 设置文字行间距工具
 * 调整行与行之间的距离
 * 只返回指令，不直接修改数据库，由前端执行指令
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 2.0
 */
@Slf4j
@Component
public class SetTextLineSpacingTool implements McpTool {
  
  @Override
  public String getName() {
    return "set_text_line_spacing";
  }
  
  @Override
  public String getDescription() {
    return "设置文字的行间距（行与行之间的距离）";
  }
  
  @Override
  public Map<String, Object> getInputSchema() {
    return Map.of(
        "type", "object",
        "properties", Map.of(
            "designId", Map.of("type", "integer", "description", "设计ID（必需）"),
            "textId", Map.of("type", "string", "description", "文字ID（可选，不提供则应用到所有文字）"),
            "lineSpacing", Map.of("type", "number", "description", "行间距值（可选，默认值为1.0）")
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
      Double lineSpacing = arguments.containsKey("lineSpacing") 
          ? Double.valueOf(arguments.get("lineSpacing").toString()) 
          : 1.0;
      
      log.info("生成设置文字行间距指令: designId={}, textId={}, lineSpacing={}", 
          designId, textId, lineSpacing);
      
      // 构建指令对象，不直接修改数据库，由前端执行
      Map<String, Object> instruction = new HashMap<>();
      instruction.put("type", "instruction");
      instruction.put("action", "set_text_line_spacing");
      instruction.put("designId", designId);
      instruction.put("message", String.format("设置文字行间距: %.2f", lineSpacing));
      
      // 构建具体的操作指令
      Map<String, Object> operation = new HashMap<>();
      operation.put("operation", "setTextLineSpacing");
      operation.put("textId", textId);
      operation.put("lineSpacing", lineSpacing);
      
      instruction.put("operation", operation);
      
      // 返回指令，前端需要执行此指令
      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("instruction", instruction);
      result.put("message", "指令已生成，等待前端执行");
      
      return result;
    } catch (Exception e) {
      log.error("生成设置文字行间距指令失败", e);
      throw new RuntimeException("生成设置文字行间距指令失败: " + e.getMessage(), e);
    }
  }
}

