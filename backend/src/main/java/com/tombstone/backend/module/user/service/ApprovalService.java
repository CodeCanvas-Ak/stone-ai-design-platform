package com.tombstone.backend.module.user.service;

import com.tombstone.backend.module.user.dto.ApprovalRequestDTO;
import com.tombstone.backend.module.user.vo.BranchApprovalVO;
import com.tombstone.backend.module.user.vo.UserApprovalVO;

import java.util.List;

/**
 * 审批服务接口
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
public interface ApprovalService {

  /**
   * 获取待审批的用户列表
   *
   * @return 待审批用户列表
   */
  List<UserApprovalVO> getPendingUsers();

  /**
   * 获取待审批的陵园列表
   *
   * @return 待审批陵园列表
   */
  List<BranchApprovalVO> getPendingBranches();

  /**
   * 审批用户（通过或拒绝）
   *
   * @param userId    用户ID
   * @param approved  是否通过（true-通过，false-拒绝）
   * @param adminId   审批管理员ID
   */
  void approveUser(Long userId, boolean approved, Long adminId);

  /**
   * 审批陵园（通过或拒绝）
   *
   * @param branchId 陵园ID
   * @param approved 是否通过（true-通过，false-拒绝）
   * @param adminId  审批管理员ID
   */
  void approveBranch(Long branchId, boolean approved, Long adminId);
}

