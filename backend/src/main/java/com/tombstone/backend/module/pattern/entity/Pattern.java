package com.tombstone.backend.module.pattern.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.OffsetDateTime;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 这个类是：
 *
 * @author: eric zhang
 * @date: 2025/11/23
 * @version: 1.0
 */

/**
 * 图案资源实体类
 *
 * 对应表：patterns
 */
@Data
@TableName("pattern")
public class Pattern implements Serializable {

  @Serial
  private static final long serialVersionUID = 1L;

  /**
   * 主键ID，对应 BIGSERIAL
   */
  @TableId(type = IdType.ASSIGN_ID)
  private Long id;

  /**
   * 名称，对应 name
   */
  private String name;

  /**
   * 类别，对应 category
   */
  private String category;

  /**
   * 图片地址，对应 image_url
   */
  private String imageUrl;

  /**
   * 上传者ID，对应 created_by（外键关联 users.id）
   */
  private Long createdBy;

  /**
   * 创建时间，对应 created_at
   * 由数据库默认值 + MyBatis-Plus 自动填充
   */
  @TableField(value = "created_at",fill = FieldFill.INSERT)
  private OffsetDateTime createTime;
}

