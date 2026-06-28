package com.tombstone.backend.module.branchadmin.controller;

import com.tombstone.backend.common.response.ApiResponse;
import com.tombstone.backend.module.branchadmin.service.BranchAdminService;
import com.tombstone.backend.module.pattern.dto.PatternCreateDTO;
import com.tombstone.backend.module.pattern.dto.PatternUpdateDTO;
import com.tombstone.backend.module.pattern.vo.PatternVO;
import com.tombstone.backend.module.user.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 陵园管理员管理接口控制器
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@RestController
@RequestMapping("/tombstone/api/branch-admin")
@RequiredArgsConstructor
public class BranchAdminController {

  private final BranchAdminService branchAdminService;

  // ========== 素材管理 ==========

  /**
   * 获取陵园的所有素材列表
   * GET /tombstone/api/branch-admin/patterns
   *
   * @param branchAdminId 陵园管理员用户ID（从请求头获取）
   */
  @GetMapping("/patterns")
  public ApiResponse<List<PatternVO>> getBranchPatterns(
      @RequestHeader(value = "X-User-Id", required = false) Long branchAdminId) {
    if (branchAdminId == null) {
      throw new IllegalArgumentException("用户ID不能为空，请先登录");
    }
    List<PatternVO> patterns = branchAdminService.getBranchPatterns(branchAdminId);
    return ApiResponse.success(patterns);
  }

  /**
   * 上传素材到陵园
   * POST /tombstone/api/branch-admin/patterns
   *
   * @param branchAdminId 陵园管理员用户ID（从请求头获取）
   * @param file 素材文件
   * @param dto 素材信息
   */
  @PostMapping(
      value = "/patterns",
      consumes = MediaType.MULTIPART_FORM_DATA_VALUE
  )
  public ApiResponse<Long> uploadPattern(
      @RequestHeader(value = "X-User-Id", required = false) Long branchAdminId,
      @RequestPart("file") MultipartFile file,
      @ModelAttribute @Valid PatternCreateDTO dto) {
    if (branchAdminId == null) {
      throw new IllegalArgumentException("用户ID不能为空，请先登录");
    }
    
    // Fallback: use X-User-Id (branchAdminId) if createdBy is missing in body
    if (dto.getCreatedBy() == null) {
        dto.setCreatedBy(branchAdminId);
    }
    
    Long patternId = branchAdminService.uploadPattern(branchAdminId, file, dto);
    return ApiResponse.success(patternId);
  }

  /**
   * 更新陵园的素材
   * PUT /tombstone/api/branch-admin/patterns/{patternId}
   *
   * @param branchAdminId 陵园管理员用户ID（从请求头获取）
   * @param patternId 素材ID
   * @param dto 更新信息
   */
  @PutMapping("/patterns/{patternId}")
  public ApiResponse<Void> updatePattern(
      @RequestHeader(value = "X-User-Id", required = false) Long branchAdminId,
      @PathVariable Long patternId,
      @Valid @RequestBody PatternUpdateDTO dto) {
    if (branchAdminId == null) {
      throw new IllegalArgumentException("用户ID不能为空，请先登录");
    }
    branchAdminService.updatePattern(branchAdminId, patternId, dto);
    return ApiResponse.success();
  }

  /**
   * 将现有素材添加到陵园
   * POST /tombstone/api/branch-admin/patterns/{patternId}/add
   *
   * @param branchAdminId 陵园管理员用户ID（从请求头获取）
   * @param patternId 素材ID
   */
  @PostMapping("/patterns/{patternId}/add")
  public ApiResponse<Void> addPatternToBranch(
      @RequestHeader(value = "X-User-Id", required = false) Long branchAdminId,
      @PathVariable Long patternId) {
    if (branchAdminId == null) {
      throw new IllegalArgumentException("用户ID不能为空，请先登录");
    }
    branchAdminService.addPatternToBranch(branchAdminId, patternId);
    return ApiResponse.success();
  }

  /**
   * 从陵园移除素材（仅解除关联）
   * POST /tombstone/api/branch-admin/patterns/{patternId}/remove
   *
   * @param branchAdminId 陵园管理员用户ID（从请求头获取）
   * @param patternId 素材ID
   */
  @PostMapping("/patterns/{patternId}/remove")
  public ApiResponse<Void> removePatternFromBranch(
      @RequestHeader(value = "X-User-Id", required = false) Long branchAdminId,
      @PathVariable Long patternId) {
    if (branchAdminId == null) {
      throw new IllegalArgumentException("用户ID不能为空，请先登录");
    }
    branchAdminService.removePatternFromBranch(branchAdminId, patternId);
    return ApiResponse.success();
  }

  /**
   * 删除陵园的素材
   * DELETE /tombstone/api/branch-admin/patterns/{patternId}
   *
   * @param branchAdminId 陵园管理员用户ID（从请求头获取）
   * @param patternId 素材ID
   */
  @DeleteMapping("/patterns/{patternId}")
  public ApiResponse<Void> deletePattern(
      @RequestHeader(value = "X-User-Id", required = false) Long branchAdminId,
      @PathVariable Long patternId) {
    if (branchAdminId == null) {
      throw new IllegalArgumentException("用户ID不能为空，请先登录");
    }
    branchAdminService.deletePattern(branchAdminId, patternId);
    return ApiResponse.success();
  }

  // ========== 销售员管理 ==========

  /**
   * 获取陵园的所有销售员列表
   * GET /tombstone/api/branch-admin/salespersons
   *
   * @param branchAdminId 陵园管理员用户ID（从请求头获取）
   */
  @GetMapping("/salespersons")
  public ApiResponse<List<UserVO>> getBranchSalespersons(
      @RequestHeader(value = "X-User-Id", required = false) Long branchAdminId) {
    if (branchAdminId == null) {
      throw new IllegalArgumentException("用户ID不能为空，请先登录");
    }
    List<UserVO> salespersons = branchAdminService.getBranchSalespersons(branchAdminId);
    return ApiResponse.success(salespersons);
  }

  /**
   * 为陵园添加销售员（已有用户）
   * POST /tombstone/api/branch-admin/salespersons/{salespersonId}
   *
   * @param branchAdminId 陵园管理员用户ID（从请求头获取）
   * @param salespersonId 销售员用户ID
   */
  @PostMapping("/salespersons/{salespersonId}")
  public ApiResponse<Void> addSalesperson(
      @RequestHeader(value = "X-User-Id", required = false) Long branchAdminId,
      @PathVariable Long salespersonId) {
    if (branchAdminId == null) {
      throw new IllegalArgumentException("用户ID不能为空，请先登录");
    }
    branchAdminService.addSalesperson(branchAdminId, salespersonId);
    return ApiResponse.success();
  }

  /**
   * 从陵园移除销售员
   * DELETE /tombstone/api/branch-admin/salespersons/{salespersonId}
   *
   * @param branchAdminId 陵园管理员用户ID（从请求头获取）
   * @param salespersonId 销售员用户ID
   */
  @DeleteMapping("/salespersons/{salespersonId}")
  public ApiResponse<Void> removeSalesperson(
      @RequestHeader(value = "X-User-Id", required = false) Long branchAdminId,
      @PathVariable Long salespersonId) {
    if (branchAdminId == null) {
      throw new IllegalArgumentException("用户ID不能为空，请先登录");
    }
    branchAdminService.removeSalesperson(branchAdminId, salespersonId);
    return ApiResponse.success();
  }
}

