package com.tombstone.backend.module.role.service;

import com.tombstone.backend.module.role.entity.Role;
import java.util.List;

/**
 * 角色服务接口
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
public interface RoleService {

  /**
   * 获取所有角色列表
   *
   * @return 角色列表
   */
  List<Role> listAllRoles();

  /**
   * 根据ID获取角色
   *
   * @param id 角色ID
   * @return 角色实体
   */
  Role getRoleById(Integer id);
}

