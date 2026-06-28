package com.tombstone.backend.module.order.dto;

import lombok.Data;

/**
 * 订单查询DTO
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
public class OrderQueryDTO {

  /**
   * 客户ID（用于过滤）
   */
  private Long customerId;

  /**
   * 销售员ID（用于过滤）
   */
  private Long salespersonId;

  /**
   * 订单状态（用于过滤）
   */
  private String status;

  /**
   * 合同号（用于搜索）
   */
  private String contractNo;

  /**
   * 家族姓氏（用于搜索）
   */
  private String familyName;

  /**
   * 陵园（用于搜索）
   */
  private String cemetery;
}

