package com.tombstone.backend.common.exception;

import lombok.Getter;

/**
 * 这个类是：
 *
 * @author: song sing
 * @date: 2025/11/19 14:24
 * @version: 1.0
 */

@Getter
public class BizException extends RuntimeException {

  private final Integer code;

  public BizException(Integer code, String message) {
    super(message);
    this.code = code;
  }
}