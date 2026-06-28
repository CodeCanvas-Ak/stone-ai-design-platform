package com.tombstone.backend.module.user.controller;

import com.tombstone.backend.common.annotation.RateLimit;
import com.tombstone.backend.common.response.ApiResponse;
import com.tombstone.backend.module.user.dto.ChangePasswordDTO;
import com.tombstone.backend.module.user.dto.ForgotPasswordDTO;
import com.tombstone.backend.module.user.dto.ResetPasswordDTO;
import com.tombstone.backend.module.user.dto.UpdateProfileDTO;
import com.tombstone.backend.module.user.service.AuthService;
import com.tombstone.backend.module.user.mapper.UserMapper;
import com.tombstone.backend.module.user.entity.User;
import com.tombstone.backend.module.user.vo.UserVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.BeanUtils;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户相关接口控制器
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@RestController
@RequestMapping("/tombstone/api/user")
@RequiredArgsConstructor
public class UserController {

  private final AuthService authService;
  private final UserMapper userMapper;

  /**
   * 获取销售人员列表
   */
  @GetMapping("/salespersons")
  public ApiResponse<List<UserVO>> getSalespersons() {
    // Role 3 is SALESPERSON
    List<User> users = userMapper.selectList(new LambdaQueryWrapper<User>().eq(User::getRole, 3));
    
    // 如果没有找到销售，尝试查找超级管理员作为备选
    if (users.isEmpty()) {
      users = userMapper.selectList(new LambdaQueryWrapper<User>().eq(User::getRole, 5));
    }
    
    List<UserVO> vos = users.stream().map(u -> {
      UserVO vo = new UserVO();
      BeanUtils.copyProperties(u, vo);
      return vo;
    }).collect(Collectors.toList());
    return ApiResponse.success(vos);
  }

  /**
   * 获取个人信息
   * 路径：GET /tombstone/api/user/profile
   *
   * @param userId 用户ID（从请求头获取）
   */
  @GetMapping("/profile")
  public ApiResponse<UserVO> getProfile(@RequestHeader(value = "X-User-Id", required = false) Long userId) {
    if (userId == null) {
      throw new IllegalArgumentException("用户ID不能为空，请先登录");
    }
    User user = userMapper.selectById(userId);
    if (user == null) {
      return ApiResponse.error(4004, "用户不存在");
    }
    UserVO vo = new UserVO();
    BeanUtils.copyProperties(user, vo);
    return ApiResponse.success(vo);
  }

  /**
   * 修改密码接口
   * 路径：POST /tombstone/api/user/password/change
   * 说明：包含密码强度校验、历史密码检查、Rate Limiting
   * Rate Limiting: 60秒内最多5次请求
   *
   * @param userId 用户ID（从请求头获取，实际应从JWT Token中解析）
   * @param dto    密码修改请求
   */
  @PostMapping("/password/change")
  @RateLimit(window = 60, maxRequests = 5) // 60秒内最多5次请求
  public ApiResponse<Void> changePassword(
      @RequestHeader(value = "X-User-Id", required = false) Long userId,
      @Valid @RequestBody ChangePasswordDTO dto) {
    
    // TODO: 实际应该从JWT Token中解析userId，这里先使用请求头
    if (userId == null) {
      throw new IllegalArgumentException("用户ID不能为空，请先登录");
    }

    authService.changePassword(userId, dto);
    return ApiResponse.success();
  }

  /**
   * 发送找回密码验证码
   * 路径：POST /tombstone/api/user/password/forgot
   *
   * @param dto 邮箱信息
   */
  @PostMapping("/password/forgot")
  @RateLimit(window = 60, maxRequests = 3) // 60秒内最多3次请求
  public ApiResponse<Void> sendForgotPasswordCode(@Valid @RequestBody ForgotPasswordDTO dto) {
    authService.sendForgotPasswordCode(dto);
    return ApiResponse.success();
  }

  /**
   * 重置密码（通过邮箱验证码）
   * 路径：POST /tombstone/api/user/password/reset
   *
   * @param dto 重置密码请求
   */
  @PostMapping("/password/reset")
  @RateLimit(window = 300, maxRequests = 5) // 5分钟内最多5次请求
  public ApiResponse<Void> resetPassword(@Valid @RequestBody ResetPasswordDTO dto) {
    authService.resetPassword(dto);
    return ApiResponse.success();
  }

  /**
   * 更新个人信息
   * 路径：PUT /tombstone/api/user/profile
   *
   * @param userId 用户ID（从请求头获取，实际应从JWT Token中解析）
   * @param dto    个人信息更新请求
   */
  @PutMapping("/profile")
  public ApiResponse<Void> updateProfile(
      @RequestHeader(value = "X-User-Id", required = false) Long userId,
      @Valid @RequestBody UpdateProfileDTO dto) {

    if (userId == null) {
      throw new IllegalArgumentException("用户ID不能为空，请先登录");
    }

    authService.updateProfile(userId, dto);
    return ApiResponse.success();
  }
}

