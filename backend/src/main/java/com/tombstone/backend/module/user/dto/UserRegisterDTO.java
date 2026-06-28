package com.tombstone.backend.module.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 用户注册请求数据传输对象（DTO）
 *
 * 作用：承载前端注册表单提交的数据，并通过注解进行参数校验。
 * 关键点：
 * - 账号与密码为必填项，遵循长度约束；邮箱格式校验可选。
 * - 与前端校验保持一致，避免无效请求到达服务层。
 */

@Data
public class UserRegisterDTO {

  /**
   * 用户账号（必填）
   * 约束：长度 4-20，不能为空
   */
  @NotBlank(message = "账号不能为空")
  @Size(min = 4, max = 20, message = "账号长度为4-20")
  private String account;

  /**
   * 用户密码（必填）
   * 约束：长度 6-32，不能为空
   */
  @NotBlank(message = "密码不能为空")
  @Size(min = 6, max = 32, message = "密码长度为6-32")
  private String password;

  /**
   * 邮箱（可选）
   * 约束：符合 Email 格式
   */
  @Email(message = "邮箱格式不正确")
  private String email;

  /**
   * 手机号（可选）
   */
  private String phone;

  /**
   * 用户语言/地区，用来适配多语言（可选）
   */
  private String locale;
  /**
   * 用户角色（可选）
   */
  private Integer role;

  /**
   * 邮箱验证码（注册时必填）
   */
  @NotBlank(message = "验证码不能为空")
  private String emailCode;

  /**
   * 邀请码/角色验证码（非普通用户必填）
   * 由超级用户生成，用于注册特殊角色（管理员、销售员、陵园管理员）
   */
  private String inviteCode;

  /**
   * 陵园名称（注册陵园管理员时必填）
   */
  private String branchName;

  /**
   * 陵园区域（注册陵园管理员时可选）
   */
  private String branchRegion;

  /**
   * 陵园管理条例（注册陵园管理员时可选）
   */
  private String branchRegulation;
}

