package com.tombstone.backend.module.message.entity;

import java.io.Serial;
import java.io.Serializable;
import java.time.OffsetDateTime;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import lombok.Data;

/**
 * 消息实体类
 */
@Data
@TableName("messages")
public class Message implements Serializable {

  @Serial
  private static final long serialVersionUID = 1L;

  /**
   * 主键ID
   */
  @TableId(type = IdType.ASSIGN_ID)
  @JsonSerialize(using = ToStringSerializer.class)
  private Long id;

  /**
   * 发送者ID
   */
  @JsonSerialize(using = ToStringSerializer.class)
  private Long senderId;

  /**
   * 接收者ID
   */
  @JsonSerialize(using = ToStringSerializer.class)
  private Long receiverId;

  /**
   * 消息内容
   */
  private String content;

  /**
   * 消息类型：user_request / sales_response / system_notice
   */
  private String type;

  /**
   * 消息状态：unread / read
   */
  private String status;

  /**
   * 关联的订单ID（可选）
   */
  @JsonSerialize(using = ToStringSerializer.class)
  private Long relatedOrderId;

  /**
   * 创建时间
   */
  @TableField(value = "create_time", fill = FieldFill.INSERT)
  private OffsetDateTime createTime;

  /**
   * 更新时间
   */
  @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
  private OffsetDateTime updateTime;
}