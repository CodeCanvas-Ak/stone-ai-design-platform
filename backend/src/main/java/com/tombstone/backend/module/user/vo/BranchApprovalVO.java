package com.tombstone.backend.module.user.vo;

import lombok.Data;

import java.time.OffsetDateTime;

/**
 * 陵园审批视图对象
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
public class BranchApprovalVO {

  private Long id;
  private String name;
  private String address;
  private String region;
  private Integer tombstoneCount;
  private String contactPhone;
  private String contactPerson;
  private Long managerId;
  private String managerAccount;
  private Integer status;
  private OffsetDateTime createTime;
}

