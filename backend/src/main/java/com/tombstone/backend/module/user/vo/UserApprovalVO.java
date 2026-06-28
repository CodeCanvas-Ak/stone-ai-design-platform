package com.tombstone.backend.module.user.vo;

import lombok.Data;

import java.time.OffsetDateTime;

/**
 * 用户审批视图对象
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
public class UserApprovalVO {

  private Long id;
  private String account;
  private String email;
  private String phone;
  private Integer role;
  private Integer status;
  private Long branchId;
  private OffsetDateTime createTime;
}

