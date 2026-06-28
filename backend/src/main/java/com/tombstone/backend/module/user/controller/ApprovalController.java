package com.tombstone.backend.module.user.controller;

import com.tombstone.backend.common.annotation.RateLimit;
import com.tombstone.backend.common.response.ApiResponse;
import com.tombstone.backend.module.user.dto.ApprovalRequestDTO;
import com.tombstone.backend.module.user.service.ApprovalService;
import com.tombstone.backend.module.user.vo.BranchApprovalVO;
import com.tombstone.backend.module.user.vo.UserApprovalVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 审批相关接口控制器
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@RestController
@RequestMapping("/tombstone/api/approval")
@RequiredArgsConstructor
public class ApprovalController {

  private final ApprovalService approvalService;

  /**
   * 获取待审批的用户列表
   * 路径：GET /tombstone/api/approval/users/pending
   *
   * @param adminId 管理员ID（从请求头获取，实际应从JWT Token中解析）
   */
  @GetMapping("/users/pending")
  public ApiResponse<List<UserApprovalVO>> getPendingUsers(
      @RequestHeader(value = "X-User-Id", required = false) Long adminId) {
    
    // TODO: 验证管理员权限
    List<UserApprovalVO> users = approvalService.getPendingUsers();
    return ApiResponse.success(users);
  }

  /**
   * 获取待审批的陵园列表
   * 路径：GET /tombstone/api/approval/branches/pending
   *
   * @param adminId 管理员ID（从请求头获取，实际应从JWT Token中解析）
   */
  @GetMapping("/branches/pending")
  public ApiResponse<List<BranchApprovalVO>> getPendingBranches(
      @RequestHeader(value = "X-User-Id", required = false) Long adminId) {
    
    // TODO: 验证管理员权限
    List<BranchApprovalVO> branches = approvalService.getPendingBranches();
    return ApiResponse.success(branches);
  }

  /**
   * 审批用户
   * 路径：POST /tombstone/api/approval/users
   *
   * @param dto     审批请求
   * @param adminId 管理员ID（从请求头获取，实际应从JWT Token中解析）
   */
  @PostMapping("/users")
  @RateLimit(window = 60, maxRequests = 20)
  public ApiResponse<Void> approveUser(
      @Valid @RequestBody ApprovalRequestDTO dto,
      @RequestHeader(value = "X-User-Id", required = false) Long adminId) {

    if (adminId == null) {
      throw new IllegalArgumentException("管理员ID不能为空");
    }

    approvalService.approveUser(dto.getId(), dto.getApproved(), adminId);
    return ApiResponse.success();
  }

  /**
   * 审批陵园
   * 路径：POST /tombstone/api/approval/branches
   *
   * @param dto     审批请求
   * @param adminId 管理员ID（从请求头获取，实际应从JWT Token中解析）
   */
  @PostMapping("/branches")
  @RateLimit(window = 60, maxRequests = 20)
  public ApiResponse<Void> approveBranch(
      @Valid @RequestBody ApprovalRequestDTO dto,
      @RequestHeader(value = "X-User-Id", required = false) Long adminId) {

    if (adminId == null) {
      throw new IllegalArgumentException("管理员ID不能为空");
    }

    approvalService.approveBranch(dto.getId(), dto.getApproved(), adminId);
    return ApiResponse.success();
  }
}

