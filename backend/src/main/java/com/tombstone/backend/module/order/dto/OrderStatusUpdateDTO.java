package com.tombstone.backend.module.order.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 订单状态更新DTO
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
public class OrderStatusUpdateDTO {

  @NotBlank(message = "订单状态不能为空")
  private String status;
}

