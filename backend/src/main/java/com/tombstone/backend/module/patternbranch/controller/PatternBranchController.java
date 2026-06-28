package com.tombstone.backend.module.patternbranch.controller;

import com.tombstone.backend.common.response.ApiResponse;
import com.tombstone.backend.module.patternbranch.entity.PatternBranch;
import com.tombstone.backend.module.patternbranch.service.PatternBranchService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 图案分支关联控制器
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@RestController
@RequestMapping("/tombstone/api/pattern-branch")
@RequiredArgsConstructor
public class PatternBranchController {

  private final PatternBranchService patternBranchService;

  /**
   * 为图案分配分支权限
   *
   * POST /tombstone/api/pattern-branch/assign
   */
  @PostMapping("/assign")
  public ApiResponse<String> assignPatternBranch(
      @RequestParam("patternId") Long patternId,
      @RequestParam("branchId") Long branchId
  ) {
    Long id = patternBranchService.assignPatternBranch(patternId, branchId);
    return ApiResponse.success(String.valueOf(id));
  }

  /**
   * 移除图案的分支权限
   *
   * DELETE /tombstone/api/pattern-branch/remove
   */
  @DeleteMapping("/remove")
  public ApiResponse<Void> removePatternBranch(
      @RequestParam("patternId") Long patternId,
      @RequestParam("branchId") Long branchId
  ) {
    patternBranchService.removePatternBranch(patternId, branchId);
    return ApiResponse.success();
  }

  /**
   * 批量设置图案的分支权限
   *
   * POST /tombstone/api/pattern-branch/set
   */
  @PostMapping("/set")
  public ApiResponse<Void> setPatternBranches(
      @RequestParam("patternId") Long patternId,
      @RequestBody List<Long> branchIds
  ) {
    patternBranchService.setPatternBranches(patternId, branchIds);
    return ApiResponse.success();
  }

  /**
   * 获取图案的所有可用分支
   *
   * GET /tombstone/api/pattern-branch/pattern/{patternId}
   */
  @GetMapping("/pattern/{patternId}")
  public ApiResponse<List<PatternBranch>> getPatternBranches(@PathVariable("patternId") Long patternId) {
    List<PatternBranch> branches = patternBranchService.getPatternBranches(patternId);
    return ApiResponse.success(branches);
  }

  /**
   * 获取分支的所有可用图案
   *
   * GET /tombstone/api/pattern-branch/branch/{branchId}
   */
  @GetMapping("/branch/{branchId}")
  public ApiResponse<List<PatternBranch>> getBranchPatterns(@PathVariable("branchId") Long branchId) {
    List<PatternBranch> patterns = patternBranchService.getBranchPatterns(branchId);
    return ApiResponse.success(patterns);
  }

  /**
   * 检查图案是否在指定分支可用
   *
   * GET /tombstone/api/pattern-branch/check
   */
  @GetMapping("/check")
  public ApiResponse<Boolean> checkPatternAvailability(
      @RequestParam("patternId") Long patternId,
      @RequestParam("branchId") Long branchId
  ) {
    boolean available = patternBranchService.isPatternAvailableInBranch(patternId, branchId);
    return ApiResponse.success(available);
  }
}

