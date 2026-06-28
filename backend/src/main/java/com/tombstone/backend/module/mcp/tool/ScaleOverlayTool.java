package com.tombstone.backend.module.mcp.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 缩放素材工具
 * 调整素材的水平和垂直大小
 * 只返回指令，不直接修改数据库，由前端执行指令
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 2.0
 */
@Slf4j
@Component
public class ScaleOverlayTool implements McpTool {
  
  @Override
  public String getName() {
    return "scale_overlay";
  }
  
  @Override
  public String getDescription() {
    return "调整素材的水平和垂直大小（缩放）";
  }
  
  @Override
  public Map<String, Object> getInputSchema() {
    return Map.of(
        "type", "object",
        "properties", Map.of(
            "designId", Map.of("type", "integer", "description", "设计ID（必需）"),
            "overlayId", Map.of("type", "string", "description", "素材/覆盖层ID（必需）"),
            "scaleX", Map.of("type", "number", "description", "X方向缩放比例（可选，默认值为1.0）"),
            "scaleY", Map.of("type", "number", "description", "Y方向缩放比例（可选，默认值为1.0）")
        ),
        "required", List.of("designId", "overlayId")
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
      String overlayId = arguments.get("overlayId").toString();
      Double scaleX = arguments.containsKey("scaleX") 
          ? Double.valueOf(arguments.get("scaleX").toString()) 
          : 1.0;
      Double scaleY = arguments.containsKey("scaleY") 
          ? Double.valueOf(arguments.get("scaleY").toString()) 
          : 1.0;
      
      log.info("生成缩放素材指令: designId={}, overlayId={}, scaleX={}, scaleY={}", 
          designId, overlayId, scaleX, scaleY);
      
      // 构建指令对象，不直接修改数据库，由前端执行
      Map<String, Object> instruction = new HashMap<>();
      instruction.put("type", "instruction");
      instruction.put("action", "scale_overlay");
      instruction.put("designId", designId);
      instruction.put("message", String.format("缩放素材，X: %.2f, Y: %.2f", scaleX, scaleY));
      
      // 构建具体的操作指令
      Map<String, Object> operation = new HashMap<>();
      operation.put("operation", "scaleOverlay");
      operation.put("overlayId", overlayId);
      operation.put("scaleX", scaleX);
      operation.put("scaleY", scaleY);
      
      instruction.put("operation", operation);
      
      // 返回指令，前端需要执行此指令
      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("instruction", instruction);
      result.put("message", "指令已生成，等待前端执行");
      
      return result;
    } catch (Exception e) {
      log.error("生成缩放素材指令失败", e);
      throw new RuntimeException("生成缩放素材指令失败: " + e.getMessage(), e);
    }
  }
}

