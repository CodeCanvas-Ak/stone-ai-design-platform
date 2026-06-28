package com.tombstone.backend.module.mcp.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 设置文字变形/曲线工具
 * 对文字进行曲线或路径排列
 * 只返回指令，不直接修改数据库，由前端执行指令
 *
 * @author: eric zhang
 * @date: 2025/01/XX
 * @version: 2.0
 */
@Slf4j
@Component
public class SetTextCurveTool implements McpTool {
  
  @Override
  public String getName() {
    return "set_text_curve";
  }
  
  @Override
  public String getDescription() {
    return "设置文字的曲线或路径排列（变形）。强烈建议提供strength参数（-100到100），正值向下弯曲，负值向上弯曲。如果提供角度参数（如endAngle），系统会自动转换为strength值。";
  }
  
  @Override
  public Map<String, Object> getInputSchema() {
    return Map.of(
        "type", "object",
        "properties", Map.of(
            "designId", Map.of("type", "integer", "description", "设计ID（必需）"),
            "textId", Map.of("type", "string", "description", "文字ID（可选，不提供则应用到所有文字）"),
            "strength", Map.of("type", "number", "description", "曲线强度（-100到100，必需参数，正值向下弯曲，负值向上弯曲，绝对值越大弯曲越明显。如果不提供，系统会尝试从curveParams中的角度参数推断，或使用默认值30）"),
            "curveType", Map.of("type", "string", "description", "曲线类型（arc圆弧、bezier贝塞尔、path路径，可选，默认arc）"),
            "curveParams", Map.of("type", "object", "description", "曲线参数（根据曲线类型不同而不同，可选）")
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
      
      // 优先使用直接的 strength 参数
      Double strength = arguments.containsKey("strength") 
          ? Double.valueOf(arguments.get("strength").toString()) 
          : null;
      
      String curveType = arguments.containsKey("curveType") 
          ? arguments.get("curveType").toString() 
          : null;
      Map<String, Object> curveParams = arguments.containsKey("curveParams") 
          ? (Map<String, Object>) arguments.get("curveParams")
          : new HashMap<>();
      
      // 如果 curveParams 中有 strength，但直接参数中没有，使用 curveParams 中的
      if (strength == null && curveParams.containsKey("strength")) {
        strength = Double.valueOf(curveParams.get("strength").toString());
      }
      
      // 如果还没有 strength，尝试从 curveParams 中的角度参数推断
      // AI可能会返回 startAngle, endAngle, angle 等参数
      if (strength == null && !curveParams.isEmpty()) {
        // 优先使用 endAngle（如果同时有 startAngle 和 endAngle，endAngle 更准确）
        if (curveParams.containsKey("endAngle")) {
          Double endAngle = Double.valueOf(curveParams.get("endAngle").toString());
          // 将角度映射到强度：0-90度 -> 0-100强度，角度越大强度越大
          // 使用线性映射，但限制在合理范围内
          strength = Math.min(100, Math.max(-100, endAngle * 100.0 / 90.0));
          log.info("从 endAngle={} 推断出 strength={}", endAngle, strength);
        } else if (curveParams.containsKey("angle")) {
          Double angle = Double.valueOf(curveParams.get("angle").toString());
          strength = Math.min(100, Math.max(-100, angle * 100.0 / 90.0));
          log.info("从 angle={} 推断出 strength={}", angle, strength);
        } else if (curveParams.containsKey("startAngle") && curveParams.containsKey("endAngle")) {
          // 如果有起始角度和结束角度（虽然前面已检查endAngle，但为保险起见保留）
          Double startAngle = Double.valueOf(curveParams.get("startAngle").toString());
          Double endAngle = Double.valueOf(curveParams.get("endAngle").toString());
          Double angleDiff = Math.abs(endAngle - startAngle);
          strength = Math.min(100, Math.max(0, angleDiff * 100.0 / 90.0));
          log.info("从 startAngle={}, endAngle={} 推断出 strength={}", startAngle, endAngle, strength);
        } else if (curveParams.containsKey("startAngle")) {
          // 只有 startAngle 的情况（较少见，但可以处理）
          Double startAngle = Double.valueOf(curveParams.get("startAngle").toString());
          strength = Math.min(100, Math.max(0, Math.abs(startAngle) * 100.0 / 90.0));
          log.info("从 startAngle={} 推断出 strength={}", startAngle, strength);
        }
      }
      
      // 如果仍然没有 strength，但有 curveType，使用默认强度
      if (strength == null && curveType != null) {
        // 根据曲线类型设置默认强度
        switch (curveType.toLowerCase()) {
          case "arc":
            strength = 30.0; // 中等弯曲
            break;
          case "bezier":
            strength = 25.0;
            break;
          case "path":
            strength = 20.0;
            break;
          default:
            strength = 30.0; // 默认中等弯曲
        }
        log.info("使用 curveType={} 的默认强度 strength={}", curveType, strength);
      }
      
      log.info("生成设置文字曲线指令: designId={}, textId={}, strength={}, curveType={}, curveParams={}", 
          designId, textId, strength, curveType, curveParams);
      
      // 构建指令对象，不直接修改数据库，由前端执行
      Map<String, Object> instruction = new HashMap<>();
      instruction.put("type", "instruction");
      instruction.put("action", "set_text_curve");
      instruction.put("designId", designId);
      String message = "设置文字曲线";
      if (strength != null) {
        message += String.format("，强度: %.0f", strength);
      }
      if (curveType != null) {
        message += String.format("，类型: %s", curveType);
      }
      instruction.put("message", message);
      
      // 构建具体的操作指令
      Map<String, Object> operation = new HashMap<>();
      operation.put("operation", "setTextCurve");
      operation.put("textId", textId);
      if (strength != null) {
        operation.put("curveStrength", strength);
      }
      if (curveType != null) {
        operation.put("curveType", curveType);
      }
      if (!curveParams.isEmpty()) {
        operation.put("curveParams", curveParams);
      }
      
      instruction.put("operation", operation);
      
      // 返回指令，前端需要执行此指令
      Map<String, Object> result = new HashMap<>();
      result.put("success", true);
      result.put("instruction", instruction);
      result.put("message", "指令已生成，等待前端执行");
      
      return result;
    } catch (Exception e) {
      log.error("生成设置文字曲线指令失败", e);
      throw new RuntimeException("生成设置文字曲线指令失败: " + e.getMessage(), e);
    }
  }
}

