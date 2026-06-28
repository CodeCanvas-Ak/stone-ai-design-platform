package com.tombstone.backend.module.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tombstone.backend.common.exception.BizException;
import com.tombstone.backend.module.branch.entity.Branch;
import com.tombstone.backend.module.branch.mapper.BranchMapper;
import com.tombstone.backend.module.user.entity.User;
import com.tombstone.backend.module.user.mapper.UserMapper;
import com.tombstone.backend.module.user.service.ApprovalService;
import com.tombstone.backend.module.user.vo.BranchApprovalVO;
import com.tombstone.backend.module.user.vo.UserApprovalVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 审批服务实现
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ApprovalServiceImpl implements ApprovalService {

  private final UserMapper userMapper;
  private final BranchMapper branchMapper;

  @Override
  public List<UserApprovalVO> getPendingUsers() {
    List<User> users = userMapper.selectList(
        new LambdaQueryWrapper<User>()
            .eq(User::getStatus, 0) // 待审批
    );

    return users.stream().map(user -> {
      UserApprovalVO vo = new UserApprovalVO();
      vo.setId(user.getId());
      vo.setAccount(user.getAccount());
      vo.setEmail(user.getEmail());
      vo.setPhone(user.getPhone());
      vo.setRole(user.getRole());
      vo.setStatus(user.getStatus());
      vo.setBranchId(user.getBranchId());
      vo.setCreateTime(user.getCreateTime());
      return vo;
    }).collect(Collectors.toList());
  }

  @Override
  public List<BranchApprovalVO> getPendingBranches() {
    List<Branch> branches = branchMapper.selectList(
        new LambdaQueryWrapper<Branch>()
            .eq(Branch::getStatus, 0) // 待审批
    );

    return branches.stream().map(branch -> {
      BranchApprovalVO vo = new BranchApprovalVO();
      vo.setId(branch.getId());
      vo.setName(branch.getName());
      vo.setAddress(branch.getAddress());
      vo.setRegion(branch.getRegion());
      vo.setTombstoneCount(branch.getTombstoneCount());
      vo.setContactPhone(branch.getContactPhone());
      vo.setContactPerson(branch.getContactPerson());
      vo.setManagerId(branch.getManagerId());
      vo.setStatus(branch.getStatus());
      vo.setCreateTime(branch.getCreateTime());

      // 查询管理员账号
      if (branch.getManagerId() != null) {
        User manager = userMapper.selectById(branch.getManagerId());
        if (manager != null) {
          vo.setManagerAccount(manager.getAccount());
        }
      }

      return vo;
    }).collect(Collectors.toList());
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void approveUser(Long userId, boolean approved, Long adminId) {
    User user = userMapper.selectById(userId);
    if (user == null) {
      throw new BizException(4006, "用户不存在");
    }

    if (user.getStatus() != 0) {
      throw new BizException(4019, "该用户已审批，无需重复审批");
    }

    // 更新用户状态
    user.setStatus(approved ? 1 : 2); // 1-已审批，2-已拒绝
    int rows = userMapper.updateById(user);
    if (rows != 1) {
      throw new BizException(5004, "审批失败，请稍后重试");
    }

    log.info("用户审批完成: userId={}, approved={}, adminId={}", userId, approved, adminId);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void approveBranch(Long branchId, boolean approved, Long adminId) {
    Branch branch = branchMapper.selectById(branchId);
    if (branch == null) {
      throw new BizException(4020, "陵园不存在");
    }

    if (branch.getStatus() != 0) {
      throw new BizException(4021, "该陵园已审批，无需重复审批");
    }

    // 更新陵园状态
    branch.setStatus(approved ? 1 : 2); // 1-已审批，2-已拒绝
    int rows = branchMapper.updateById(branch);
    if (rows != 1) {
      throw new BizException(5005, "审批失败，请稍后重试");
    }

    // 如果审批通过，同时更新管理员用户状态
    if (approved && branch.getManagerId() != null) {
      User manager = userMapper.selectById(branch.getManagerId());
      if (manager != null && manager.getStatus() == 0) {
        manager.setStatus(1); // 已审批
        userMapper.updateById(manager);
      }
    }

    log.info("陵园审批完成: branchId={}, approved={}, adminId={}", branchId, approved, adminId);
  }
}

