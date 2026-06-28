package com.tombstone.backend.module.role.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 角色实体类
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
@TableName("roles")
public class Role implements Serializable {

  @Serial
  private static final long serialVersionUID = 1L;

  /**
   * 角色ID（自增）
   */
  @TableId(type = IdType.AUTO)
  private Integer id;

  /**
   * 角色名称（唯一）
   */
  private String name;

  /**
   * 角色描述
   */
  private String description;
}

