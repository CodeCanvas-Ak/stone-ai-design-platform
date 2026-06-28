package com.tombstone.backend.module.message.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.tombstone.backend.module.message.dto.CreateMessageDTO;
import com.tombstone.backend.module.message.entity.Message;
import com.tombstone.backend.module.message.mapper.MessageMapper;
import com.tombstone.backend.module.message.service.MessageService;
import com.tombstone.backend.module.message.vo.MessageVO;
import com.tombstone.backend.module.message.websocket.MessageWebSocketHandler;
import com.tombstone.backend.module.user.entity.User;
import com.tombstone.backend.module.user.mapper.UserMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 消息服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

  private final MessageMapper messageMapper;
  private final UserMapper userMapper;
  private final RedisTemplate<String, Object> redisTemplate;
  private final MessageWebSocketHandler messageWebSocketHandler;

  @Override
  @Transactional
  public MessageVO sendMessage(Long senderId, CreateMessageDTO dto) {
    // 创建消息实体
    Message message = new Message();
    message.setSenderId(senderId);
    message.setReceiverId(dto.getReceiverId());
    message.setContent(dto.getContent());
    message.setType(dto.getType());
    message.setStatus("unread");
    message.setRelatedOrderId(dto.getRelatedOrderId());

    // 保存到数据库
    int rows = messageMapper.insert(message);
    log.info("Message saved to DB. rows={}, id={}, senderId={}, receiverId={}", 
        rows, message.getId(), senderId, dto.getReceiverId());

    // 转换为VO
    MessageVO vo = convertToVO(message);

    // 发布消息到Redis，通知接收者
    try {
      String channel = "message:user:" + dto.getReceiverId();
      redisTemplate.convertAndSend(channel, vo);
      log.info("消息已发送到Redis: channel={}", channel);
    } catch (Exception e) {
      log.error("Redis发布消息失败，但不影响消息保存", e);
    }

    return vo;
  }

  @Override
  public List<MessageVO> getMessages(Long userId) {
    // 查询当前用户作为发送者或接收者的所有消息
    LambdaQueryWrapper<Message> queryWrapper = new LambdaQueryWrapper<>();
    queryWrapper.and(wrapper -> 
        wrapper.eq(Message::getSenderId, userId)
               .or()
               .eq(Message::getReceiverId, userId)
    );
    queryWrapper.orderByAsc(Message::getCreateTime);

    List<Message> messages = messageMapper.selectList(queryWrapper);
    return messages.stream()
        .map(this::convertToVO)
        .collect(Collectors.toList());
  }

  @Override
  @Transactional
  public boolean markAsRead(Long messageId, Long userId) {
    // 只能标记自己作为接收者的消息为已读
    LambdaUpdateWrapper<Message> updateWrapper = new LambdaUpdateWrapper<>();
    updateWrapper.eq(Message::getId, messageId)
                 .eq(Message::getReceiverId, userId)
                 .set(Message::getStatus, "read");

    int rows = messageMapper.update(null, updateWrapper);
    return rows > 0;
  }

  @Override
  public int getUnreadCount(Long userId) {
    // 更新用户在线状态
    messageWebSocketHandler.userOnline(userId);

    LambdaQueryWrapper<Message> queryWrapper = new LambdaQueryWrapper<>();
    queryWrapper.eq(Message::getReceiverId, userId)
                .eq(Message::getStatus, "unread");

    return Math.toIntExact(messageMapper.selectCount(queryWrapper));
  }

  @Override
  @Transactional
  public boolean deleteMessage(Long messageId, Long userId) {
    // 只能删除自己发送或接收的消息
    LambdaQueryWrapper<Message> queryWrapper = new LambdaQueryWrapper<>();
    queryWrapper.eq(Message::getId, messageId)
                .and(wrapper -> 
                    wrapper.eq(Message::getSenderId, userId)
                           .or()
                           .eq(Message::getReceiverId, userId)
                );
    
    // 这里做物理删除，实际项目中可能建议逻辑删除
    int rows = messageMapper.delete(queryWrapper);
    return rows > 0;
  }

  /**
   * 转换为VO
   */
  private MessageVO convertToVO(Message message) {
    MessageVO vo = new MessageVO();
    BeanUtils.copyProperties(message, vo);
    vo.setCreatedAt(message.getCreateTime());
    vo.setUpdatedAt(message.getUpdateTime());

    // 获取发送者名称
    User sender = userMapper.selectById(message.getSenderId());
    if (sender != null) {
      vo.setSenderName(sender.getAccount());
    }

    return vo;
  }
}