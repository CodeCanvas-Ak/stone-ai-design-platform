package com.tombstone.backend.module.mcp.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 设置素材透明度工具
 * 控制素材的透明程度，可做叠加、淡化效果
 * 只返回指令，不直接修改数据库，由前端执行指令
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 2.0
 */
@Slf4j
@Component
public class SetOverlayOpacityTool implements McpTool {
  
  @Override
  public String getName() {
    return "set_overlay_opacity";
  }
  
  @Override
  public String getDescription() {
    return "设置素材的透明度（0.0-1.0，0为完全透明，1为完全不透明）";
  }
  
  @Override
  public Map<String, Object> getInputSchema() {
    return Map.of(
        "type", "object",
        "properties", Map.of(
            "designId", Map.of("type", "integer", "description", "设计ID（必需）"),
            "overlayId", Map.of("type", "string", "description", "素材/覆盖层ID（必需）"),
            "opacity", Map.of("type", "number", "description", "透明度值（0.0-1.0，可选，默认值为1.0）")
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
      Double opacity = arguments.containsKey("opacity") 
          ? Double.valueOf(arguments.get("opacity").toString()) 
          : 1.0;
      
      // 验证透明度范围
      if (opacity < 0.0 || opacity > 1.0) {
        throw new IllegalArgumentException("透明度值必须在0.0到1.0之间");
      }
      
      log.info("生成设置素材透明度指令: designId={}, overlayId={}, opacity={}", 
          designId, overlayId, opacity);
      
      // 构建指令对象，不直接修改数据库，由前端执行
      Map<String, Object> instruction = new HashMap<>();
      instruction.put("type", "instruction");
      instruction.put("action", "set_overlay_opacity");
      instruction.put("designId", designId);
      instruction.put("message", String.format("设置素材透明度: %.2f", opacity));
      
      // 构建具体的操作指令
      Map<String, Object> operation = new HashMap<>();
      operation.put("operation", "setOverlayOpacity");
      operation.put("overlayId", overlayId);
      operation.put("opacity", opacity);
      
      instruction.put("operation", operation);
      
      // 返回指令，前端需要执行此指令
      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("instruction", instruction);
      result.put("message", "指令已生成，等待前端执行");
      
      return result;
    } catch (Exception e) {
      log.error("生成设置素材透明度指令失败", e);
      throw new RuntimeException("生成设置素材透明度指令失败: " + e.getMessage(), e);
    }
  }
}

