package com.tombstone.backend.common.aspect;

import com.tombstone.backend.common.annotation.RateLimit;
import com.tombstone.backend.common.exception.BizException;
import com.tombstone.backend.common.response.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Rate Limiting 切面
 * 实现接口访问频率限制
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Slf4j
@Aspect
@Component
public class RateLimitAspect {
  private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(RateLimitAspect.class);

  /**
   * 存储每个用户在每个时间窗口的请求计数
   * Key: userId + ":" + 时间窗口开始时间戳
   * Value: 请求计数
   */
  private final Map<String, WindowInfo> requestWindows = new ConcurrentHashMap<>();

  @Around("@annotation(com.tombstone.backend.common.annotation.RateLimit)")
  public Object rateLimit(ProceedingJoinPoint joinPoint) throws Throwable {
    MethodSignature signature = (MethodSignature) joinPoint.getSignature();
    Method method = signature.getMethod();
    RateLimit rateLimit = method.getAnnotation(RateLimit.class);

    if (rateLimit == null) {
      return joinPoint.proceed();
    }

    // 获取用户标识（优先从请求头获取，否则使用IP）
    String userKey = getUserKey();
    int windowSeconds = rateLimit.window();
    int maxRequests = rateLimit.maxRequests();

    long currentTime = System.currentTimeMillis();
    long windowStart = (currentTime / (windowSeconds * 1000L)) * (windowSeconds * 1000L);
    String key = userKey + ":" + windowStart;

    WindowInfo windowInfo = requestWindows.computeIfAbsent(key, k -> new WindowInfo(windowStart));
    
    // 检查是否过期（窗口已切换）
    if (windowInfo.getWindowStart() != windowStart) {
      windowInfo = new WindowInfo(windowStart);
      requestWindows.put(key, windowInfo);
    }

    // 增加计数并检查
    int count = windowInfo.incrementAndGet();
    
    // 清理过期窗口（避免内存泄漏）
    cleanupExpiredWindows(currentTime, windowSeconds);

    if (count > maxRequests) {
      log.warn("Rate limit exceeded for user: {}, count: {}/{}", userKey, count, maxRequests);
      throw new BizException(4290, String.format("请求过于频繁，请%d秒后再试", windowSeconds));
    }

    log.debug("Rate limit check passed for user: {}, count: {}/{}", userKey, count, maxRequests);
    return joinPoint.proceed();
  }

  /**
   * 获取用户标识（优先从请求头获取userId，否则使用IP）
   */
  private String getUserKey() {
    ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
    if (attributes == null) {
      return "unknown";
    }

    HttpServletRequest request = attributes.getRequest();
    String userId = request.getHeader("X-User-Id");
    if (userId != null && !userId.isEmpty()) {
      return "user:" + userId;
    }

    // 使用IP作为标识
    String ip = getClientIp(request);
    return "ip:" + ip;
  }

  /**
   * 获取客户端IP
   */
  private String getClientIp(HttpServletRequest request) {
    String ip = request.getHeader("X-Forwarded-For");
    if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
      ip = request.getHeader("Proxy-Client-IP");
    }
    if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
      ip = request.getHeader("WL-Proxy-Client-IP");
    }
    if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
      ip = request.getRemoteAddr();
    }
    return ip;
  }

  /**
   * 清理过期的窗口信息
   */
  private void cleanupExpiredWindows(long currentTime, int windowSeconds) {
    long expireTime = currentTime - (windowSeconds * 2 * 1000L); // 保留最近2个窗口
    requestWindows.entrySet().removeIf(entry -> entry.getValue().getWindowStart() < expireTime);
  }

  /**
   * 时间窗口信息
   */
  private static class WindowInfo {
    private final long windowStart;
    private final AtomicInteger count = new AtomicInteger(0);

    public WindowInfo(long windowStart) {
      this.windowStart = windowStart;
    }

    public long getWindowStart() {
      return windowStart;
    }

    public int incrementAndGet() {
      return count.incrementAndGet();
    }
  }
}

