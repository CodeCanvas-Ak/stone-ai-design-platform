package com.tombstone.backend.module.chat.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tombstone.backend.common.response.ApiResponse;
import com.tombstone.backend.module.chat.dto.ChatRequestDTO;
import com.tombstone.backend.module.chat.service.ChatService;
import com.tombstone.backend.module.chat.vo.ChatResponseVO;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 聊天控制器
 *
 * @author: song sing
 * @date: 2026/1/6
 * @version: 1.0
 */
@RestController
@RequestMapping("/tombstone/api/chat")
@RequiredArgsConstructor
public class ChatController {

  private final ChatService chatService;

  /**
   * 发送聊天消息
   *
   * POST /tombstone/api/chat/send
   */
  @PostMapping("/send")
  public ApiResponse<ChatResponseVO> sendMessage(@Valid @RequestBody ChatRequestDTO dto) {
    ChatResponseVO response = chatService.sendMessage(dto);
    return ApiResponse.success(response);
  }
}

