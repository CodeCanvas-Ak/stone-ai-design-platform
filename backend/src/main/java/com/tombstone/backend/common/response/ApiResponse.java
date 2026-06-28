package com.tombstone.backend.common.response;

import lombok.Data;

/**
 * 这个类是：
 *
 * @author: song sing
 * @date: 2025/11/19 14:13
 * @version: 1.0
 */
@Data
public class ApiResponse<T> {

  private Integer code;
  private String message;
  private T data;

  public static <T> ApiResponse<T> success(T data) {
    ApiResponse<T> resp = new ApiResponse<>();
    resp.setCode(0);
    resp.setMessage("success");
    resp.setData(data);
    return resp;
  }

  public static <T> ApiResponse<T> success() {
    return success(null);
  }

  public static <T> ApiResponse<T> error(Integer code, String message) {
    ApiResponse<T> resp = new ApiResponse<>();
    resp.setCode(code);
    resp.setMessage(message);
    resp.setData(null);
    return resp;
  }
}
