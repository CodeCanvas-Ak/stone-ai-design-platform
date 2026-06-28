package com.tombstone.backend.module.user.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * 用户历史密码记录实体
 * 用于防止用户使用最近使用过的密码
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
@TableName("password_history")
public class PasswordHistory implements Serializable {

  @Serial
  private static final long serialVersionUID = 1L;

  @TableId(type = IdType.ASSIGN_ID)
  @com.fasterxml.jackson.databind.annotation.JsonSerialize(using = com.fasterxml.jackson.databind.ser.std.ToStringSerializer.class)
  private Long id;

  /**
   * 用户ID
   */
  private Long userId;

  /**
   * 密码哈希值（BCrypt加密后的密码）
   */
  private String passwordHash;

  /**
   * 创建时间（密码使用时间）
   */
  @TableField(value = "create_time", fill = FieldFill.INSERT)
  private OffsetDateTime createTime;
}

