package com.tombstone.backend.module.user.service;

import com.tombstone.backend.module.user.dto.AdminRegisterDTO;
import com.tombstone.backend.module.user.dto.BranchRegisterDTO;
import com.tombstone.backend.module.user.dto.ChangePasswordDTO;
import com.tombstone.backend.module.user.dto.ForgotPasswordDTO;
import com.tombstone.backend.module.user.dto.ResetPasswordDTO;
import com.tombstone.backend.module.user.dto.SalespersonRegisterDTO;
import com.tombstone.backend.module.user.dto.UpdateProfileDTO;
import com.tombstone.backend.module.user.dto.UserLoginDTO;
import com.tombstone.backend.module.user.dto.UserRegisterDTO;
import com.tombstone.backend.module.user.vo.LoginVO;

/**
 * 认证服务接口
 *
 * 作用：定义用户登录与注册的核心业务行为。
 * 说明：接口仅声明行为，具体逻辑由实现类承担（如数据库操作、加密与异常处理）。
 */

public interface AuthService {

  /**
   * 用户登录
   *
   * @param dto 前端传来的账号和密码
   * @return 登录结果（包含用户信息 + token）
   */
  LoginVO login(UserLoginDTO dto);

  /**
   * 用户注册
   *
   * @param dto 前端传来的注册信息（包含账号、密码、邮箱等）
   */
  void register(UserRegisterDTO dto);

  /**
   * 修改密码
   *
   * @param userId 用户ID
   * @param dto    密码修改请求
   */
  void changePassword(Long userId, ChangePasswordDTO dto);

  /**
   * 发送找回密码验证码
   *
   * @param dto 邮箱信息
   */
  void sendForgotPasswordCode(ForgotPasswordDTO dto);

  /**
   * 重置密码（通过邮箱验证码）
   *
   * @param dto 重置密码请求
   */
  void resetPassword(ResetPasswordDTO dto);

  /**
   * 发送注册验证码
   *
   * @param dto 邮箱信息
   */
  void sendRegisterCode(ForgotPasswordDTO dto);

  /**
   * 校验注册验证码
   *
   * @param email 邮箱
   * @param code 验证码
   */
  void verifyRegisterCode(String email, String code);

  /**
   * 发送管理员注册验证码
   *
   * @param dto 邮箱信息
   */
  void sendAdminRegisterCode(ForgotPasswordDTO dto);

  /**
   * 管理员注册（通过邮箱验证码和资格码）
   *
   * @param dto 管理员注册请求
   */
  void registerAdmin(AdminRegisterDTO dto);

  /**
   * 陵园注册（需要管理员审批）
   *
   * @param dto 陵园注册请求
   */
  void registerBranch(BranchRegisterDTO dto);

  /**
   * 销售员注册（需要绑定陵园）
   *
   * @param dto 销售员注册请求
   */
  void registerSalesperson(SalespersonRegisterDTO dto);

  /**
   * 更新用户个人信息
   *
   * @param userId 用户ID
   * @param dto    个人信息更新请求
   */
  void updateProfile(Long userId, UpdateProfileDTO dto);
}
