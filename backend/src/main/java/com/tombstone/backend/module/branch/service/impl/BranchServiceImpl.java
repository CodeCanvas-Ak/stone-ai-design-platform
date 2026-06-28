package com.tombstone.backend.module.branch.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tombstone.backend.common.exception.BizException;
import com.tombstone.backend.module.branch.dto.BranchDTO;
import com.tombstone.backend.module.branch.entity.Branch;
import com.tombstone.backend.module.branch.mapper.BranchMapper;
import com.tombstone.backend.module.branch.service.BranchService;
import com.tombstone.backend.module.userbranchrole.entity.UserBranchRole;
import com.tombstone.backend.module.userbranchrole.mapper.UserBranchRoleMapper;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 分支服务实现类
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Service
@RequiredArgsConstructor
public class BranchServiceImpl implements BranchService {

  private final BranchMapper branchMapper;
  private final UserBranchRoleMapper userBranchRoleMapper;

  @Override
  @Transactional(rollbackFor = Exception.class)
  public Long createBranch(BranchDTO dto) {
    Branch branch = new Branch();
    branch.setName(dto.getName());
    branch.setRegion(dto.getRegion());
    branch.setRegulation(dto.getRegulation());
    branch.setManagerId(dto.getManagerId());

    int rows = branchMapper.insert(branch);
    if (rows != 1) {
      throw new BizException(8001, "创建分支失败，请稍后重试");
    }

    return branch.getId();
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void updateBranch(BranchDTO dto) {
    if (dto.getId() == null) {
      throw new BizException(8002, "分支ID不能为空");
    }

    Branch branch = branchMapper.selectById(dto.getId());
    if (branch == null) {
      throw new BizException(8003, "要更新的分支不存在");
    }

    if (StringUtils.hasText(dto.getName())) {
      branch.setName(dto.getName());
    }
    if (StringUtils.hasText(dto.getRegion())) {
      branch.setRegion(dto.getRegion());
    }
    if (dto.getRegulation() != null) {
      branch.setRegulation(dto.getRegulation());
    }
    if (dto.getManagerId() != null) {
      branch.setManagerId(dto.getManagerId());
    }

    int rows = branchMapper.updateById(branch);
    if (rows != 1) {
      throw new BizException(8004, "更新分支失败，请稍后重试");
    }
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void deleteBranch(Long id) {
    int rows = branchMapper.deleteById(id);
    if (rows != 1) {
      throw new BizException(8005, "要删除的分支不存在");
    }
  }

  @Override
  public Branch getBranchById(Long id) {
    Branch branch = branchMapper.selectById(id);
    if (branch == null) {
      throw new BizException(8006, "分支不存在");
    }
    return branch;
  }

  @Override
  public List<Branch> listAllBranches() {
    return branchMapper.selectList(null);
  }

  @Override
  public List<Branch> listBranchesByManagerId(Long userId) {
    LambdaQueryWrapper<Branch> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(Branch::getManagerId, userId);
    return branchMapper.selectList(wrapper);
  }

  @Override
  public List<Branch> listBranchesBySalespersonId(Long salespersonId) {
    // 1. 获取销售员绑定的所有分支关联记录 (Role = 3)
    List<UserBranchRole> roles = userBranchRoleMapper.selectList(
        new LambdaQueryWrapper<UserBranchRole>()
            .eq(UserBranchRole::getUserId, salespersonId)
            .eq(UserBranchRole::getRoleId, 3) // 3 = Salesperson
    );

    if (roles.isEmpty()) {
      return Collections.emptyList();
    }

    List<Long> branchIds = roles.stream()
        .map(UserBranchRole::getBranchId)
        .distinct()
        .collect(Collectors.toList());

    // 2. 根据ID获取分支列表
    return branchMapper.selectBatchIds(branchIds);
  }
}

