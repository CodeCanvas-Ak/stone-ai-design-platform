package com.tombstone.backend.module.role.controller;

import com.tombstone.backend.common.response.ApiResponse;
import com.tombstone.backend.module.role.entity.Role;
import com.tombstone.backend.module.role.service.RoleService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 角色控制器
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@RestController
@RequestMapping("/tombstone/api/role")
@RequiredArgsConstructor
public class RoleController {

  private final RoleService roleService;

  /**
   * 获取所有角色列表
   *
   * GET /tombstone/api/role/list
   */
  @GetMapping("/list")
  public ApiResponse<List<Role>> listAllRoles() {
    List<Role> roles = roleService.listAllRoles();
    return ApiResponse.success(roles);
  }

  /**
   * 根据ID获取角色
   *
   * GET /tombstone/api/role/{id}
   */
  @GetMapping("/{id}")
  public ApiResponse<Role> getRoleById(@PathVariable("id") Integer id) {
    Role role = roleService.getRoleById(id);
    return ApiResponse.success(role);
  }
}

