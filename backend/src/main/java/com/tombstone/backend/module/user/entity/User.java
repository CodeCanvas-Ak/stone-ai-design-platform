package com.tombstone.backend.module.user.entity;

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
 * @author: song sing
 * @date: 2025/11/19 13:28
 * @version: 1.0
 */


@Data
@TableName("users")
public class User implements Serializable {

  @Serial
  private static final long serialVersionUID = 1L;

  @TableId(type = IdType.ASSIGN_ID)
  @com.fasterxml.jackson.databind.annotation.JsonSerialize(using = com.fasterxml.jackson.databind.ser.std.ToStringSerializer.class)
  private Long id;

  private String account;

  private String password;

  private String email;

  private String phone;

  private String locale;

  // 系统角色（ 自定义,用数字表示 ）
  // 1: 普通用户, 2: 管理员, 3: 销售员, 4: 陵园管理员, 5: 超级用户
  private Integer role;

  /**
   * 用户状态
   * 0: 待审批（pending）
   * 1: 已审批（approved）
   * 2: 已拒绝（rejected）
   * 默认：普通用户为1（已审批），特殊角色为0（待审批）
   */
  private Integer status;

  /**
   * 绑定陵园ID（销售员和陵园管理员需要）
   */
  private Long branchId;

  /**
   * 用户头像URL
   * 存储在对象存储（OBS/MinIO）中的访问路径
   */
  private String avatarUrl;

  // 自动插入创建时间
  @TableField(value = "create_time", fill = FieldFill.INSERT)
  private OffsetDateTime createTime;

  // 自动插入更新时间
  @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
  private OffsetDateTime updateTime;
}
