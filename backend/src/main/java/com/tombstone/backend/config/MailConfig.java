package com.tombstone.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

/**
 * 邮箱配置类
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Configuration
public class MailConfig {

  @Value("${spring.mail.host:smtp.example.com}")
  private String host;

  @Value("${spring.mail.port:587}")
  private int port;

  @Value("${spring.mail.username:your_email@example.com}")
  private String username;

  @Value("${spring.mail.password:your_email_password}")
  private String password;

  @Bean
  public JavaMailSender javaMailSender() {
    JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
    mailSender.setHost(host);
    mailSender.setPort(port);
    mailSender.setUsername(username);
    mailSender.setPassword(password);

    Properties props = mailSender.getJavaMailProperties();
    props.put("mail.transport.protocol", "smtp");
    props.put("mail.smtp.auth", "true");
    props.put("mail.smtp.starttls.enable", "true");
    props.put("mail.smtp.starttls.required", "true");
    props.put("mail.debug", "false");

    return mailSender;
  }
}

