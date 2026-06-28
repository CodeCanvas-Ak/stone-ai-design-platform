package com.tombstone.backend.module.branchadmin.service;

import com.tombstone.backend.module.pattern.dto.PatternCreateDTO;
import com.tombstone.backend.module.pattern.dto.PatternUpdateDTO;
import com.tombstone.backend.module.pattern.vo.PatternVO;
import com.tombstone.backend.module.user.vo.UserVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 陵园管理员服务接口
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
public interface BranchAdminService {

  /**
   * 验证用户是否为指定陵园的管理员
   *
   * @param userId 用户ID
   * @param branchId 陵园ID
   * @return 是否为管理员
   */
  boolean isBranchAdmin(Long userId, Long branchId);

  /**
   * 获取陵园管理员的陵园ID
   *
   * @param userId 用户ID
   * @return 陵园ID，如果不是管理员则返回null
   */
  Long getManagedBranchId(Long userId);

  // ========== 素材管理 ==========

  /**
   * 获取陵园的所有素材列表
   *
   * @param branchAdminId 陵园管理员用户ID
   * @return 素材列表
   */
  List<PatternVO> getBranchPatterns(Long branchAdminId);

  /**
   * 上传素材到陵园
   *
   * @param branchAdminId 陵园管理员用户ID
   * @param file 素材文件
   * @param dto 素材信息
   * @return 素材ID
   */
  Long uploadPattern(Long branchAdminId, MultipartFile file, PatternCreateDTO dto);

  /**
   * 更新陵园的素材
   *
   * @param branchAdminId 陵园管理员用户ID
   * @param patternId 素材ID
   * @param dto 更新信息
   */
  void updatePattern(Long branchAdminId, Long patternId, PatternUpdateDTO dto);

  /**
   * 删除陵园的素材
   *
   * @param branchAdminId 陵园管理员用户ID
   * @param patternId 素材ID
   */
  void deletePattern(Long branchAdminId, Long patternId);

  /**
   * 将现有素材添加到陵园
   *
   * @param branchAdminId 陵园管理员用户ID
   * @param patternId 素材ID
   */
  void addPatternToBranch(Long branchAdminId, Long patternId);

  /**
   * 从陵园移除素材（仅解除关联，不删除素材）
   *
   * @param branchAdminId 陵园管理员用户ID
   * @param patternId 素材ID
   */
  void removePatternFromBranch(Long branchAdminId, Long patternId);

  // ========== 销售员管理 ==========

  /**
   * 获取陵园的所有销售员列表
   *
   * @param branchAdminId 陵园管理员用户ID
   * @return 销售员列表
   */
  List<UserVO> getBranchSalespersons(Long branchAdminId);

  /**
   * 为陵园添加销售员（已有用户）
   *
   * @param branchAdminId 陵园管理员用户ID
   * @param salespersonId 销售员用户ID
   */
  void addSalesperson(Long branchAdminId, Long salespersonId);

  /**
   * 从陵园移除销售员
   *
   * @param branchAdminId 陵园管理员用户ID
   * @param salespersonId 销售员用户ID
   */
  void removeSalesperson(Long branchAdminId, Long salespersonId);
}

