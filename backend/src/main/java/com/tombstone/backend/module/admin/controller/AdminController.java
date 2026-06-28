package com.tombstone.backend.module.admin.controller;

import com.tombstone.backend.common.response.ApiResponse;
import com.tombstone.backend.module.admin.dto.InviteCodeGenerateDTO;
import com.tombstone.backend.module.admin.dto.UserManageDTO;
import com.tombstone.backend.module.admin.service.AdminService;
import com.tombstone.backend.module.order.dto.OrderQueryDTO;
import com.tombstone.backend.module.order.entity.Order;
import com.tombstone.backend.module.pattern.entity.Pattern;
import com.tombstone.backend.module.user.entity.User;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员控制器
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@RestController
@RequestMapping("/tombstone/api/admin")
@RequiredArgsConstructor
public class AdminController {

  private final AdminService adminService;

  // ========== 用户管理 ==========

  /**
   * 创建用户
   *
   * POST /tombstone/api/admin/user/create
   */
  @PostMapping("/user/create")
  public ApiResponse<Long> createUser(@Valid @RequestBody UserManageDTO dto) {
    Long id = adminService.createUser(dto);
    return ApiResponse.success(id);
  }

  /**
   * 更新用户
   *
   * PUT /tombstone/api/admin/user/update
   */
  @PutMapping("/user/update")
  public ApiResponse<Void> updateUser(@Valid @RequestBody UserManageDTO dto) {
    adminService.updateUser(dto);
    return ApiResponse.success();
  }

  /**
   * 删除用户
   *
   * DELETE /tombstone/api/admin/user/{id}
   */
  @DeleteMapping("/user/{id}")
  public ApiResponse<String> deleteUser(@PathVariable("id") Long id) {
    adminService.deleteUser(id);
    return ApiResponse.success("successfully delete");
  }

  /**
   * 获取所有用户列表
   *
   * GET /tombstone/api/admin/user/list
   */
  @GetMapping("/user/list")
  public ApiResponse<List<User>> listAllUsers() {
    List<User> users = adminService.listAllUsers();
    return ApiResponse.success(users);
  }

  /**
   * 根据ID获取用户
   *
   * GET /tombstone/api/admin/user/{id}
   */
  @GetMapping("/user/{id}")
  public ApiResponse<User> getUserById(@PathVariable("id") Long id) {
    User user = adminService.getUserById(id);
    return ApiResponse.success(user);
  }

  // ========== 订单管理 ==========

  /**
   * 获取所有订单列表
   *
   * GET /tombstone/api/admin/order/list
   */
  @GetMapping("/order/list")
  public ApiResponse<List<Order>> listAllOrders(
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
    
    List<Order> orders = adminService.listAllOrders(queryDTO, currentUserId);
    return ApiResponse.success(orders);
  }

  /**
   * 更新订单状态
   *
   * PUT /tombstone/api/admin/order/{id}/status
   */
  @PutMapping("/order/{id}/status")
  public ApiResponse<Void> updateOrderStatus(
      @PathVariable("id") Long id,
      @RequestParam("status") String status
  ) {
    adminService.updateOrderStatus(id, status);
    return ApiResponse.success();
  }

  // ========== 模板管理 ==========

  /**
   * 创建模板
   *
   * POST /tombstone/api/admin/template/create
   */
  @PostMapping("/template/create")
  public ApiResponse<Long> createTemplate(@Valid @RequestBody Pattern pattern) {
    Long id = adminService.createTemplate(pattern);
    return ApiResponse.success(id);
  }

  /**
   * 更新模板
   *
   * PUT /tombstone/api/admin/template/update
   */
  @PutMapping("/template/update")
  public ApiResponse<Void> updateTemplate(@Valid @RequestBody Pattern pattern) {
    adminService.updateTemplate(pattern);
    return ApiResponse.success();
  }

  /**
   * 删除模板
   *
   * DELETE /tombstone/api/admin/template/{id}
   */
  @DeleteMapping("/template/{id}")
  public ApiResponse<String> deleteTemplate(@PathVariable("id") Long id) {
    adminService.deleteTemplate(id);
    return ApiResponse.success("successfully delete");
  }

  /**
   * 获取所有模板列表
   *
   * GET /tombstone/api/admin/template/list
   */
  @GetMapping("/template/list")
  public ApiResponse<List<Pattern>> listAllTemplates() {
    List<Pattern> templates = adminService.listAllTemplates();
    return ApiResponse.success(templates);
  }

  // ========== 邀请码管理 ==========

  /**
   * 生成邀请码
   *
   * POST /tombstone/api/admin/invite/generate
   */
  @PostMapping("/invite/generate")
  public ApiResponse<String> generateInviteCode(@Valid @RequestBody InviteCodeGenerateDTO dto) {
    String code = adminService.generateInviteCode(dto.getRoleType(), dto.getDays());
    return ApiResponse.success(code);
  }
}

