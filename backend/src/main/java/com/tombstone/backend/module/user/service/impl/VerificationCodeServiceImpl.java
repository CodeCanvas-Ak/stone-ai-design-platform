package com.tombstone.backend.module.user.service.impl;

import com.tombstone.backend.common.service.EmailService;
import com.tombstone.backend.module.user.service.VerificationCodeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 验证码服务实现类
 * 使用 Redis 存储验证码，自动过期
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VerificationCodeServiceImpl implements VerificationCodeService {

  private final StringRedisTemplate stringRedisTemplate;
  private final EmailService emailService;

  // 本地回退存储（在 Redis 不可用时）
  private final java.util.concurrent.ConcurrentHashMap<String, String> localStore = new java.util.concurrent.ConcurrentHashMap<>();
  private final java.util.concurrent.ConcurrentHashMap<String, Long> localExpire = new java.util.concurrent.ConcurrentHashMap<>();

  private static final int CODE_LENGTH = 6;
  private static final int EXPIRE_MINUTES = 10;

  public static final String TYPE_PASSWORD_RESET = "PASSWORD_RESET";
  public static final String TYPE_ADMIN_REGISTER = "ADMIN_REGISTER";
  public static final String TYPE_REGISTER = "REGISTER";

  private static final String REDIS_KEY_PREFIX = "verification:code:";

  @Override
  public boolean sendPasswordResetCode(String email) {
    String code = generateCode();
    boolean sent = emailService.sendPasswordResetCode(email, code);
    if (sent) {
      saveCode(email, code, TYPE_PASSWORD_RESET);
    }
    return sent;
  }

  @Override
  public boolean sendAdminRegisterCode(String email) {
    String code = generateCode();
    boolean sent = emailService.sendAdminRegisterCode(email, code);
    if (sent) {
      saveCode(email, code, TYPE_ADMIN_REGISTER);
    }
    return sent;
  }

  @Override
  public boolean sendRegisterCode(String email) {
    String code = generateCode();
    boolean sent = emailService.sendRegisterCode(email, code);
    // 无论邮件是否成功，保存验证码以便测试与本地环境使用
    saveCode(email, code, TYPE_REGISTER);
    log.info("REGISTER 验证码: {} -> {}", email, code);
    return sent;
  }

  @Override
  public boolean verifyCode(String email, String code, String type) {
    String key = buildKey(email, type);
    String storedCode = null;
    try {
      storedCode = stringRedisTemplate.opsForValue().get(key);
    } catch (Exception e) {
      log.warn("Redis 不可用，使用本地存储验证: {}", e.getMessage());
    }
    if (storedCode == null) {
      Long exp = localExpire.get(key);
      if (exp != null && exp > System.currentTimeMillis()) {
        storedCode = localStore.get(key);
      }
    }
    boolean valid = code != null && code.equals(storedCode);
    
    if (valid) {
      log.info("验证码验证成功: email={}, type={}", email, type);
    } else {
      log.warn("验证码验证失败: email={}, type={}, provided={}, stored={}", 
          email, type, code, storedCode);
    }
    
    return valid;
  }

  @Override
  public boolean useCode(String email, String code, String type) {
    String key = buildKey(email, type);
    String storedCode = null;
    try {
      storedCode = stringRedisTemplate.opsForValue().get(key);
    } catch (Exception e) {
      log.warn("Redis 不可用，使用本地存储删除: {}", e.getMessage());
    }
    if (storedCode == null) {
      storedCode = localStore.get(key);
    }
    
    if (code != null && code.equals(storedCode)) {
      // 验证码正确，删除它（防止重复使用）
      try {
        stringRedisTemplate.delete(key);
      } catch (Exception ignore) {}
      localStore.remove(key);
      localExpire.remove(key);
      log.info("验证码已使用并删除: email={}, type={}", email, type);
      return true;
    }
    
    return false;
  }

  /**
   * 生成6位数字验证码
   */
  private String generateCode() {
    Random random = new Random();
    StringBuilder code = new StringBuilder();
    for (int i = 0; i < CODE_LENGTH; i++) {
      code.append(random.nextInt(10));
    }
    return code.toString();
  }

  /**
   * 保存验证码到 Redis（自动过期）
   */
  private void saveCode(String email, String code, String type) {
    String key = buildKey(email, type);
    // 保存验证码，设置10分钟过期时间
    try {
      stringRedisTemplate.opsForValue().set(key, code, EXPIRE_MINUTES, TimeUnit.MINUTES);
      log.info("验证码已保存到 Redis: email={}, type={}, code={}, expire={}分钟", 
          email, type, code, EXPIRE_MINUTES);
    } catch (Exception e) {
      localStore.put(key, code);
      localExpire.put(key, System.currentTimeMillis() + EXPIRE_MINUTES * 60_000L);
      log.warn("Redis 不可用，验证码保存到本地: email={}, type={}, code={}", email, type, code);
    }
  }

  /**
   * 构建 Redis Key
   */
  private String buildKey(String email, String type) {
    return REDIS_KEY_PREFIX + type + ":" + email;
  }
}

