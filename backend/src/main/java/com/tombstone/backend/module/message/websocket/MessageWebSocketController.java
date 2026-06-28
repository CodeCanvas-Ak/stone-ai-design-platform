package com.tombstone.backend.module.message.websocket;

import java.util.Map;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * WebSocket消息控制器
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class MessageWebSocketController {

  private final MessageWebSocketHandler messageWebSocketHandler;

  /**
   * 处理客户端连接时的用户信息
   */
  @MessageMapping("/connect")
  public void handleConnect(@Payload Map<String, Object> payload, 
                           SimpMessageHeaderAccessor headerAccessor) {
    try {
      Long userId = Long.parseLong(payload.get("userId").toString());
      messageWebSocketHandler.userOnline(userId);
      log.info("WebSocket连接建立: userId={}", userId);
    } catch (Exception e) {
      log.error("处理WebSocket连接失败", e);
    }
  }

  /**
   * 处理客户端断开连接
   */
  @MessageMapping("/disconnect")
  public void handleDisconnect(@Payload Map<String, Object> payload) {
    try {
      Long userId = Long.parseLong(payload.get("userId").toString());
      messageWebSocketHandler.userOffline(userId);
      log.info("WebSocket连接断开: userId={}", userId);
    } catch (Exception e) {
      log.error("处理WebSocket断开连接失败", e);
    }
  }
}