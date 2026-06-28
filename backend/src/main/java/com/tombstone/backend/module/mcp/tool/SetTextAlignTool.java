package com.tombstone.backend.module.mcp.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 设置文字对齐方式工具
 * 设置文本的对齐方式（如居中、左对齐、右对齐等）
 * 只返回指令，不直接修改数据库，由前端执行指令
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 2.0
 */
@Slf4j
@Component
public class SetTextAlignTool implements McpTool {
  
  @Override
  public String getName() {
    return "set_text_align";
  }
  
  @Override
  public String getDescription() {
    return "设置文字的对齐方式（left左对齐、center居中、right右对齐、justify两端对齐）";
  }
  
  @Override
  public Map<String, Object> getInputSchema() {
    return Map.of(
        "type", "object",
        "properties", Map.of(
            "designId", Map.of("type", "integer", "description", "设计ID（必需）"),
            "textId", Map.of("type", "string", "description", "文字ID（可选，不提供则应用到所有文字）"),
            "align", Map.of("type", "string", "description", "对齐方式（left、center、right、justify，必需）")
        ),
        "required", List.of("designId", "align")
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
      String align = arguments.get("align").toString();
      
      // 验证对齐方式
      if (!"left".equals(align) && !"center".equals(align) && !"right".equals(align) && !"justify".equals(align)) {
        throw new IllegalArgumentException("对齐方式必须是 left、center、right 或 justify");
      }
      
      log.info("生成设置文字对齐方式指令: designId={}, textId={}, align={}", 
          designId, textId, align);
      
      // 构建指令对象，不直接修改数据库，由前端执行
      Map<String, Object> instruction = new HashMap<>();
      instruction.put("type", "instruction");
      instruction.put("action", "set_text_align");
      instruction.put("designId", designId);
      instruction.put("message", String.format("设置文字对齐方式: %s", align));
      
      // 构建具体的操作指令
      Map<String, Object> operation = new HashMap<>();
      operation.put("operation", "setTextAlign");
      operation.put("textId", textId);
      operation.put("align", align);
      
      instruction.put("operation", operation);
      
      // 返回指令，前端需要执行此指令
      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("instruction", instruction);
      result.put("message", "指令已生成，等待前端执行");
      
      return result;
    } catch (Exception e) {
      log.error("生成设置文字对齐方式指令失败", e);
      throw new RuntimeException("生成设置文字对齐方式指令失败: " + e.getMessage(), e);
    }
  }
}

