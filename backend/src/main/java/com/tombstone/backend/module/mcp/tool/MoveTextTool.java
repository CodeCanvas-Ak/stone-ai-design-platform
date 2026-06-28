package com.tombstone.backend.module.mcp.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 移动文字位置工具
 * 调整文字在画布上的位置（单位可能是米或像素）
 * 只返回指令，不直接修改数据库，由前端执行指令
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 2.0
 */
@Slf4j
@Component
public class MoveTextTool implements McpTool {
  
  @Override
  public String getName() {
    return "move_text";
  }
  
  @Override
  public String getDescription() {
    return "移动文字的位置";
  }
  
  @Override
  public Map<String, Object> getInputSchema() {
    return Map.of(
        "type", "object",
        "properties", Map.of(
            "designId", Map.of("type", "integer", "description", "设计ID（必需）"),
            "textId", Map.of("type", "string", "description", "文字ID（可选，不提供则移动所有文字）"),
            "posX", Map.of("type", "number", "description", "X方向位置（可选，默认值为0）"),
            "posY", Map.of("type", "number", "description", "Y方向位置（可选，默认值为0）"),
            "deltaX", Map.of("type", "number", "description", "X方向偏移量（可选，默认值为0）"),
            "deltaY", Map.of("type", "number", "description", "Y方向偏移量（可选，默认值为0）")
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
      Double posX = arguments.containsKey("posX") 
          ? Double.valueOf(arguments.get("posX").toString()) 
          : null;
      Double posY = arguments.containsKey("posY") 
          ? Double.valueOf(arguments.get("posY").toString()) 
          : null;
      Double deltaX = arguments.containsKey("deltaX") 
          ? Double.valueOf(arguments.get("deltaX").toString()) 
          : 0.0;
      Double deltaY = arguments.containsKey("deltaY") 
          ? Double.valueOf(arguments.get("deltaY").toString()) 
          : 0.0;
      
      log.info("生成移动文字位置指令: designId={}, textId={}, posX={}, posY={}, deltaX={}, deltaY={}", 
          designId, textId, posX, posY, deltaX, deltaY);
      
      // 构建指令对象，不直接修改数据库，由前端执行
      Map<String, Object> instruction = new HashMap<>();
      instruction.put("type", "instruction");
      instruction.put("action", "move_text");
      instruction.put("designId", designId);
      if (posX != null && posY != null) {
        instruction.put("message", String.format("移动文字到位置: (%.2f, %.2f)", posX, posY));
      } else {
        instruction.put("message", String.format("移动文字，偏移量: (%.2f, %.2f)", deltaX, deltaY));
      }
      
      // 构建具体的操作指令
      Map<String, Object> operation = new HashMap<>();
      operation.put("operation", "moveText");
      operation.put("textId", textId);
      if (posX != null) {
        operation.put("posX", posX);
      }
      if (posY != null) {
        operation.put("posY", posY);
      }
      if (deltaX != 0.0 || deltaY != 0.0) {
        operation.put("deltaX", deltaX);
        operation.put("deltaY", deltaY);
      }
      
      instruction.put("operation", operation);
      
      // 返回指令，前端需要执行此指令
      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("instruction", instruction);
      result.put("message", "指令已生成，等待前端执行");
      
      return result;
    } catch (Exception e) {
      log.error("生成移动文字位置指令失败", e);
      throw new RuntimeException("生成移动文字位置指令失败: " + e.getMessage(), e);
    }
  }
}

