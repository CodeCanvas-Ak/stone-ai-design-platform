package com.tombstone.backend.module.mcp.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 图片放大工具
 * 只返回指令，不直接修改数据库，由前端执行指令
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 2.0
 */
@Slf4j
@Component
public class ZoomImageTool implements McpTool {
  
  @Override
  public String getName() {
    return "zoom_image";
  }
  
  @Override
  public String getDescription() {
    return "放大指定图片的尺寸";
  }
  
  @Override
  public Map<String, Object> getInputSchema() {
    return Map.of(
        "type", "object",
        "properties", Map.of(
            "designId", Map.of("type", "integer", "description", "设计ID（必需）"),
            "overlayId", Map.of("type", "string", "description", "图片/覆盖层ID（必需）"),
            "scaleFactor", Map.of("type", "number", "description", "缩放因子（可选，默认值为1.1，即放大10%）")
        ),
        "required", List.of("designId", "overlayId")
    );
  }
  
  @Override
  public Map<String, Object> execute(Map<String, Object> arguments) {
    try {
      // 获取参数
      Long designId = Long.valueOf(1);
      String overlayId = String.valueOf(1);
      Double scaleFactor = arguments.containsKey("scaleFactor") 
          ? Double.valueOf(arguments.get("scaleFactor").toString()) 
          : 1.1;
      
      log.info("生成放大图片指令: designId={}, overlayId={}, scaleFactor={}", 
          designId, overlayId, scaleFactor);
      
      // 构建指令对象，不直接修改数据库，由前端执行
      Map<String, Object> instruction = new HashMap<>();
      instruction.put("type", "instruction");
      instruction.put("action", "zoom_image");
      instruction.put("designId", designId);
      instruction.put("message", String.format("放大图片，缩放因子: %.2f", scaleFactor));
      
      // 构建具体的操作指令
      Map<String, Object> operation = new HashMap<>();
      operation.put("operation", "zoomOverlay");
      operation.put("overlayId", overlayId);
      operation.put("scaleFactor", scaleFactor);
      
      instruction.put("operation", operation);
      
      // 返回指令，前端需要执行此指令
      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("instruction", instruction);
      result.put("message", "指令已生成，等待前端执行");
      
      return result;
    } catch (Exception e) {
      log.error("生成放大图片指令失败", e);
      throw new RuntimeException("生成放大图片指令失败: " + e.getMessage(), e);
    }
  }
}

