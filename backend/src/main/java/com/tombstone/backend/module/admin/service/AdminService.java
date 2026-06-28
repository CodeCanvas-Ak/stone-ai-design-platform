package com.tombstone.backend.module.admin.service;

import com.tombstone.backend.module.admin.dto.UserManageDTO;
import com.tombstone.backend.module.order.entity.Order;
import com.tombstone.backend.module.order.dto.OrderQueryDTO;
import com.tombstone.backend.module.pattern.entity.Pattern;
import com.tombstone.backend.module.user.entity.User;
import java.util.List;

/**
 * 管理员服务接口
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
public interface AdminService {

  // ========== 用户管理 ==========

  /**
   * 创建用户
   *
   * @param dto 用户数据
   * @return 用户ID
   */
  Long createUser(UserManageDTO dto);

  /**
   * 更新用户
   *
   * @param dto 用户数据
   */
  void updateUser(UserManageDTO dto);

  /**
   * 删除用户
   *
   * @param id 用户ID
   */
  void deleteUser(Long id);

  /**
   * 获取所有用户列表
   *
   * @return 用户列表
   */
  List<User> listAllUsers();

  /**
   * 根据ID获取用户
   *
   * @param id 用户ID
   * @return 用户实体
   */
  User getUserById(Long id);

  // ========== 订单管理 ==========

  /**
   * 获取所有订单列表（管理员）
   *
   * @param queryDTO 查询条件
   * @param currentUserId 当前用户ID
   * @return 订单列表
   */
  List<Order> listAllOrders(OrderQueryDTO queryDTO, Long currentUserId);

  /**
   * 更新订单状态（管理员）
   *
   * @param orderId 订单ID
   * @param status 新状态
   */
  void updateOrderStatus(Long orderId, String status);

  // ========== 模板管理 ==========

  /**
   * 创建模板（图案）
   *
   * @param pattern 图案实体
   * @return 图案ID
   */
  Long createTemplate(Pattern pattern);

  /**
   * 更新模板
   *
   * @param pattern 图案实体
   */
  void updateTemplate(Pattern pattern);

  /**
   * 删除模板
   *
   * @param id 模板ID
   */
  void deleteTemplate(Long id);

  /**
   * 获取所有模板列表
   *
   * @return 模板列表
   */
  List<Pattern> listAllTemplates();

  // ========== 邀请码管理 ==========

  /**
   * 生成注册邀请码
   *
   * @param roleType 角色类型 (admin, sales, branch)
   * @param days 有效期天数
   * @return 邀请码
   */
  String generateInviteCode(String roleType, int days);
}

