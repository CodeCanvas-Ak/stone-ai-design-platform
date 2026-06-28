package com.tombstone.backend.module.mcp.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 图片移动工具
 * 只返回指令，不直接修改数据库，由前端执行指令
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 2.0
 */
@Slf4j
@Component
public class MoveImageTool implements McpTool {
  
  @Override
  public String getName() {
    return "move_image";
  }
  
  @Override
  public String getDescription() {
    return "移动指定图片的位置";
  }
  
  @Override
  public Map<String, Object> getInputSchema() {
    return Map.of(
        "type", "object",
        "properties", Map.of(
            "designId", Map.of("type", "integer", "description", "设计ID（必需）"),
            "overlayId", Map.of("type", "string", "description", "图片/覆盖层ID（必需）"),
            "deltaX", Map.of("type", "number", "description", "X方向移动距离（可选，默认值为0）"),
            "deltaY", Map.of("type", "number", "description", "Y方向移动距离（可选，默认值为0）")
        ),
        "required", List.of("designId", "overlayId")
    );
  }
  
  @Override
  public Map<String, Object> execute(Map<String, Object> arguments) {
    try {
      // 获取参数
      Long designId = 1L;
      String overlayId = String.valueOf(1);
      Double deltaX = arguments.containsKey("deltaX") 
          ? Double.valueOf(arguments.get("deltaX").toString()) 
          : 0.0;
      Double deltaY = arguments.containsKey("deltaY") 
          ? Double.valueOf(arguments.get("deltaY").toString()) 
          : 0.0;
      
      log.info("生成移动图片指令: designId={}, overlayId={}, deltaX={}, deltaY={}", 
          designId, overlayId, deltaX, deltaY);
      
      // 构建指令对象，不直接修改数据库，由前端执行
      Map<String, Object> instruction = new HashMap<>();
      instruction.put("type", "instruction");
      instruction.put("action", "move_image");
      instruction.put("designId", designId);
      instruction.put("message", String.format("移动图片，偏移量: (%.2f, %.2f)", deltaX, deltaY));
      
      // 构建具体的操作指令
      Map<String, Object> operation = new HashMap<>();
      operation.put("operation", "moveOverlay");
      operation.put("overlayId", overlayId);
      operation.put("deltaX", deltaX);
      operation.put("deltaY", deltaY);
      
      instruction.put("operation", operation);
      
      // 返回指令，前端需要执行此指令
      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("instruction", instruction);
      result.put("message", "指令已生成，等待前端执行");
      
      return result;
    } catch (Exception e) {
      log.error("生成移动图片指令失败", e);
      throw new RuntimeException("生成移动图片指令失败: " + e.getMessage(), e);
    }
  }
}

