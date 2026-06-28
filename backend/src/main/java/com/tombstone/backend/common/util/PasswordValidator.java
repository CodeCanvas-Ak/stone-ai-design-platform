package com.tombstone.backend.common.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 密码校验工具类
 * 与前端 src/utils/password.ts 同步实现强密码校验策略
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
public class PasswordValidator {

  // 常见弱密码黑名单
  private static final List<String> WEAK_PASSWORDS = Arrays.asList(
      "123456",
      "password",
      "12345678",
      "123456789",
      "1234567890",
      "qwerty",
      "admin123"
  );

  /**
   * 密码校验结果
   */
  public static class ValidationResult {
    private final boolean valid;
    private final List<String> errors;

    public ValidationResult(boolean valid, List<String> errors) {
      this.valid = valid;
      this.errors = errors != null ? errors : new ArrayList<>();
    }

    public boolean isValid() {
      return valid;
    }

    public List<String> getErrors() {
      return errors;
    }

    public String getFirstError() {
      return errors.isEmpty() ? null : errors.get(0);
    }
  }

  /**
   * 校验密码
   *
   * @param password 待校验的密码
   * @param username 用户名（可选，用于检查密码是否包含用户名）
   * @return 校验结果
   */
  public static ValidationResult validate(String password, String username) {
    List<String> errors = new ArrayList<>();

    if (password == null || password.isEmpty()) {
      return new ValidationResult(false, Arrays.asList("请输入密码"));
    }

    // 1. 长度检查（至少12个字符）
    if (password.length() < 12) {
      errors.add("密码长度至少12个字符");
    }

    // 2. 字符类型检查（大写字母、小写字母、数字、特殊字符）
    boolean hasUpper = password.matches(".*[A-Z].*");
    boolean hasLower = password.matches(".*[a-z].*");
    boolean hasNumber = password.matches(".*[0-9].*");
    boolean hasSpecial = password.matches(".*[^A-Za-z0-9].*");

    if (!hasUpper || !hasLower || !hasNumber || !hasSpecial) {
      errors.add("必须包含大小写字母、数字和特殊字符");
    }

    // 3. 弱密码检查
    if (WEAK_PASSWORDS.contains(password.toLowerCase())) {
      errors.add("不允许使用常见弱密码");
    }

    // 4. 连续重复字符检查（如 "aaa"）
    if (hasRepeatedChars(password, 3)) {
      errors.add("不允许使用连续重复字符 (如 \"aaa\")");
    }

    // 5. 连续字符检查（如 "123", "abc"）
    if (hasSequentialChars(password, 3)) {
      errors.add("不允许使用连续字符 (如 \"123\", \"abc\")");
    }

    // 6. 用户名检查
    if (username != null && !username.isEmpty()) {
      if (password.toLowerCase().contains(username.toLowerCase())) {
        errors.add("密码禁止包含用户名");
      }
    }

    return new ValidationResult(errors.isEmpty(), errors);
  }

  /**
   * 检查是否有重复字符
   *
   * @param str      待检查的字符串
   * @param minCount 最少重复次数
   * @return true 如果有重复字符
   */
  private static boolean hasRepeatedChars(String str, int minCount) {
    if (str.length() < minCount) {
      return false;
    }

    for (int i = 0; i <= str.length() - minCount; i++) {
      char c = str.charAt(i);
      boolean allSame = true;
      for (int j = 1; j < minCount; j++) {
        if (str.charAt(i + j) != c) {
          allSame = false;
          break;
        }
      }
      if (allSame) {
        return true;
      }
    }
    return false;
  }

  /**
   * 检查是否有连续字符（如 "123", "abc"）
   *
   * @param str      待检查的字符串
   * @param minLength 最小连续长度
   * @return true 如果有连续字符
   */
  private static boolean hasSequentialChars(String str, int minLength) {
    if (str.length() < minLength) {
      return false;
    }

    String lowerStr = str.toLowerCase();
    for (int i = 0; i <= lowerStr.length() - minLength; i++) {
      String slice = lowerStr.substring(i, i + minLength);
      if (isSequential(slice)) {
        return true;
      }
      // 检查反向序列（如 "321"）
      String reverseSlice = new StringBuilder(slice).reverse().toString();
      if (isSequential(reverseSlice)) {
        return true;
      }
    }
    return false;
  }

  /**
   * 检查字符串是否为连续字符（如 "123", "abc"）
   *
   * @param str 待检查的字符串
   * @return true 如果是连续字符
   */
  private static boolean isSequential(String str) {
    if (str.length() < 2) {
      return false;
    }

    int[] codePoints = str.chars().toArray();
    for (int i = 0; i < codePoints.length - 1; i++) {
      if (codePoints[i + 1] != codePoints[i] + 1) {
        return false;
      }
    }
    return true;
  }
}

