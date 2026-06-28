package com.tombstone.backend.module.mcp.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 修整/擦除素材工具
 * 可擦除素材的局部，用于局部隐藏或形状调整
 * 只返回指令，不直接修改数据库，由前端执行指令
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 2.0
 */
@Slf4j
@Component
public class EraseOverlayTool implements McpTool {
  
  @Override
  public String getName() {
    return "erase_overlay";
  }
  
  @Override
  public String getDescription() {
    return "擦除素材的局部区域，用于局部隐藏或形状调整";
  }
  
  @Override
  public Map<String, Object> getInputSchema() {
    return Map.of(
        "type", "object",
        "properties", Map.of(
            "designId", Map.of("type", "integer", "description", "设计ID（必需）"),
            "overlayId", Map.of("type", "string", "description", "素材/覆盖层ID（必需）"),
            "eraseArea", Map.of("type", "object", "description", "擦除区域（如{x, y, width, height}或路径坐标，必需）"),
            "eraseMode", Map.of("type", "string", "description", "擦除模式（rect矩形、circle圆形、path路径，可选，默认值为rect）")
        ),
        "required", List.of("designId", "overlayId", "eraseArea")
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
      Map<String, Object> eraseArea = (Map<String, Object>) arguments.get("eraseArea");
      String eraseMode = arguments.containsKey("eraseMode") 
          ? arguments.get("eraseMode").toString() 
          : "rect";
      
      log.info("生成擦除素材指令: designId={}, overlayId={}, eraseMode={}, eraseArea={}", 
          designId, overlayId, eraseMode, eraseArea);
      
      // 构建指令对象，不直接修改数据库，由前端执行
      Map<String, Object> instruction = new HashMap<>();
      instruction.put("type", "instruction");
      instruction.put("action", "erase_overlay");
      instruction.put("designId", designId);
      instruction.put("message", String.format("擦除素材局部区域，模式: %s", eraseMode));
      
      // 构建具体的操作指令
      Map<String, Object> operation = new HashMap<>();
      operation.put("operation", "eraseOverlay");
      operation.put("overlayId", overlayId);
      operation.put("eraseMode", eraseMode);
      operation.put("eraseArea", eraseArea);
      
      instruction.put("operation", operation);
      
      // 返回指令，前端需要执行此指令
      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("instruction", instruction);
      result.put("message", "指令已生成，等待前端执行");
      
      return result;
    } catch (Exception e) {
      log.error("生成擦除素材指令失败", e);
      throw new RuntimeException("生成擦除素材指令失败: " + e.getMessage(), e);
    }
  }
}

