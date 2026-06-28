package com.tombstone.backend.module.mcp.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 旋转素材工具
 * 旋转素材的角度
 * 只返回指令，不直接修改数据库，由前端执行指令
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 2.0
 */
@Slf4j
@Component
public class RotateOverlayTool implements McpTool {
  
  @Override
  public String getName() {
    return "rotate_overlay";
  }
  
  @Override
  public String getDescription() {
    return "旋转素材的角度";
  }
  
  @Override
  public Map<String, Object> getInputSchema() {
    return Map.of(
        "type", "object",
        "properties", Map.of(
            "designId", Map.of("type", "integer", "description", "设计ID（必需）"),
            "overlayId", Map.of("type", "string", "description", "素材/覆盖层ID（必需）"),
            "angle", Map.of("type", "number", "description", "旋转角度（单位：度，可选，默认值为0）")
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
      Double angle = arguments.containsKey("angle") 
          ? Double.valueOf(arguments.get("angle").toString()) 
          : 0.0;
      
      log.info("生成旋转素材指令: designId={}, overlayId={}, angle={}", 
          designId, overlayId, angle);
      
      // 构建指令对象，不直接修改数据库，由前端执行
      Map<String, Object> instruction = new HashMap<>();
      instruction.put("type", "instruction");
      instruction.put("action", "rotate_overlay");
      instruction.put("designId", designId);
      instruction.put("message", String.format("旋转素材，角度: %.1f°", angle));
      
      // 构建具体的操作指令
      Map<String, Object> operation = new HashMap<>();
      operation.put("operation", "rotateOverlay");
      operation.put("overlayId", overlayId);
      operation.put("angle", angle);
      
      instruction.put("operation", operation);
      
      // 返回指令，前端需要执行此指令
      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("instruction", instruction);
      result.put("message", "指令已生成，等待前端执行");
      
      return result;
    } catch (Exception e) {
      log.error("生成旋转素材指令失败", e);
      throw new RuntimeException("生成旋转素材指令失败: " + e.getMessage(), e);
    }
  }
}

