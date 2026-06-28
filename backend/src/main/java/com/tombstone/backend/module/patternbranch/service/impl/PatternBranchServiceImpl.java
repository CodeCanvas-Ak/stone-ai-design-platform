package com.tombstone.backend.module.patternbranch.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tombstone.backend.common.exception.BizException;
import com.tombstone.backend.module.patternbranch.entity.PatternBranch;
import com.tombstone.backend.module.patternbranch.mapper.PatternBranchMapper;
import com.tombstone.backend.module.patternbranch.service.PatternBranchService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 图案分支关联服务实现类
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Service
@RequiredArgsConstructor
public class PatternBranchServiceImpl implements PatternBranchService {

  private final PatternBranchMapper patternBranchMapper;

  @Override
  @Transactional(rollbackFor = Exception.class)
  public Long assignPatternBranch(Long patternId, Long branchId) {
    // 检查是否已存在
    LambdaQueryWrapper<PatternBranch> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(PatternBranch::getPatternId, patternId)
        .eq(PatternBranch::getBranchId, branchId);

    Long count = patternBranchMapper.selectCount(wrapper);
    if (count > 0) {
      throw new BizException(11001, "该图案在此分支已存在");
    }

    PatternBranch patternBranch = new PatternBranch();
    patternBranch.setPatternId(patternId);
    patternBranch.setBranchId(branchId);

    int rows = patternBranchMapper.insert(patternBranch);
    if (rows != 1) {
      throw new BizException(11002, "分配分支权限失败，请稍后重试");
    }

    return patternBranch.getId();
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void removePatternBranch(Long patternId, Long branchId) {
    LambdaQueryWrapper<PatternBranch> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(PatternBranch::getPatternId, patternId)
        .eq(PatternBranch::getBranchId, branchId);

    int rows = patternBranchMapper.delete(wrapper);
    if (rows == 0) {
      throw new BizException(11003, "要删除的图案分支关联不存在");
    }
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void setPatternBranches(Long patternId, List<Long> branchIds) {
    // 先删除旧的关联
    LambdaQueryWrapper<PatternBranch> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(PatternBranch::getPatternId, patternId);
    patternBranchMapper.delete(wrapper);

    // 再添加新的关联
    if (branchIds != null && !branchIds.isEmpty()) {
      for (Long branchId : branchIds) {
        PatternBranch patternBranch = new PatternBranch();
        patternBranch.setPatternId(patternId);
        patternBranch.setBranchId(branchId);
        patternBranchMapper.insert(patternBranch);
      }
    }
  }

  @Override
  public List<PatternBranch> getPatternBranches(Long patternId) {
    LambdaQueryWrapper<PatternBranch> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(PatternBranch::getPatternId, patternId);
    return patternBranchMapper.selectList(wrapper);
  }

  @Override
  public List<PatternBranch> getBranchPatterns(Long branchId) {
    LambdaQueryWrapper<PatternBranch> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(PatternBranch::getBranchId, branchId);
    return patternBranchMapper.selectList(wrapper);
  }

  @Override
  public boolean isPatternAvailableInBranch(Long patternId, Long branchId) {
    LambdaQueryWrapper<PatternBranch> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(PatternBranch::getPatternId, patternId)
        .eq(PatternBranch::getBranchId, branchId);
    Long count = patternBranchMapper.selectCount(wrapper);
    return count > 0;
  }
}

