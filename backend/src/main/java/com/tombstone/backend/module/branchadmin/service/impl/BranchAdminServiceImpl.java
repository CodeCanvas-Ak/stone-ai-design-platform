package com.tombstone.backend.module.branchadmin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tombstone.backend.common.exception.BizException;
import com.tombstone.backend.module.branch.entity.Branch;
import com.tombstone.backend.module.branch.mapper.BranchMapper;
import com.tombstone.backend.module.branchadmin.service.BranchAdminService;
import com.tombstone.backend.module.pattern.dto.PatternCreateDTO;
import com.tombstone.backend.module.pattern.dto.PatternUpdateDTO;
import com.tombstone.backend.module.pattern.entity.Pattern;
import com.tombstone.backend.module.pattern.mapper.PatternMapper;
import com.tombstone.backend.module.pattern.service.PatternService;
import com.tombstone.backend.module.pattern.vo.PatternVO;
import com.tombstone.backend.module.patternbranch.entity.PatternBranch;
import com.tombstone.backend.module.patternbranch.mapper.PatternBranchMapper;
import com.tombstone.backend.module.user.entity.User;
import com.tombstone.backend.module.user.mapper.UserMapper;
import com.tombstone.backend.module.user.vo.UserVO;
import com.tombstone.backend.module.userbranchrole.entity.UserBranchRole;
import com.tombstone.backend.module.userbranchrole.mapper.UserBranchRoleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 陵园管理员服务实现类
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BranchAdminServiceImpl implements BranchAdminService {

  private final UserMapper userMapper;
  private final BranchMapper branchMapper;
  private final PatternMapper patternMapper;
  private final PatternService patternService;
  private final PatternBranchMapper patternBranchMapper;
  private final UserBranchRoleMapper userBranchRoleMapper;

  @Override
  public boolean isBranchAdmin(Long userId, Long branchId) {
    User user = userMapper.selectById(userId);
    if (user == null || user.getRole() != 4) { // 4 = 陵园管理员
      return false;
    }

    Branch branch = branchMapper.selectById(branchId);
    if (branch == null) {
      return false;
    }

    // 检查是否为该陵园的管理员
    return branch.getManagerId() != null && branch.getManagerId().equals(userId);
  }

  @Override
  public Long getManagedBranchId(Long userId) {
    User user = userMapper.selectById(userId);
    if (user == null || user.getRole() != 4) { // 4 = 陵园管理员
      return null;
    }

    // 查找该用户管理的陵园
    LambdaQueryWrapper<Branch> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(Branch::getManagerId, userId);
    Branch branch = branchMapper.selectOne(wrapper);

    return branch != null ? branch.getId() : null;
  }

  // ========== 素材管理 ==========

  @Override
  public List<PatternVO> getBranchPatterns(Long branchAdminId) {
    Long branchId = getManagedBranchId(branchAdminId);
    if (branchId == null) {
      throw new BizException(4022, "您不是陵园管理员或未管理任何陵园");
    }

    // 查找该陵园的所有素材关联
    LambdaQueryWrapper<PatternBranch> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(PatternBranch::getBranchId, branchId);
    List<PatternBranch> patternBranches = patternBranchMapper.selectList(wrapper);

    // 获取所有素材ID
    List<Long> patternIds = patternBranches.stream()
        .map(PatternBranch::getPatternId)
        .collect(Collectors.toList());

    if (patternIds.isEmpty()) {
      return List.of();
    }

    // 查询素材详情
    return patternService.getPatternVOs(patternIds);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public Long uploadPattern(Long branchAdminId, MultipartFile file, PatternCreateDTO dto) {
    Long branchId = getManagedBranchId(branchAdminId);
    if (branchId == null) {
      throw new BizException(4022, "您不是陵园管理员或未管理任何陵园");
    }

    // 1. 上传素材（由PatternService处理）
    // 设置上传者ID
    dto.setCreatedBy(branchAdminId);
    Long patternId = patternService.savePattern(file, dto);

    // 2. 将素材关联到陵园（1:1关系，确保唯一）
    // 先检查是否已有关联
    LambdaQueryWrapper<PatternBranch> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(PatternBranch::getPatternId, patternId)
        .eq(PatternBranch::getBranchId, branchId);
    Long count = patternBranchMapper.selectCount(wrapper);

    if (count == 0) {
      PatternBranch patternBranch = new PatternBranch();
      patternBranch.setPatternId(patternId);
      patternBranch.setBranchId(branchId);
      patternBranchMapper.insert(patternBranch);
      log.info("陵园管理员 {} 上传素材 {} 并关联到陵园 {}", branchAdminId, patternId, branchId);
    }

    return patternId;
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void updatePattern(Long branchAdminId, Long patternId, PatternUpdateDTO dto) {
    Long branchId = getManagedBranchId(branchAdminId);
    if (branchId == null) {
      throw new BizException(4022, "您不是陵园管理员或未管理任何陵园");
    }

    // 验证素材是否属于该陵园
    LambdaQueryWrapper<PatternBranch> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(PatternBranch::getPatternId, patternId)
        .eq(PatternBranch::getBranchId, branchId);
    Long count = patternBranchMapper.selectCount(wrapper);

    if (count == 0) {
      throw new BizException(4023, "该素材不属于您管理的陵园");
    }

    // 更新素材（确保DTO中包含正确的ID）
    dto.setId(patternId);
    patternService.updatePattern(dto);
    log.info("陵园管理员 {} 更新素材 {}", branchAdminId, patternId);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void addPatternToBranch(Long branchAdminId, Long patternId) {
    Long branchId = getManagedBranchId(branchAdminId);
    if (branchId == null) {
      throw new BizException(4022, "您不是陵园管理员或未管理任何陵园");
    }

    // 检查素材是否存在
    Pattern pattern = patternMapper.selectById(patternId);
    if (pattern == null) {
      throw new BizException(4024, "素材不存在");
    }

    // 检查是否已有关联
    LambdaQueryWrapper<PatternBranch> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(PatternBranch::getPatternId, patternId)
        .eq(PatternBranch::getBranchId, branchId);
    Long count = patternBranchMapper.selectCount(wrapper);

    if (count == 0) {
      PatternBranch patternBranch = new PatternBranch();
      patternBranch.setPatternId(patternId);
      patternBranch.setBranchId(branchId);
      patternBranchMapper.insert(patternBranch);
      log.info("陵园管理员 {} 将素材 {} 添加到陵园 {}", branchAdminId, patternId, branchId);
    }
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void removePatternFromBranch(Long branchAdminId, Long patternId) {
    Long branchId = getManagedBranchId(branchAdminId);
    if (branchId == null) {
      throw new BizException(4022, "您不是陵园管理员或未管理任何陵园");
    }

    // 验证素材是否属于该陵园
    LambdaQueryWrapper<PatternBranch> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(PatternBranch::getPatternId, patternId)
        .eq(PatternBranch::getBranchId, branchId);
    PatternBranch patternBranch = patternBranchMapper.selectOne(wrapper);

    if (patternBranch == null) {
      throw new BizException(4023, "该素材不属于您管理的陵园");
    }

    // 仅删除关联关系，不删除素材本身
    patternBranchMapper.deleteById(patternBranch.getId());
    log.info("陵园管理员 {} 从陵园 {} 移除素材 {}", branchAdminId, branchId, patternId);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void deletePattern(Long branchAdminId, Long patternId) {
    Long branchId = getManagedBranchId(branchAdminId);
    if (branchId == null) {
      throw new BizException(4022, "您不是陵园管理员或未管理任何陵园");
    }

    // 验证素材是否属于该陵园
    LambdaQueryWrapper<PatternBranch> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(PatternBranch::getPatternId, patternId)
        .eq(PatternBranch::getBranchId, branchId);
    PatternBranch patternBranch = patternBranchMapper.selectOne(wrapper);

    if (patternBranch == null) {
      throw new BizException(4023, "该素材不属于您管理的陵园");
    }

    // 删除关联关系
    patternBranchMapper.deleteById(patternBranch.getId());

    // 删除素材本身
    patternService.deletePattern(patternId);
    log.info("陵园管理员 {} 删除素材 {}", branchAdminId, patternId);
  }

  // ========== 销售员管理 ==========

  @Override
  public List<UserVO> getBranchSalespersons(Long branchAdminId) {
    Long branchId = getManagedBranchId(branchAdminId);
    if (branchId == null) {
      throw new BizException(4022, "您不是陵园管理员或未管理任何陵园");
    }

    // 查找该陵园的所有用户-陵园-角色关联，筛选销售员（role=3）
    LambdaQueryWrapper<UserBranchRole> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(UserBranchRole::getBranchId, branchId)
        .eq(UserBranchRole::getRoleId, 3); // 3 = 销售员

    List<UserBranchRole> userBranchRoles = userBranchRoleMapper.selectList(wrapper);

    // 获取所有销售员用户ID
    List<Long> salespersonIds = userBranchRoles.stream()
        .map(UserBranchRole::getUserId)
        .collect(Collectors.toList());

    if (salespersonIds.isEmpty()) {
      return List.of();
    }

    // 查询销售员详情
    List<User> salespersons = userMapper.selectBatchIds(salespersonIds);
    return salespersons.stream()
        .map(s -> {
          UserVO vo = new UserVO();
          BeanUtils.copyProperties(s, vo);
          return vo;
        })
        .collect(Collectors.toList());
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void addSalesperson(Long branchAdminId, Long salespersonId) {
    Long branchId = getManagedBranchId(branchAdminId);
    if (branchId == null) {
      throw new BizException(4022, "您不是陵园管理员或未管理任何陵园");
    }

    // 验证销售员是否存在且为销售员角色
    User salesperson = userMapper.selectById(salespersonId);
    if (salesperson == null) {
      throw new BizException(4006, "销售员不存在");
    }
    if (salesperson.getRole() != 3) { // 3 = 销售员
      throw new BizException(4024, "该用户不是销售员");
    }

    // 检查是否已经关联到该陵园
    LambdaQueryWrapper<UserBranchRole> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(UserBranchRole::getUserId, salespersonId)
        .eq(UserBranchRole::getBranchId, branchId)
        .eq(UserBranchRole::getRoleId, 3);
    Long count = userBranchRoleMapper.selectCount(wrapper);

    if (count > 0) {
      throw new BizException(4025, "该销售员已经属于该陵园");
    }

    // 添加关联关系
    UserBranchRole userBranchRole = new UserBranchRole();
    userBranchRole.setUserId(salespersonId);
    userBranchRole.setBranchId(branchId);
    userBranchRole.setRoleId(3); // 销售员角色

    // 更新用户的branchId
    salesperson.setBranchId(branchId);
    userMapper.updateById(salesperson);

    userBranchRoleMapper.insert(userBranchRole);
    log.info("陵园管理员 {} 添加销售员 {} 到陵园 {}", branchAdminId, salespersonId, branchId);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void removeSalesperson(Long branchAdminId, Long salespersonId) {
    Long branchId = getManagedBranchId(branchAdminId);
    if (branchId == null) {
      throw new BizException(4022, "您不是陵园管理员或未管理任何陵园");
    }

    // 验证销售员是否属于该陵园
    LambdaQueryWrapper<UserBranchRole> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(UserBranchRole::getUserId, salespersonId)
        .eq(UserBranchRole::getBranchId, branchId)
        .eq(UserBranchRole::getRoleId, 3);
    UserBranchRole userBranchRole = userBranchRoleMapper.selectOne(wrapper);

    if (userBranchRole == null) {
      throw new BizException(4026, "该销售员不属于该陵园");
    }

    // 删除关联关系
    userBranchRoleMapper.deleteById(userBranchRole.getId());

    // 清空用户的branchId（如果该用户只关联这一个陵园）
    User salesperson = userMapper.selectById(salespersonId);
    if (salesperson != null && salesperson.getBranchId() != null && salesperson.getBranchId().equals(branchId)) {
      salesperson.setBranchId(null);
      userMapper.updateById(salesperson);
    }

    log.info("陵园管理员 {} 从陵园 {} 移除销售员 {}", branchAdminId, branchId, salespersonId);
  }
}

