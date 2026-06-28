package com.tombstone.backend.module.message.websocket;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tombstone.backend.module.message.vo.MessageVO;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 消息WebSocket处理器
 * 监听Redis发布的消息，并通过WebSocket推送给前端
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MessageWebSocketHandler implements MessageListener {

  private final SimpMessagingTemplate messagingTemplate;
  private final RedisTemplate<String, Object> redisTemplate;
  private final ObjectMapper objectMapper;
  
  // 存储用户ID到WebSocket会话的映射
  private final ConcurrentHashMap<Long, Boolean> onlineUsers = new ConcurrentHashMap<>();

  /**
   * 处理Redis发布的消息
   */
  @Override
  public void onMessage(Message message, byte[] pattern) {
    try {
      String channel = new String(message.getChannel());
      String body = new String(message.getBody());
      
      log.debug("收到Redis消息: channel={}, body={}", channel, body);

      // 解析channel，格式：message:user:{userId}
      if (channel.startsWith("message:user:")) {
        String userIdStr = channel.substring("message:user:".length());
        Long userId = Long.parseLong(userIdStr);

        // 解析消息体
        MessageVO messageVO = objectMapper.readValue(body, MessageVO.class);

        // 通过WebSocket发送给指定用户
        String destination = "/queue/messages";
        messagingTemplate.convertAndSendToUser(
            userId.toString(), 
            destination, 
            messageVO
        );

        log.info("通过WebSocket推送消息给用户: userId={}, messageId={}", 
            userId, messageVO.getId());
      }
    } catch (Exception e) {
      log.error("处理Redis消息失败", e);
    }
  }

  /**
   * 用户上线
   */
  public void userOnline(Long userId) {
    // onlineUsers.put(userId, true);
    // 使用 Redis 存储在线状态，过期时间 60 秒
    redisTemplate.opsForValue().set("user:online:" + userId, true, 60, TimeUnit.SECONDS);
    // log.info("用户上线: userId={}", userId);
  }

  /**
   * 用户下线
   */
  public void userOffline(Long userId) {
    // onlineUsers.remove(userId);
    redisTemplate.delete("user:online:" + userId);
    log.info("用户下线: userId={}", userId);
  }

  /**
   * 检查用户是否在线
   */
  public boolean isUserOnline(Long userId) {
    // return onlineUsers.containsKey(userId);
    return Boolean.TRUE.equals(redisTemplate.hasKey("user:online:" + userId));
  }
}