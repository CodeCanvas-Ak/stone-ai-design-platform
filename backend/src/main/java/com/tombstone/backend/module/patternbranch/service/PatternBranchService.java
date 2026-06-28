package com.tombstone.backend.module.patternbranch.service;

import com.tombstone.backend.module.patternbranch.entity.PatternBranch;
import java.util.List;

/**
 * 图案分支关联服务接口
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
public interface PatternBranchService {

  /**
   * 为图案分配可用的分支
   *
   * @param patternId 图案ID
   * @param branchId 分支ID
   * @return 关联ID
   */
  Long assignPatternBranch(Long patternId, Long branchId);

  /**
   * 移除图案的分支权限
   *
   * @param patternId 图案ID
   * @param branchId 分支ID
   */
  void removePatternBranch(Long patternId, Long branchId);

  /**
   * 批量设置图案的分支权限（先删除旧的，再添加新的）
   *
   * @param patternId 图案ID
   * @param branchIds 分支ID列表
   */
  void setPatternBranches(Long patternId, List<Long> branchIds);

  /**
   * 获取图案的所有可用分支
   *
   * @param patternId 图案ID
   * @return 图案分支关联列表
   */
  List<PatternBranch> getPatternBranches(Long patternId);

  /**
   * 获取分支的所有可用图案
   *
   * @param branchId 分支ID
   * @return 图案分支关联列表
   */
  List<PatternBranch> getBranchPatterns(Long branchId);

  /**
   * 检查图案是否在指定分支可用
   *
   * @param patternId 图案ID
   * @param branchId 分支ID
   * @return 是否可用
   */
  boolean isPatternAvailableInBranch(Long patternId, Long branchId);
}

