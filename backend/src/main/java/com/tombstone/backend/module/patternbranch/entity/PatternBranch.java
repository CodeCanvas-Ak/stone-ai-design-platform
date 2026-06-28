package com.tombstone.backend.module.patternbranch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 图案分支关联实体类（素材陵园权限）
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
@TableName("pattern_branches")
public class PatternBranch implements Serializable {

  @Serial
  private static final long serialVersionUID = 1L;

  /**
   * 主键ID
   */
  @TableId(type = IdType.ASSIGN_ID)
  @JsonSerialize(using = ToStringSerializer.class)
  private Long id;

  /**
   * 图案ID（外键关联 pattern.id）
   */
  @JsonSerialize(using = ToStringSerializer.class)
  private Long patternId;

  /**
   * 分支ID（外键关联 branches.id）
   */
  @JsonSerialize(using = ToStringSerializer.class)
  private Long branchId;
}

