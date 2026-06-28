package com.tombstone.backend.common.response;

/**
 * 统一业务状态码定义
 *
 * 说明：
 * - SUCCESS：请求成功统一码。
 * - 4xxx：客户端错误（登录失败、参数错误、资源不存在/已存在）。
 * - 5xxx：服务端业务错误（如注册入库失败）。
 * - 负数：通用服务器内部错误。
 */

public interface ResultCode {

  int SUCCESS = 0;

  // 登录相关
  int LOGIN_ERROR = 4001;

  // 参数校验错误
  int VALID_ERROR = 4000;

  // 用户不存在
  int USER_NOT_EXIST = 4002;

  // 用户已存在
  int USER_EXIST = 4003;

  // 注册失败
  int REGISTER_ERROR = 5001;



  // 服务器内部错误
  int SERVER_ERROR = -1;
}
