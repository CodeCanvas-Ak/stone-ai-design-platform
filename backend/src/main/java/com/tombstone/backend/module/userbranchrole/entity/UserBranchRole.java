package com.tombstone.backend.module.userbranchrole.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户分支角色关联实体类（跨分支授权）
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
@TableName("user_branch_roles")
public class UserBranchRole implements Serializable {

  @Serial
  private static final long serialVersionUID = 1L;

  /**
   * 主键ID
   */
  @TableId(type = IdType.ASSIGN_ID)
  @JsonSerialize(using = ToStringSerializer.class)
  private Long id;

  /**
   * 用户ID（外键关联 users.id）
   */
  @JsonSerialize(using = ToStringSerializer.class)
  private Long userId;

  /**
   * 分支ID（外键关联 branches.id）
   */
  @JsonSerialize(using = ToStringSerializer.class)
  private Long branchId;

  /**
   * 角色ID（外键关联 roles.id）
   */
  private Integer roleId;
}

