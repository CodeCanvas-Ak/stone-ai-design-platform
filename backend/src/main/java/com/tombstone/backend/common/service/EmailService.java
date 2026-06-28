package com.tombstone.backend.common.service;

/**
 * 邮箱服务接口
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
public interface EmailService {

  /**
   * 发送验证码邮件
   *
   * @param to      接收邮箱
   * @param subject 邮件主题
   * @param content 邮件内容
   * @return 是否发送成功
   */
  boolean sendEmail(String to, String subject, String content);

  /**
   * 发送验证码邮件（用于找回密码）
   *
   * @param to   接收邮箱
   * @param code 验证码
   * @return 是否发送成功
   */
  boolean sendPasswordResetCode(String to, String code);

  /**
   * 发送验证码邮件（用于管理员注册）
   *
   * @param to   接收邮箱
   * @param code 验证码
   * @return 是否发送成功
   */
  boolean sendAdminRegisterCode(String to, String code);

  /**
   * 发送验证码邮件（用于用户注册）
   *
   * @param to   接收邮箱
   * @param code 验证码
   * @return 是否发送成功
   */
  boolean sendRegisterCode(String to, String code);
}

