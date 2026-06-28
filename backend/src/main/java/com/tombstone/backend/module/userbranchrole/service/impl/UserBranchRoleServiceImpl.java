package com.tombstone.backend.module.userbranchrole.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tombstone.backend.common.exception.BizException;
import com.tombstone.backend.module.user.entity.User;
import com.tombstone.backend.module.user.mapper.UserMapper;
import com.tombstone.backend.module.userbranchrole.dto.UserBranchRoleDTO;
import com.tombstone.backend.module.userbranchrole.entity.UserBranchRole;
import com.tombstone.backend.module.userbranchrole.mapper.UserBranchRoleMapper;
import com.tombstone.backend.module.userbranchrole.service.UserBranchRoleService;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户分支角色关联服务实现类
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Service
@RequiredArgsConstructor
public class UserBranchRoleServiceImpl implements UserBranchRoleService {

  private final UserBranchRoleMapper userBranchRoleMapper;
  private final UserMapper userMapper;

  @Override
  @Transactional(rollbackFor = Exception.class)
  public Long assignUserBranchRole(UserBranchRoleDTO dto) {
    // 检查是否已存在相同的关联
    LambdaQueryWrapper<UserBranchRole> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(UserBranchRole::getUserId, dto.getUserId())
        .eq(UserBranchRole::getBranchId, dto.getBranchId())
        .eq(UserBranchRole::getRoleId, dto.getRoleId());

    Long count = userBranchRoleMapper.selectCount(wrapper);
    if (count > 0) {
      throw new BizException(9001, "该用户在此分支已拥有该角色");
    }

    UserBranchRole userBranchRole = new UserBranchRole();
    userBranchRole.setUserId(dto.getUserId());
    userBranchRole.setBranchId(dto.getBranchId());
    userBranchRole.setRoleId(dto.getRoleId());

    int rows = userBranchRoleMapper.insert(userBranchRole);
    if (rows != 1) {
      throw new BizException(9002, "分配角色失败，请稍后重试");
    }

    return userBranchRole.getId();
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void removeUserBranchRole(Long userId, Long branchId, Integer roleId) {
    LambdaQueryWrapper<UserBranchRole> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(UserBranchRole::getUserId, userId)
        .eq(UserBranchRole::getBranchId, branchId)
        .eq(UserBranchRole::getRoleId, roleId);

    int rows = userBranchRoleMapper.delete(wrapper);
    if (rows == 0) {
      throw new BizException(9003, "要删除的用户分支角色不存在");
    }
  }

  @Override
  public List<UserBranchRole> getUserBranchRoles(Long userId) {
    LambdaQueryWrapper<UserBranchRole> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(UserBranchRole::getUserId, userId);
    return userBranchRoleMapper.selectList(wrapper);
  }

  @Override
  public List<UserBranchRole> getUserBranchRolesByBranch(Long userId, Long branchId) {
    LambdaQueryWrapper<UserBranchRole> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(UserBranchRole::getUserId, userId)
        .eq(UserBranchRole::getBranchId, branchId);
    return userBranchRoleMapper.selectList(wrapper);
  }

  @Override
  public List<UserBranchRole> getBranchUserRoles(Long branchId) {
    LambdaQueryWrapper<UserBranchRole> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(UserBranchRole::getBranchId, branchId);
    return userBranchRoleMapper.selectList(wrapper);
  }

  @Override
  public List<User> getMySalesAdvisors(Long currentUserId) {
    // 1. 获取当前用户所在的分支
    List<UserBranchRole> myRoles = userBranchRoleMapper.selectList(
        new LambdaQueryWrapper<UserBranchRole>()
            .eq(UserBranchRole::getUserId, currentUserId)
    );
    if (myRoles.isEmpty()) {
      return Collections.emptyList();
    }
    List<Long> branchIds = myRoles.stream()
        .map(UserBranchRole::getBranchId)
        .distinct()
        .collect(Collectors.toList());

    // 2. 获取这些分支下的销售员关联记录
    List<UserBranchRole> salesRoles = userBranchRoleMapper.selectList(
        new LambdaQueryWrapper<UserBranchRole>()
            .in(UserBranchRole::getBranchId, branchIds)
            .eq(UserBranchRole::getRoleId, 3) // 3 = Salesperson
    );
    if (salesRoles.isEmpty()) {
      return Collections.emptyList();
    }
    List<Long> salesIds = salesRoles.stream()
        .map(UserBranchRole::getUserId)
        .distinct()
        .collect(Collectors.toList());

    // 3. 查询销售员用户信息
    List<User> users = userMapper.selectBatchIds(salesIds);
    // 敏感信息脱敏
    users.forEach(u -> u.setPassword(null));
    return users;
  }

  @Override
  public List<User> getMyCustomers(Long salespersonId) {
    // 1. 获取销售员所在的分支 (Role=3)
    List<UserBranchRole> myRoles = userBranchRoleMapper.selectList(
        new LambdaQueryWrapper<UserBranchRole>()
            .eq(UserBranchRole::getUserId, salespersonId)
            .eq(UserBranchRole::getRoleId, 3)
    );
    if (myRoles.isEmpty()) {
      return Collections.emptyList();
    }
    List<Long> branchIds = myRoles.stream()
        .map(UserBranchRole::getBranchId)
        .distinct()
        .collect(Collectors.toList());

    // 2. 获取这些分支下的普通用户关联记录 (Role=1)
    List<UserBranchRole> customerRoles = userBranchRoleMapper.selectList(
        new LambdaQueryWrapper<UserBranchRole>()
            .in(UserBranchRole::getBranchId, branchIds)
            .eq(UserBranchRole::getRoleId, 1) // 1 = Customer
    );
    if (customerRoles.isEmpty()) {
      return Collections.emptyList();
    }
    List<Long> customerIds = customerRoles.stream()
        .map(UserBranchRole::getUserId)
        .distinct()
        .collect(Collectors.toList());

    // 3. 查询客户用户信息
    List<User> users = userMapper.selectBatchIds(customerIds);
    // 敏感信息脱敏
    users.forEach(u -> u.setPassword(null));
    return users;
  }
}

