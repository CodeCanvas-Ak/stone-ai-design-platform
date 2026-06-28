package com.tombstone.backend.module.userbranchrole.controller;

import com.tombstone.backend.common.response.ApiResponse;
import com.tombstone.backend.module.user.entity.User;
import com.tombstone.backend.module.userbranchrole.dto.UserBranchRoleDTO;
import com.tombstone.backend.module.userbranchrole.entity.UserBranchRole;
import com.tombstone.backend.module.userbranchrole.service.UserBranchRoleService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户分支角色关联控制器
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@RestController
@RequestMapping("/tombstone/api/user-branch-role")
@RequiredArgsConstructor
public class UserBranchRoleController {

  private final UserBranchRoleService userBranchRoleService;

  /**
   * 为用户分配分支角色
   *
   * POST /tombstone/api/user-branch-role/assign
   */
  @PostMapping("/assign")
  public ApiResponse<Long> assignUserBranchRole(@Valid @RequestBody UserBranchRoleDTO dto) {
    Long id = userBranchRoleService.assignUserBranchRole(dto);
    return ApiResponse.success(id);
  }

  /**
   * 移除用户的分支角色
   *
   * DELETE /tombstone/api/user-branch-role/remove
   */
  @DeleteMapping("/remove")
  public ApiResponse<Void> removeUserBranchRole(
      @RequestParam("userId") Long userId,
      @RequestParam("branchId") Long branchId,
      @RequestParam("roleId") Integer roleId
  ) {
    userBranchRoleService.removeUserBranchRole(userId, branchId, roleId);
    return ApiResponse.success();
  }

  /**
   * 获取用户的所有分支角色
   *
   * GET /tombstone/api/user-branch-role/user/{userId}
   */
  @GetMapping("/user/{userId}")
  public ApiResponse<List<UserBranchRole>> getUserBranchRoles(@PathVariable("userId") Long userId) {
    List<UserBranchRole> roles = userBranchRoleService.getUserBranchRoles(userId);
    return ApiResponse.success(roles);
  }

  /**
   * 获取用户在指定分支的角色
   *
   * GET /tombstone/api/user-branch-role/user-branch
   */
  @GetMapping("/user-branch")
  public ApiResponse<List<UserBranchRole>> getUserBranchRolesByBranch(
      @RequestParam("userId") Long userId,
      @RequestParam("branchId") Long branchId
  ) {
    List<UserBranchRole> roles = userBranchRoleService.getUserBranchRolesByBranch(userId, branchId);
    return ApiResponse.success(roles);
  }

  /**
   * 获取分支的所有用户角色
   *
   * GET /tombstone/api/user-branch-role/branch/{branchId}
   */
  @GetMapping("/branch/{branchId}")
  public ApiResponse<List<UserBranchRole>> getBranchUserRoles(@PathVariable("branchId") Long branchId) {
    List<UserBranchRole> roles = userBranchRoleService.getBranchUserRoles(branchId);
    return ApiResponse.success(roles);
  }

  /**
   * 获取当前用户的潜在销售顾问列表
   *
   * GET /tombstone/api/user-branch-role/my-sales-advisors
   */
  @GetMapping("/my-sales-advisors")
  public ApiResponse<List<User>> getMySalesAdvisors(@RequestHeader("X-User-Id") Long currentUserId) {
    List<User> users = userBranchRoleService.getMySalesAdvisors(currentUserId);
    return ApiResponse.success(users);
  }

  /**
   * 获取销售员名下的所有客户列表
   *
   * GET /tombstone/api/user-branch-role/my-customers
   */
  @GetMapping("/my-customers")
  public ApiResponse<List<User>> getMyCustomers(@RequestHeader("X-User-Id") Long currentUserId) {
    List<User> users = userBranchRoleService.getMyCustomers(currentUserId);
    return ApiResponse.success(users);
  }
}

