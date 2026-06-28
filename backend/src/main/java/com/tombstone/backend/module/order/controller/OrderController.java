package com.tombstone.backend.module.order.controller;

import com.tombstone.backend.common.response.ApiResponse;
import com.tombstone.backend.module.order.dto.OrderDTO;
import com.tombstone.backend.module.order.dto.OrderQueryDTO;
import com.tombstone.backend.module.order.dto.OrderStatusUpdateDTO;
import com.tombstone.backend.module.order.entity.Order;
import com.tombstone.backend.module.order.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 订单控制器
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@RestController
@RequestMapping("/tombstone/api/order")
@RequiredArgsConstructor
public class OrderController {

  private final OrderService orderService;

  /**
   * 保存/更新订单
   *
   * POST /tombstone/api/order/save
   * PUT /tombstone/api/order/update
   */
  @PostMapping("/save")
  public ApiResponse<Long> saveOrder(@Valid @RequestBody OrderDTO dto) {
    Long id = orderService.saveOrder(dto);
    return ApiResponse.success(id);
  }

  @PutMapping("/update")
  public ApiResponse<Void> updateOrder(@Valid @RequestBody OrderDTO dto) {
    orderService.saveOrder(dto);
    return ApiResponse.success();
  }

  /**
   * 删除订单
   *
   * DELETE /tombstone/api/order/{id}
   */
  @DeleteMapping("/{id}")
  public ApiResponse<String> deleteOrder(@PathVariable("id") Long id) {
    orderService.deleteOrder(id);
    return ApiResponse.success("successfully delete");
  }

  /**
   * 根据ID查询订单
   *
   * GET /tombstone/api/order/{id}
   */
  @GetMapping("/{id}")
  public ApiResponse<Order> getOrderById(@PathVariable("id") Long id) {
    Order order = orderService.getOrderById(id);
    return ApiResponse.success(order);
  }

  /**
   * 获取订单列表
   *
   * GET /tombstone/api/order/list
   */
  @GetMapping("/list")
  public ApiResponse<List<Order>> listOrders(
      @RequestParam(value = "customerId", required = false) Long customerId,
      @RequestParam(value = "salespersonId", required = false) Long salespersonId,
      @RequestParam(value = "status", required = false) String status,
      @RequestParam(value = "contractNo", required = false) String contractNo,
      @RequestParam(value = "familyName", required = false) String familyName,
      @RequestParam(value = "cemetery", required = false) String cemetery,
      @RequestHeader(value = "X-User-Id", required = false) Long currentUserId
  ) {
    OrderQueryDTO queryDTO = new OrderQueryDTO();
    queryDTO.setCustomerId(customerId);
    queryDTO.setSalespersonId(salespersonId);
    queryDTO.setStatus(status);
    queryDTO.setContractNo(contractNo);
    queryDTO.setFamilyName(familyName);
    queryDTO.setCemetery(cemetery);
    
    List<Order> orders = orderService.listOrders(queryDTO, currentUserId);
    return ApiResponse.success(orders);
  }

  /**
   * 更新订单状态
   *
   * PUT /tombstone/api/order/{id}/status
   */
  @PutMapping("/{id}/status")
  public ApiResponse<Void> updateOrderStatus(
      @PathVariable("id") Long id,
      @Valid @RequestBody OrderStatusUpdateDTO statusDTO,
      @RequestParam(value = "operatorId", required = false) Long operatorId
  ) {
    // TODO: 从认证信息中获取operatorId，这里暂时使用参数
    orderService.updateOrderStatus(id, statusDTO, operatorId);
    return ApiResponse.success();
  }

  /**
   * 提交订单（自动分配销售员）
   *
   * POST /tombstone/api/order/{id}/submit
   */
  @PostMapping("/{id}/submit")
  public ApiResponse<Void> submitOrder(
      @PathVariable("id") Long id,
      @RequestParam("customerId") Long customerId
  ) {
    orderService.submitOrder(id, customerId);
    return ApiResponse.success();
  }

  /**
   * 发送订单给指定销售员
   *
   * POST /tombstone/api/order/{id}/send
   */
  @PostMapping("/{id}/send")
  public ApiResponse<Void> sendOrderToSalesperson(
      @PathVariable("id") Long id,
      @RequestParam("salespersonId") Long salespersonId
  ) {
    orderService.sendOrderToSalesperson(id, salespersonId);
    return ApiResponse.success();
  }
}

