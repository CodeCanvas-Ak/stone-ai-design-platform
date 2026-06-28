package com.tombstone.backend.module.branch.service;

import com.tombstone.backend.module.branch.dto.BranchDTO;
import com.tombstone.backend.module.branch.entity.Branch;
import java.util.List;

/**
 * 分支服务接口
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
public interface BranchService {

  /**
   * 创建分支
   *
   * @param dto 分支数据
   * @return 分支ID
   */
  Long createBranch(BranchDTO dto);

  /**
   * 更新分支
   *
   * @param dto 分支数据
   */
  void updateBranch(BranchDTO dto);

  /**
   * 删除分支
   *
   * @param id 分支ID
   */
  void deleteBranch(Long id);

  /**
   * 根据ID获取分支
   *
   * @param id 分支ID
   * @return 分支实体
   */
  Branch getBranchById(Long id);

  /**
   * 获取所有分支列表
   *
   * @return 分支列表
   */
  List<Branch> listAllBranches();

  /**
   * 根据用户ID获取该用户管理的分支列表
   *
   * @param userId 用户ID
   * @return 分支列表
   */
  List<Branch> listBranchesByManagerId(Long userId);

  /**
   * 根据销售员ID获取该销售员负责的分支列表
   *
   * @param salespersonId 销售员ID
   * @return 分支列表
   */
  List<Branch> listBranchesBySalespersonId(Long salespersonId);
}

