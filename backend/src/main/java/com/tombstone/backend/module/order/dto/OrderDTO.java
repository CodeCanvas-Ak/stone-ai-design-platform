package com.tombstone.backend.module.order.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单DTO（用于创建和更新）
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
public class OrderDTO {

  private Long id;

  @JsonSerialize(using = ToStringSerializer.class)
  private Long customerId;

  @JsonSerialize(using = ToStringSerializer.class)
  private Long salespersonId;

  @NotBlank(message = "合同号不能为空")
  private String contractNo;

  private String orderDate;

  @NotBlank(message = "家族姓氏不能为空")
  private String familyName;

  private String customerName;

  private String phone;

  private String cemetery;

  private String garden;

  private String lot;

  private String space;

  private String row;

  /**
   * 产品明细 JSON 字符串
   */
  private String items;

  /**
   * 雕刻类型：flat / shaped / other
   */
  private String carvingType;

  /**
   * 刻字工艺：u-sunk / v-sunk / other
   */
  private String letteringType;

  /**
   * 是否描金/黑
   */
  private Boolean highlighting;

  /**
   * 瓷像尺寸
   */
  private String cameoSize;

  /**
   * 瓷像类型：ceramic / stainless
   */
  private String cameoType;

  /**
   * 是否有照片
   */
  private Boolean hasPhoto;

  @JsonSerialize(using = ToStringSerializer.class)
  private Long designId;

  @NotNull(message = "总金额不能为空")
  private BigDecimal totalAmount;

  private BigDecimal paidAmount;

  /**
   * 订单状态：draft / pending / processing / completed / cancelled
   */
  private String status;

  /**
   * 特殊要求/备注
   */
  private String notes;
}

