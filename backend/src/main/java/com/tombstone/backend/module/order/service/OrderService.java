package com.tombstone.backend.module.order.service;

import com.tombstone.backend.module.order.dto.OrderDTO;
import com.tombstone.backend.module.order.dto.OrderQueryDTO;
import com.tombstone.backend.module.order.dto.OrderStatusUpdateDTO;
import com.tombstone.backend.module.order.entity.Order;
import java.util.List;

/**
 * 订单服务接口
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
public interface OrderService {

  /**
   * 保存订单（新建或更新）
   *
   * @param dto 订单数据
   * @return 订单ID
   */
  Long saveOrder(OrderDTO dto);

  /**
   * 删除订单
   *
   * @param id 订单ID
   */
  void deleteOrder(Long id);

  /**
   * 根据ID查询订单
   *
   * @param id 订单ID
   * @return 订单实体
   */
  Order getOrderById(Long id);

  /**
   * 获取订单列表
   *
   * @param queryDTO 查询条件
   * @param currentUserId 当前用户ID
   * @return 订单列表
   */
  List<Order> listOrders(OrderQueryDTO queryDTO, Long currentUserId);

  /**
   * 更新订单状态
   *
   * @param orderId 订单ID
   * @param statusDTO 状态更新数据
   * @param operatorId 操作者ID
   */
  void updateOrderStatus(Long orderId, OrderStatusUpdateDTO statusDTO, Long operatorId);

  /**
   * 提交订单（自动分配销售员）
   *
   * @param orderId 订单ID
   * @param customerId 客户ID
   */
  void submitOrder(Long orderId, Long customerId);

  /**
   * 发送订单给指定销售员
   *
   * @param orderId 订单ID
   * @param salespersonId 销售员ID
   */
  void sendOrderToSalesperson(Long orderId, Long salespersonId);
}

