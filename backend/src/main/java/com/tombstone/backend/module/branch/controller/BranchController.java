package com.tombstone.backend.module.branch.controller;

import com.tombstone.backend.common.response.ApiResponse;
import com.tombstone.backend.module.branch.dto.BranchDTO;
import com.tombstone.backend.module.branch.entity.Branch;
import com.tombstone.backend.module.branch.service.BranchService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 分支控制器
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@RestController
@RequestMapping("/tombstone/api/branch")
@RequiredArgsConstructor
public class BranchController {

  private final BranchService branchService;

  /**
   * 创建分支
   *
   * POST /tombstone/api/branch/create
   */
  @PostMapping("/create")
  public ApiResponse<Long> createBranch(@Valid @RequestBody BranchDTO dto) {
    Long id = branchService.createBranch(dto);
    return ApiResponse.success(id);
  }

  /**
   * 更新分支
   *
   * PUT /tombstone/api/branch/update
   */
  @PutMapping("/update")
  public ApiResponse<Void> updateBranch(@Valid @RequestBody BranchDTO dto) {
    branchService.updateBranch(dto);
    return ApiResponse.success();
  }

  /**
   * 删除分支
   *
   * DELETE /tombstone/api/branch/{id}
   */
  @DeleteMapping("/{id}")
  public ApiResponse<String> deleteBranch(@PathVariable("id") Long id) {
    branchService.deleteBranch(id);
    return ApiResponse.success("successfully delete");
  }

  /**
   * 根据ID获取分支
   *
   * GET /tombstone/api/branch/{id}
   */
  @GetMapping("/{id}")
  public ApiResponse<Branch> getBranchById(@PathVariable("id") Long id) {
    Branch branch = branchService.getBranchById(id);
    return ApiResponse.success(branch);
  }

  /**
   * 获取所有分支列表
   *
   * GET /tombstone/api/branch/list
   */
  @GetMapping("/list")
  public ApiResponse<List<Branch>> listAllBranches() {
    List<Branch> branches = branchService.listAllBranches();
    return ApiResponse.success(branches);
  }

  /**
   * 根据管理员ID获取分支列表
   *
   * GET /tombstone/api/branch/list-by-manager
   */
  @GetMapping("/list-by-manager")
  public ApiResponse<List<Branch>> listBranchesByManager(
      @RequestParam("managerId") Long managerId
  ) {
    List<Branch> branches = branchService.listBranchesByManagerId(managerId);
    return ApiResponse.success(branches);
  }

  /**
   * 根据销售员ID获取分支列表
   *
   * GET /tombstone/api/branch/list-by-salesperson
   */
  @GetMapping("/list-by-salesperson")
  public ApiResponse<List<Branch>> listBranchesBySalesperson(
      @RequestParam("salespersonId") Long salespersonId
  ) {
    List<Branch> branches = branchService.listBranchesBySalespersonId(salespersonId);
    return ApiResponse.success(branches);
  }
}

