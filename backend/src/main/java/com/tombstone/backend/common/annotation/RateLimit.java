package com.tombstone.backend.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Rate Limiting 注解
 * 用于限制接口访问频率
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {

  /**
   * 时间窗口（秒）
   */
  int window() default 60;

  /**
   * 时间窗口内允许的最大请求次数
   */
  int maxRequests() default 5;
}

