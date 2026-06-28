package com.tombstone.backend.module.mcp.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 调小字体工具
 * 只返回指令，不直接修改数据库，由前端执行指令
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Slf4j
@Component
public class DecreaseFontSizeTool implements McpTool {
  
  @Override
  public String getName() {
    return "decrease_font_size";
  }
  
  @Override
  public String getDescription() {
    return "调小指定文本的字体大小";
  }
  
  @Override
  public Map<String, Object> getInputSchema() {
    return Map.of(
        "type", "object",
        "properties", Map.of(
            "designId", Map.of("type", "integer", "description", "设计ID（必需）"),
            "textId", Map.of("type", "string", "description", "文本ID（可选，不提供则调整所有文本）"),
            "increment", Map.of("type", "number", "description", "字体减小量（可选，默认值为5，必须为正数，系统会自动处理为减少）")
        ),
        "required", List.of("designId")
    );
  }
  
  @Override
  public Map<String, Object> execute(Map<String, Object> arguments) {
    try {
      // 获取参数
      Long designId = Long.valueOf(arguments.get("designId").toString());
      String textId = arguments.containsKey("textId") ? arguments.get("textId").toString() : null;
      Double increment = arguments.containsKey("increment") 
          ? Double.valueOf(arguments.get("increment").toString()) 
          : 5.0;
      
      // 确保增量是正数，方便计算（或者负数也行，但语义是 decrease）
      // 这里我们约定输入是正数，表示“减少多少”
      increment = Math.abs(increment); 
      
      log.info("生成调小字体指令: designId={}, textId={}, decrement={}", designId, textId, increment);
      
      // 构建指令对象
      Map<String, Object> instruction = new HashMap<>();
      instruction.put("type", "instruction");
      instruction.put("action", "decrease_font_size"); // 前端其实只看 operation，这个 action 主要是日志用
      instruction.put("designId", designId);
      instruction.put("message", String.format("调整字体大小，减小: %.1f", increment));
      
      // 构建具体的操作指令 - 复用前端已有的 updateTextFontSize 逻辑，传入负数
      Map<String, Object> operation = new HashMap<>();
      operation.put("operation", "updateTextFontSize");
      operation.put("textId", textId); 
      operation.put("increment", -increment); // 转换为负数
      
      instruction.put("operation", operation);
      
      // 返回结果
      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("instruction", instruction);
      result.put("message", "指令已生成，等待前端执行");
      
      return result;
    } catch (Exception e) {
      log.error("生成调小字体指令失败", e);
      throw new RuntimeException("生成调小字体指令失败: " + e.getMessage(), e);
    }
  }
}
