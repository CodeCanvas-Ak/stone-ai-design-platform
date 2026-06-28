package com.tombstone.backend.module.user.service;

/**
 * 验证码服务接口
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
public interface VerificationCodeService {

  /**
   * 生成并发送验证码（找回密码）
   *
   * @param email 邮箱
   * @return 是否发送成功
   */
  boolean sendPasswordResetCode(String email);

  /**
   * 生成并发送验证码（管理员注册）
   *
   * @param email 邮箱
   * @return 是否发送成功
   */
  boolean sendAdminRegisterCode(String email);

  /**
   * 生成并发送验证码（用户注册）
   *
   * @param email 邮箱
   * @return 是否发送成功
   */
  boolean sendRegisterCode(String email);

  /**
   * 验证验证码
   *
   * @param email 邮箱
   * @param code  验证码
   * @param type  类型：PASSWORD_RESET 或 ADMIN_REGISTER
   * @return 是否验证成功
   */
  boolean verifyCode(String email, String code, String type);

  /**
   * 使用验证码（标记为已使用）
   *
   * @param email 邮箱
   * @param code  验证码
   * @param type  类型
   * @return 是否使用成功
   */
  boolean useCode(String email, String code, String type);
}

