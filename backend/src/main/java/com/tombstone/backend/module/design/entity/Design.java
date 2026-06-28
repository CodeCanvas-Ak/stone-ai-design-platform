package com.tombstone.backend.module.design.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import java.time.OffsetDateTime;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
/**
 * 这个类是：
 *
 * @author: song sing
 * @date: 2025/11/23 13:58
 * @version: 1.0
 */


/**
 * 设计主表实体类
 *
 * 对应表：design
 */
@Data
@TableName("design")
public class Design implements Serializable {

  @Serial
  private static final long serialVersionUID = 1L;

  /**
   * 主键ID，对应 BIGSERIAL
   */
  @TableId(type = IdType.ASSIGN_ID)
  @JsonSerialize(using = ToStringSerializer.class)
  private Long id;

  /**
   * 设计名称，对应 name
   */
  private String name;

  /**
   * 创建者ID，对应 creator_id（外键关联 users.id）
   */
  @JsonSerialize(using = ToStringSerializer.class)
  private Long creatorId;

  /**
   * 设计状态，对应 status（draft / designing / finished / archived 等）
   */
  private String status;

  /**
   * 设计配置 JSON，对应 config JSONB
   * 建议存前端生成的 JSON 字符串
   */
  private String config;

  /**
   * 是否为模板
   */
  private Boolean isTemplate;

  /**
   * 创建时间，对应 created_at
   * 由数据库默认值 + MyBatis-Plus 自动填充
   */
  @TableField(value = "created_at",fill = FieldFill.INSERT)
  private OffsetDateTime createTime;

  /**
   * 更新时间，对应 updated_at
   * 由数据库默认值 + MyBatis-Plus 自动填充
   */
  @TableField(value = "updated_at",fill = FieldFill.INSERT_UPDATE)
  private OffsetDateTime updateTime;

  /**
   * 缩略图（非数据库字段，仅用于列表展示）
   */
  @TableField(exist = false)
  private String thumbnail;
}
