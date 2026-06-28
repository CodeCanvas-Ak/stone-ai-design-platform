package com.tombstone.backend.common.service.impl;

import com.tombstone.backend.common.service.EmailService;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

/**
 * 邮箱服务实现类
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Slf4j
@Service
public class EmailServiceImpl implements EmailService {

  private final JavaMailSender mailSender;

  @Value("${spring.mail.username:your_email@example.com}")
  private String fromEmail;

  public EmailServiceImpl(JavaMailSender mailSender) {
    this.mailSender = mailSender;
  }

  @Override
  public boolean sendEmail(String to, String subject, String content) {
    try {
      MimeMessage message = mailSender.createMimeMessage();
      MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

      helper.setFrom(fromEmail);
      helper.setTo(to);
      helper.setSubject(subject);
      helper.setText(content, true); // true表示支持HTML

      mailSender.send(message);
      log.info("邮件发送成功: to={}, subject={}", to, subject);
      return true;
    } catch (Exception e) {
      log.error("邮件发送失败: to={}, subject={}", to, subject, e);
      return false;
    }
  }

  @Override
  public boolean sendPasswordResetCode(String to, String code) {
    String subject = "找回密码验证码";
    String content = String.format(
        "<div style='font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;'>" +
            "<h2 style='color: #333;'>找回密码验证码</h2>" +
            "<p style='font-size: 16px; color: #666;'>您正在找回密码，验证码为：</p>" +
            "<div style='background-color: #f5f5f5; padding: 20px; text-align: center; margin: 20px 0;'>" +
            "<span style='font-size: 32px; font-weight: bold; color: #1890ff; letter-spacing: 5px;'>%s</span>" +
            "</div>" +
            "<p style='font-size: 14px; color: #999;'>验证码有效期为10分钟，请勿泄露给他人。</p>" +
            "<p style='font-size: 14px; color: #999;'>如非本人操作，请忽略此邮件。</p>" +
            "</div>",
        code);
    return sendEmail(to, subject, content);
  }

  @Override
  public boolean sendAdminRegisterCode(String to, String code) {
    String subject = "管理员注册验证码";
    String content = String.format(
        "<div style='font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;'>" +
            "<h2 style='color: #333;'>管理员注册验证码</h2>" +
            "<p style='font-size: 16px; color: #666;'>您正在注册管理员账号，验证码为：</p>" +
            "<div style='background-color: #f5f5f5; padding: 20px; text-align: center; margin: 20px 0;'>" +
            "<span style='font-size: 32px; font-weight: bold; color: #1890ff; letter-spacing: 5px;'>%s</span>" +
            "</div>" +
            "<p style='font-size: 14px; color: #999;'>验证码有效期为10分钟，请勿泄露给他人。</p>" +
            "<p style='font-size: 14px; color: #999;'>如非本人操作，请忽略此邮件。</p>" +
            "</div>",
        code);
    return sendEmail(to, subject, content);
  }

  @Override
  public boolean sendRegisterCode(String to, String code) {
    String subject = "注册验证码";
    String content = String.format(
        "<div style='font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;'>" +
            "<h2 style='color: #333;'>注册验证码</h2>" +
            "<p style='font-size: 16px; color: #666;'>您正在注册账号，验证码为：</p>" +
            "<div style='background-color: #f5f5f5; padding: 20px; text-align: center; margin: 20px 0;'>" +
            "<span style='font-size: 32px; font-weight: bold; color: #1890ff; letter-spacing: 5px;'>%s</span>" +
            "</div>" +
            "<p style='font-size: 14px; color: #999;'>验证码有效期为10分钟，请勿泄露给他人。</p>" +
            "<p style='font-size: 14px; color: #999;'>如非本人操作，请忽略此邮件。</p>" +
            "</div>",
        code);
    return sendEmail(to, subject, content);
  }
}

