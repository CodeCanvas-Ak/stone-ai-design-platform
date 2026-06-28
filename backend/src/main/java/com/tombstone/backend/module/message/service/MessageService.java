package com.tombstone.backend.module.message.service;

import java.util.List;

import com.tombstone.backend.module.message.dto.CreateMessageDTO;
import com.tombstone.backend.module.message.vo.MessageVO;

/**
 * 消息服务接口
 */
public interface MessageService {

  /**
   * 发送消息
   */
  MessageVO sendMessage(Long senderId, CreateMessageDTO dto);

  /**
   * 获取用户的消息列表
   */
  List<MessageVO> getMessages(Long userId);

  /**
   * 标记消息为已读
   */
  boolean markAsRead(Long messageId, Long userId);

  /**
   * 获取未读消息数量
   */
  int getUnreadCount(Long userId);

  /**
   * 删除消息
   */
  boolean deleteMessage(Long messageId, Long userId);
}