package com.tombstone.backend.common.exception;

import com.tombstone.backend.common.response.ApiResponse;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;
import org.springframework.validation.FieldError;
import java.io.IOException;

/**
 * 这个类是：
 *
 * @author: song sing
 * @date: 2025/11/19 14:28
 * @version: 1.0
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  /**
   * 客户端断开连接异常（通常忽略或记录警告）
   */
  @ExceptionHandler({AsyncRequestNotUsableException.class})
  public void handleAsyncRequestNotUsableException(Exception e) {
    log.warn("客户端已断开连接: {}", e.getMessage());
  }

  /**
   * IO异常（可能是Broken pipe等）
   */
  @ExceptionHandler(IOException.class)
  public void handleIOException(IOException e) {
    if (e.getMessage() != null && (e.getMessage().contains("Broken pipe") || e.getMessage().contains("connection abort"))) {
        log.warn("客户端连接中断: {}", e.getMessage());
        return;
    }
    log.error("IO异常", e);
  }

  /**
   * 业务异常（主动抛出的）
   */
  @ExceptionHandler(BizException.class)
  public ApiResponse<Void> handleBizException(BizException e) {
    return ApiResponse.error(e.getCode(), e.getMessage());
  }

  /**
   * @Valid 校验失败（RequestBody 对象参数）
   */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ApiResponse<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
    FieldError fieldError = e.getBindingResult().getFieldError();
    String msg = fieldError != null ? fieldError.getDefaultMessage() : "参数校验失败";
    return ApiResponse.error(4000, msg);
  }

  /**
   * @Validated 校验失败（例如 GET 请求的单个参数）
   */
  @ExceptionHandler(ConstraintViolationException.class)
  public ApiResponse<Void> handleConstraintViolation(ConstraintViolationException e) {
    return ApiResponse.error(4000, e.getMessage());
  }

  /**
   * 兜底异常（所有没被上面捕获的）
   */
  @ExceptionHandler(Exception.class)
  public ApiResponse<Void> handleException(Exception e) {
    log.error("【系统异常】", e);
    return ApiResponse.error(-1, "服务器内部错误");
  }
}
