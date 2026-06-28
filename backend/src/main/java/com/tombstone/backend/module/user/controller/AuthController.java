package com.tombstone.backend.module.user.controller;

import com.tombstone.backend.common.annotation.RateLimit;
import com.tombstone.backend.module.user.dto.AdminRegisterDTO;
import com.tombstone.backend.module.user.dto.BranchRegisterDTO;
import com.tombstone.backend.module.user.dto.ForgotPasswordDTO;
import com.tombstone.backend.module.user.dto.SalespersonRegisterDTO;
import com.tombstone.backend.module.user.dto.UserLoginDTO;
import com.tombstone.backend.module.user.dto.UserRegisterDTO;
import com.tombstone.backend.module.user.service.AuthService;
import com.tombstone.backend.module.user.vo.LoginVO;
import com.tombstone.backend.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.tombstone.backend.module.user.dto.VerifyCodeDTO;

/**
 * 认证相关接口控制器
 *
 * 职责：对外提供登录与注册接口，负责请求入参校验与统一响应包装。
 * 路由前缀：/tombstone/api/auth
 */
@RestController
@RequestMapping("/tombstone/api/auth")
@RequiredArgsConstructor
public class AuthController {

  private final AuthService authService;

  /**
   * 用户登录接口
   * 路径：POST /tombstone/api/auth/login
   * 入参：账号与密码（后端进行存在性与密码匹配校验）
   * 出参：登录信息（包含 token、基础用户信息）
   */
  @PostMapping("/login")
  public ApiResponse<LoginVO> login(@Valid @RequestBody UserLoginDTO dto) {
    LoginVO vo = authService.login(dto);
    return ApiResponse.success(vo);
  }
  /**
   * 用户注册接口
   * 路径：POST /tombstone/api/auth/register
   * 入参：注册信息（账号、密码、邮箱、验证码等，包含参数校验）
   * 出参：无（成功返回 code=0，失败由异常统一处理）
   */
  @PostMapping("/register")
  public ApiResponse<Void> register(@RequestBody @Valid UserRegisterDTO dto) {
    authService.register(dto);
    return ApiResponse.success();
  }

  /**
   * 发送注册验证码
   * 路径：POST /tombstone/api/auth/register/code
   * 说明：注册前需要先发送验证码到邮箱
   * Rate Limiting: 60秒内最多3次请求
   *
   * @param dto 邮箱信息
   */
  @PostMapping("/register/code")
  @RateLimit(window = 60, maxRequests = 3) // 60秒内最多3次请求
  public ApiResponse<Void> sendRegisterCode(@Valid @RequestBody ForgotPasswordDTO dto) {
    authService.sendRegisterCode(dto);
    return ApiResponse.success();
  }

  /**
   * 校验注册验证码
   * 路径：POST /tombstone/api/auth/register/code/verify
   */
  @PostMapping("/register/code/verify")
  public ApiResponse<Void> verifyRegisterCode(@Valid @RequestBody VerifyCodeDTO dto) {
    authService.verifyRegisterCode(dto.getEmail(), dto.getCode());
    return ApiResponse.success();
  }

  /**
   * 发送管理员注册验证码
   * 路径：POST /tombstone/api/auth/register/admin/code
   * 说明：管理员注册前需要先发送验证码到邮箱
   * Rate Limiting: 60秒内最多3次请求
   *
   * @param dto 邮箱信息
   */
  @PostMapping("/register/admin/code")
  @RateLimit(window = 60, maxRequests = 3)
  public ApiResponse<Void> sendAdminRegisterCode(@Valid @RequestBody ForgotPasswordDTO dto) {
    authService.sendAdminRegisterCode(dto);
    return ApiResponse.success();
  }

  /**
   * 管理员注册接口
   * 路径：POST /tombstone/api/auth/register/admin
   * 说明：需要邮箱验证码和管理员资格码
   *
   * @param dto 管理员注册请求
   */
  @PostMapping("/register/admin")
  @RateLimit(window = 300, maxRequests = 3)
  public ApiResponse<Void> registerAdmin(@Valid @RequestBody AdminRegisterDTO dto) {
    authService.registerAdmin(dto);
    return ApiResponse.success();
  }

  /**
   * 陵园注册接口
   * 路径：POST /tombstone/api/auth/register/branch
   * 说明：需要管理员审批
   *
   * @param dto 陵园注册请求
   */
  @PostMapping("/register/branch")
  @RateLimit(window = 300, maxRequests = 3)
  public ApiResponse<Void> registerBranch(@Valid @RequestBody BranchRegisterDTO dto) {
    authService.registerBranch(dto);
    return ApiResponse.success();
  }

  /**
   * 销售员注册接口
   * 路径：POST /tombstone/api/auth/register/salesperson
   * 说明：需要绑定陵园和邀请码
   *
   * @param dto 销售员注册请求
   */
  @PostMapping("/register/salesperson")
  @RateLimit(window = 300, maxRequests = 3)
  public ApiResponse<Void> registerSalesperson(@Valid @RequestBody SalespersonRegisterDTO dto) {
    authService.registerSalesperson(dto);
    return ApiResponse.success();
  }
}
