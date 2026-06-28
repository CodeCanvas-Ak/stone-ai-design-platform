package com.tombstone.backend.module.message.controller;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.tombstone.backend.common.response.ApiResponse;
import com.tombstone.backend.module.message.dto.CreateMessageDTO;
import com.tombstone.backend.module.message.service.MessageService;
import com.tombstone.backend.module.message.vo.MessageVO;
import com.tombstone.backend.module.message.websocket.MessageWebSocketHandler;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 消息控制器
 */
@RestController
@RequestMapping("/tombstone/api/message")
@RequiredArgsConstructor
public class MessageController {

  private final MessageService messageService;
  private final MessageWebSocketHandler messageWebSocketHandler;

  /**
   * 发送消息
   */
  @PostMapping("/send")
  public ApiResponse<MessageVO> sendMessage(
      @RequestHeader(value = "X-User-Id", required = false) Long userId,
      @Valid @RequestBody CreateMessageDTO dto) {
    
    // Add debug logging
    System.out.println("DEBUG: sendMessage called. userId=" + userId + ", dto=" + dto);
    
    if (userId == null) {
      throw new IllegalArgumentException("用户ID不能为空，请先登录");
    }

    MessageVO message = messageService.sendMessage(userId, dto);
    return ApiResponse.success(message);
  }

  /**
   * 获取消息列表
   */
  @GetMapping("/list")
  public ApiResponse<List<MessageVO>> getMessages(
      @RequestHeader(value = "X-User-Id", required = false) Long userId) {
    
    if (userId == null) {
      throw new IllegalArgumentException("用户ID不能为空，请先登录");
    }

    List<MessageVO> messages = messageService.getMessages(userId);
    return ApiResponse.success(messages);
  }

  /**
   * 标记消息为已读
   */
  @PutMapping("/read/{messageId}")
  public ApiResponse<Boolean> markAsRead(
      @RequestHeader(value = "X-User-Id", required = false) Long userId,
      @PathVariable Long messageId) {
    
    if (userId == null) {
      throw new IllegalArgumentException("用户ID不能为空，请先登录");
    }

    boolean success = messageService.markAsRead(messageId, userId);
    return ApiResponse.success(success);
  }

  /**
   * 获取未读消息数量
   */
  @GetMapping("/unread/count")
  public ApiResponse<Integer> getUnreadCount(
      @RequestHeader(value = "X-User-Id", required = false) Long userId) {
    
    if (userId == null) {
      throw new IllegalArgumentException("用户ID不能为空，请先登录");
    }

    int count = messageService.getUnreadCount(userId);
    return ApiResponse.success(count);
  }

  /**
   * 批量获取用户在线状态
   */
  @GetMapping("/online/status")
  public ApiResponse<Map<Long, Boolean>> getOnlineStatus(@RequestParam List<Long> userIds) {
    Map<Long, Boolean> statusMap = new HashMap<>();
    for (Long uid : userIds) {
      statusMap.put(uid, messageWebSocketHandler.isUserOnline(uid));
    }
    return ApiResponse.success(statusMap);
  }

  /**
   * 删除消息
   */
  @org.springframework.web.bind.annotation.DeleteMapping("/{messageId}")
  public ApiResponse<Boolean> deleteMessage(
      @RequestHeader(value = "X-User-Id", required = false) Long userId,
      @PathVariable Long messageId) {
    
    if (userId == null) {
      throw new IllegalArgumentException("用户ID不能为空，请先登录");
    }

    boolean success = messageService.deleteMessage(messageId, userId);
    return ApiResponse.success(success);
  }
}