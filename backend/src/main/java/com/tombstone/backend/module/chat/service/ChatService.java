package com.tombstone.backend.module.chat.service;

import com.tombstone.backend.module.chat.dto.ChatRequestDTO;
import com.tombstone.backend.module.chat.vo.ChatResponseVO;

/**
 * 聊天服务接口
 *
 * @author: song sing
 * @date: 2026/1/6
 * @version: 1.0
 */
public interface ChatService {

  /**
   * 发送聊天消息
   *
   * @param dto 聊天请求DTO
   * @return 聊天响应VO
   */
  ChatResponseVO sendMessage(ChatRequestDTO dto);
}

