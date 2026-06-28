package com.tombstone.backend.module.branch.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import java.time.OffsetDateTime;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 陵园/分支实体类
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
@TableName("branches")
public class Branch implements Serializable {

  @Serial
  private static final long serialVersionUID = 1L;

  /**
   * 分支ID
   */
  @TableId(type = IdType.ASSIGN_ID)
  @JsonSerialize(using = ToStringSerializer.class)
  private Long id;

  /**
   * 名称
   */
  private String name;

  /**
   * 地区
   */
  private String region;

  /**
   * 规则
   */
  private String regulation;

  /**
   * 管理员ID（外键关联 users.id）
   */
  @JsonSerialize(using = ToStringSerializer.class)
  private Long managerId;

  /**
   * 详细地址
   */
  private String address;

  /**
   * 墓碑数量
   */
  private Integer tombstoneCount;

  /**
   * 联系方式
   */
  private String contactPhone;

  /**
   * 联系人
   */
  private String contactPerson;

  /**
   * 状态：0-待审批，1-已审批，2-已拒绝
   */
  private Integer status;

  /**
   * 创建时间
   */
  @TableField(value = "created_at", fill = FieldFill.INSERT)
  private OffsetDateTime createTime;

  /**
   * 更新时间
   */
  @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
  private OffsetDateTime updateTime;
}

