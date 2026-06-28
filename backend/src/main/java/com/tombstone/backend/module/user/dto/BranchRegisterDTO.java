package com.tombstone.backend.module.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 陵园注册请求DTO
 * 需要管理员审批
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Data
public class BranchRegisterDTO {

  // 用户信息
  @NotBlank(message = "账号不能为空")
  @Size(min = 4, max = 20, message = "账号长度为4-20")
  private String account;

  @NotBlank(message = "密码不能为空")
  private String password;

  @NotBlank(message = "确认密码不能为空")
  private String confirmPassword;

  @NotBlank(message = "邮箱不能为空")
  @Email(message = "邮箱格式不正确")
  private String email;

  @NotBlank(message = "邮箱验证码不能为空")
  private String emailCode;

  // 陵园信息
  @NotBlank(message = "陵园名称不能为空")
  private String branchName;

  @NotBlank(message = "地址不能为空")
  private String address;

  private String region;

  @NotNull(message = "墓碑数量不能为空")
  private Integer tombstoneCount;

  private String contactPhone;

  private String contactPerson;

  private String regulation;
}

