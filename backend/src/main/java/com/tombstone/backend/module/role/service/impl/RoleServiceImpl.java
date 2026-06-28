package com.tombstone.backend.module.role.service.impl;

import com.tombstone.backend.common.exception.BizException;
import com.tombstone.backend.module.role.entity.Role;
import com.tombstone.backend.module.role.mapper.RoleMapper;
import com.tombstone.backend.module.role.service.RoleService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 角色服务实现类
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

  private final RoleMapper roleMapper;

  @Override
  public List<Role> listAllRoles() {
    return roleMapper.selectList(null);
  }

  @Override
  public Role getRoleById(Integer id) {
    Role role = roleMapper.selectById(id);
    if (role == null) {
      throw new BizException(7001, "角色不存在");
    }
    return role;
  }
}

