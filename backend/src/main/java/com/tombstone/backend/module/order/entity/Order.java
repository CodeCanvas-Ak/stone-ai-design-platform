package com.tombstone.backend.module.order.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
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
 * 订单实体类
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
@TableName("orders")
public class Order implements Serializable {

  @Serial
  private static final long serialVersionUID = 1L;

  /**
   * 主键ID
   */
  @TableId(type = IdType.ASSIGN_ID)
  @JsonSerialize(using = ToStringSerializer.class)
  private Long id;

  /**
   * 客户ID（外键关联 users.id）
   */
  @JsonSerialize(using = ToStringSerializer.class)
  private Long customerId;

  /**
   * 销售员ID（外键关联 users.id）
   */
  @JsonSerialize(using = ToStringSerializer.class)
  private Long salespersonId;

  /**
   * 客户用户名（非数据库字段，用于展示）
   */
  @TableField(exist = false)
  private String customerAccount;

  /**
   * 销售员用户名（非数据库字段，用于展示）
   */
  @TableField(exist = false)
  private String salespersonAccount;

  /**
   * 合同号
   */
  private String contractNo;

  /**
   * 订单日期
   */
  private String orderDate;

  /**
   * 家族姓氏
   */
  private String familyName;

  /**
   * 客户姓名
   */
  private String customerName;

  /**
   * 联系电话
   */
  private String phone;

  /**
   * 陵园
   */
  private String cemetery;

  /**
   * 园区
   */
  private String garden;

  /**
   * 区域
   */
  private String lot;

  /**
   * 墓位
   */
  private String space;

  /**
   * 排号
   */
  private String row;

  /**
   * 产品明细 JSON（包含 Tablet, Base, Vase, Bench 等）
   * 格式：[{"type":"tablet","description":"...","color":"...","size":"...","price":...}]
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

  /**
   * 关联的设计ID（外键关联 design.id）
   */
  @JsonSerialize(using = ToStringSerializer.class)
  private Long designId;

  /**
   * 总金额
   */
  private java.math.BigDecimal totalAmount;

  /**
   * 已付金额
   */
  private java.math.BigDecimal paidAmount;

  /**
   * 订单状态：draft / pending / processing / completed / cancelled
   */
  private String status;

  /**
   * 特殊要求/备注
   */
  private String notes;

  /**
   * 创建时间
   */
  @TableField(value = "create_time", fill = FieldFill.INSERT)
  private OffsetDateTime createTime;

  /**
   * 更新时间
   */
  @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
  private OffsetDateTime updateTime;
}

