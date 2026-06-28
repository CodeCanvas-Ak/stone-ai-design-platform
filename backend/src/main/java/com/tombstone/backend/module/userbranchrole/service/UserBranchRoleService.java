package com.tombstone.backend.module.userbranchrole.service;

import com.tombstone.backend.module.user.entity.User;
import com.tombstone.backend.module.userbranchrole.dto.UserBranchRoleDTO;
import com.tombstone.backend.module.userbranchrole.entity.UserBranchRole;
import java.util.List;

/**
 * 用户分支角色关联服务接口
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
public interface UserBranchRoleService {

  /**
   * 为用户分配分支角色
   *
   * @param dto 用户分支角色数据
   * @return 关联ID
   */
  Long assignUserBranchRole(UserBranchRoleDTO dto);

  /**
   * 移除用户的分支角色
   *
   * @param userId 用户ID
   * @param branchId 分支ID
   * @param roleId 角色ID
   */
  void removeUserBranchRole(Long userId, Long branchId, Integer roleId);

  /**
   * 获取用户的所有分支角色
   *
   * @param userId 用户ID
   * @return 用户分支角色列表
   */
  List<UserBranchRole> getUserBranchRoles(Long userId);

  /**
   * 获取用户在指定分支的角色
   *
   * @param userId 用户ID
   * @param branchId 分支ID
   * @return 用户分支角色列表
   */
  List<UserBranchRole> getUserBranchRolesByBranch(Long userId, Long branchId);

  /**
   * 获取分支的所有用户角色
   *
   * @param branchId 分支ID
   * @return 用户分支角色列表
   */
  List<UserBranchRole> getBranchUserRoles(Long branchId);

  /**
   * 获取当前用户的潜在销售顾问列表
   * （基于当前用户所在分支下的所有销售员）
   *
   * @param currentUserId 当前用户ID
   * @return 销售员用户列表
   */
  List<User> getMySalesAdvisors(Long currentUserId);

  /**
   * 获取销售员名下的所有客户列表
   * （基于销售员所在分支下的所有普通用户）
   *
   * @param salespersonId 销售员ID
   * @return 客户用户列表
   */
  List<User> getMyCustomers(Long salespersonId);
}

