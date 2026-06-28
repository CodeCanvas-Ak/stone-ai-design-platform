package com.tombstone.backend.module.mcp.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 设置素材颜色/色调工具
 * 调整素材的色彩或添加颜色滤镜
 * 只返回指令，不直接修改数据库，由前端执行指令
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 2.0
 */
@Slf4j
@Component
public class SetOverlayColorTool implements McpTool {
  
  @Override
  public String getName() {
    return "set_overlay_color";
  }
  
  @Override
  public String getDescription() {
    return "设置素材的颜色或色调（支持颜色值如#FF0000或RGB值）";
  }
  
  @Override
  public Map<String, Object> getInputSchema() {
    return Map.of(
        "type", "object",
        "properties", Map.of(
            "designId", Map.of("type", "integer", "description", "设计ID（必需）"),
            "overlayId", Map.of("type", "string", "description", "素材/覆盖层ID（必需）"),
            "color", Map.of("type", "string", "description", "颜色值（如#FF0000或rgb(255,0,0)，可选）"),
            "tint", Map.of("type", "number", "description", "色调强度（0.0-1.0，可选，默认值为0.5）")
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
      String color = arguments.containsKey("color") 
          ? arguments.get("color").toString() 
          : null;
      Double tint = arguments.containsKey("tint") 
          ? Double.valueOf(arguments.get("tint").toString()) 
          : 0.5;
      
      if (tint < 0.0 || tint > 1.0) {
        throw new IllegalArgumentException("色调强度必须在0.0到1.0之间");
      }
      
      log.info("生成设置素材颜色指令: designId={}, overlayId={}, color={}, tint={}", 
          designId, overlayId, color, tint);
      
      // 构建指令对象，不直接修改数据库，由前端执行
      Map<String, Object> instruction = new HashMap<>();
      instruction.put("type", "instruction");
      instruction.put("action", "set_overlay_color");
      instruction.put("designId", designId);
      instruction.put("message", String.format("设置素材颜色%s，色调强度: %.2f", 
          color != null ? "颜色: " + color : "", tint));
      
      // 构建具体的操作指令
      Map<String, Object> operation = new HashMap<>();
      operation.put("operation", "setOverlayColor");
      operation.put("overlayId", overlayId);
      if (color != null) {
        operation.put("color", color);
      }
      operation.put("tint", tint);
      
      instruction.put("operation", operation);
      
      // 返回指令，前端需要执行此指令
      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("instruction", instruction);
      result.put("message", "指令已生成，等待前端执行");
      
      return result;
    } catch (Exception e) {
      log.error("生成设置素材颜色指令失败", e);
      throw new RuntimeException("生成设置素材颜色指令失败: " + e.getMessage(), e);
    }
  }
}

