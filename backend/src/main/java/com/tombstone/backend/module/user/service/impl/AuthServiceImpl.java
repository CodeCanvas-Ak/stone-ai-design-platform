package com.tombstone.backend.module.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.tombstone.backend.common.exception.BizException;
import com.tombstone.backend.common.util.PasswordValidator;
import com.tombstone.backend.module.user.dto.AdminRegisterDTO;
import com.tombstone.backend.module.user.dto.BranchRegisterDTO;
import com.tombstone.backend.module.user.dto.ChangePasswordDTO;
import com.tombstone.backend.module.user.dto.ForgotPasswordDTO;
import com.tombstone.backend.module.user.dto.ResetPasswordDTO;
import com.tombstone.backend.module.user.dto.SalespersonRegisterDTO;
import com.tombstone.backend.module.user.dto.UpdateProfileDTO;
import com.tombstone.backend.module.user.dto.UserLoginDTO;
import com.tombstone.backend.module.user.dto.UserRegisterDTO;
import com.tombstone.backend.module.user.entity.PasswordHistory;
import com.tombstone.backend.module.user.entity.User;
import com.tombstone.backend.module.user.mapper.PasswordHistoryMapper;
import com.tombstone.backend.module.user.mapper.UserMapper;
import com.tombstone.backend.module.user.service.AuthService;
import com.tombstone.backend.module.user.service.VerificationCodeService;
import com.tombstone.backend.module.user.service.impl.VerificationCodeServiceImpl;
import com.tombstone.backend.module.user.vo.LoginVO;
import com.tombstone.backend.module.user.convert.UserConvert;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.Base64;
import java.nio.charset.StandardCharsets;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.tombstone.backend.module.user.mapper.UsedInviteCodeMapper;
import com.tombstone.backend.module.user.entity.UsedInviteCode;
import com.tombstone.backend.module.branch.mapper.BranchMapper;
import com.tombstone.backend.module.userbranchrole.mapper.UserBranchRoleMapper;
import com.tombstone.backend.module.branch.entity.Branch;
import com.tombstone.backend.module.userbranchrole.entity.UserBranchRole;
import java.time.LocalDateTime;

/**
 * 认证服务实现
 *
 * 说明：
 * - 登录：查询用户、校验密码、生成 token、返回登录视图对象。
 * - 注册：幂等检查（账号唯一）、密码加密、持久化入库、异常处理与事务回滚。
 */

import com.tombstone.backend.module.systemlog.service.SystemLogService;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

  private final UserMapper userMapper;
  private final PasswordHistoryMapper passwordHistoryMapper;
  private final VerificationCodeService verificationCodeService;
  private final ObjectMapper objectMapper;
  private final UsedInviteCodeMapper usedInviteCodeMapper;
  private final BranchMapper branchMapper;
  private final UserBranchRoleMapper userBranchRoleMapper;
  private final SystemLogService systemLogService;

  private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

  // 记录最近多少次密码历史
  private static final int PASSWORD_HISTORY_LIMIT = 5;

  @Override
  public LoginVO login(UserLoginDTO dto) {
    /**
     * 步骤一：根据账号查询用户
     * 数据库操作：使用 MyBatis-Plus 的 LambdaQueryWrapper 拼装条件
     */
    User user = userMapper.selectOne(
        new LambdaQueryWrapper<User>()
            .eq(User::getAccount, dto.getAccount())
    );

    /**
     * 步骤二：输入校验 - 用户存在性
     * 错误处理：若不存在，抛出业务异常（统一错误码）
     */
    if (user == null) {
      throw new BizException(4001, "账号或密码错误");
    }

    /**
     * 步骤三：输入校验 - 密码正确性
     * 实现：BCrypt 加密算法进行密码匹配校验
     */
    if (!encoder.matches(dto.getPassword(), user.getPassword())) {
      throw new BizException(4001, "账号或密码错误");
    }

    /**
     * 步骤四：令牌生成
     * 实现：使用 UUID 作为临时 token（后续可替换为 JWT）
     */
    String token = UUID.randomUUID().toString().replace("-", "");

    /**
     * 步骤五：结果封装
     * 实现：使用 MapStruct（UserConvert）转换为视图对象，并附带 token
     */
    // 自动生成返回值只有 account 和 role
//    LoginVO vo = UserConvert.INSTANCE.toLoginVO(user);
//    vo.setToken(token);


    //非自动生成形式
    LoginVO vo = new LoginVO();
    vo.setUserId(user.getId());
    vo.setAccount(user.getAccount());
    vo.setRole(user.getRole());
    vo.setAvatarUrl(user.getAvatarUrl());
    vo.setToken(token);

    String roleLabel;
    Integer role = user.getRole();
    if (role != null) {
      switch (role) {
        case 2:
          roleLabel = "管理员";
          break;
        case 3:
          roleLabel = "销售";
          break;
        case 4:
          roleLabel = "陵园管理员";
          break;
        case 5:
          roleLabel = "超级用户";
          break;
        case 1:
          roleLabel = "用户";
          break;
        default:
          roleLabel = "用户";
          break;
      }
    } else {
      roleLabel = "用户";
    }

    String message = roleLabel + " " + user.getAccount() + " 登录成功";

    // 记录登录日志
    systemLogService.recordLog(
        "info",
        "User",
        "Login",
        message,
        user.getAccount()
    );

    return vo;
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void register(UserRegisterDTO dto) {

    /**
     * 步骤一：邮箱验证码校验
     */
    if (dto.getEmail() == null || dto.getEmail().isBlank()) {
      throw new BizException(4011, "注册时必须提供邮箱");
    }

    boolean codeValid = verificationCodeService.verifyCode(
        dto.getEmail(), dto.getEmailCode(), VerificationCodeServiceImpl.TYPE_REGISTER);
    if (!codeValid) {
      throw new BizException(4010, "验证码无效或已过期");
    }

    /**
     * 步骤二：密码校验
     */
    PasswordValidator.ValidationResult validationResult = PasswordValidator.validate(
        dto.getPassword(), dto.getAccount());
    if (!validationResult.isValid()) {
      throw new BizException(4004, validationResult.getFirstError());
    }

    /**
     * 步骤三：幂等检查 - 账号唯一性
     * 数据库操作：根据 account 查询是否存在记录
     */
    LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(User::getAccount, dto.getAccount());
    User exist = userMapper.selectOne(wrapper);

    if (exist != null) {
      throw new BizException(4003, "账号已存在");
    }

    // 检查邮箱是否已被使用
    LambdaQueryWrapper<User> emailWrapper = new LambdaQueryWrapper<>();
    emailWrapper.eq(User::getEmail, dto.getEmail());
    Long emailCount = userMapper.selectCount(emailWrapper);
    if (emailCount > 0) {
      throw new BizException(4012, "该邮箱已被注册");
    }

    /**
     * 步骤三：构造实体并进行必要转换
     * 实现：密码使用 BCrypt 加密，MyBatis-Plus 自动填充时间字段
     */
    User user = new User();
    user.setAccount(dto.getAccount());
    user.setPassword(encoder.encode(dto.getPassword()));
    user.setEmail(dto.getEmail());
    user.setPhone(dto.getPhone());
    user.setLocale(dto.getLocale());

    // 角色处理：默认普通用户；禁止注册超级用户
    Integer role = dto.getRole();
    if (role == null) {
      role = 1; // 普通用户
    }
    if (role == 5) {
      throw new BizException(4013, "超级用户不可注册");
    }
    if (role < 1 || role > 5) {
      role = 1;
    }
    // 特殊角色需要校验超级用户邀请码
    String inviteCodeBase = null;
    if (role > 1) {
      inviteCodeBase = validateInviteCode(dto.getInviteCode(), role);
    }
    user.setRole(role);
    
    // 设置用户状态：普通用户默认为已审批，特殊角色需要审批
    if (role == 1) {
      user.setStatus(1); // 普通用户已审批
    } else {
      user.setStatus(0); // 特殊角色待审批
    }

    // createTime / updateTime 自动由 MyBatis-Plus 填充，不用手动设置

    /**
     * 步骤四：持久化入库
     * 错误处理：当影响行数不为 1 时，抛出业务异常并触发事务回滚
     */
    int rows = userMapper.insert(user);
    if (rows != 1) {
      throw new BizException(5001, "注册失败，请稍后重试");
    }

    // 陵园管理员自动创建陵园并关联
    if (role == 4) { // BRANCH_ADMIN
      if (dto.getBranchName() == null || dto.getBranchName().isBlank()) {
        throw new BizException(4015, "注册陵园管理员需提供陵园名称");
      }
      
      Branch branch = new Branch();
      branch.setName(dto.getBranchName());
      branch.setRegion(dto.getBranchRegion());
      branch.setRegulation(dto.getBranchRegulation());
      branch.setManagerId(user.getId());
      
      branchMapper.insert(branch);
      
      UserBranchRole ubr = new UserBranchRole();
      ubr.setUserId(user.getId());
      ubr.setBranchId(branch.getId());
      ubr.setRoleId(role);
      
      userBranchRoleMapper.insert(ubr);
    }

    // 记录邀请码已使用
    if (inviteCodeBase != null) {
      UsedInviteCode used = new UsedInviteCode();
      used.setCode(inviteCodeBase);
      used.setUserId(user.getId());
      usedInviteCodeMapper.insert(used);
    }

    // 记录初始密码到历史记录
    savePasswordHistory(user.getId(), user.getPassword());

    // 使用验证码（标记为已使用，防止重复使用）
    /*
    verificationCodeService.useCode(dto.getEmail(), dto.getEmailCode(), 
        VerificationCodeServiceImpl.TYPE_REGISTER);
    */
  }

  @Override
  public void sendRegisterCode(ForgotPasswordDTO dto) {
    User user = null;
    try {
      user = userMapper.selectOne(
          new LambdaQueryWrapper<User>()
              .eq(User::getEmail, dto.getEmail())
      );
    } catch (Exception e) {
      log.warn("查询邮箱是否已注册失败，继续发送验证码: {}", dto.getEmail(), e);
    }

    if (user != null) {
      throw new BizException(4012, "该邮箱已被注册");
    }

    verificationCodeService.sendRegisterCode(dto.getEmail());
  }

  @Override
  public void verifyRegisterCode(String email, String code) {
    if (!verificationCodeService.verifyCode(email, code, VerificationCodeServiceImpl.TYPE_REGISTER)) {
      throw new BizException(4013, "验证码错误或已过期");
    }
  }

  @Override
  public void sendAdminRegisterCode(ForgotPasswordDTO dto) {
    User user = null;
    try {
      user = userMapper.selectOne(
          new LambdaQueryWrapper<User>()
              .eq(User::getEmail, dto.getEmail())
      );
    } catch (Exception e) {
      log.warn("查询邮箱是否已注册失败，继续发送验证码: {}", dto.getEmail(), e);
    }

    if (user != null) {
      throw new BizException(4012, "该邮箱已被注册");
    }

    verificationCodeService.sendAdminRegisterCode(dto.getEmail());
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void changePassword(Long userId, ChangePasswordDTO dto) {
    // 1. 校验新密码和确认密码是否一致
    if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
      throw new BizException(4005, "新密码与确认密码不一致");
    }

    // 2. 查询用户
    User user = userMapper.selectById(userId);
    if (user == null) {
      throw new BizException(4006, "用户不存在");
    }

    // 3. 校验旧密码
    if (!encoder.matches(dto.getOldPassword(), user.getPassword())) {
      throw new BizException(4007, "旧密码错误");
    }

    // 4. 校验新密码强度
    PasswordValidator.ValidationResult validationResult = PasswordValidator.validate(
        dto.getNewPassword(), user.getAccount());
    if (!validationResult.isValid()) {
      throw new BizException(4004, validationResult.getFirstError());
    }

    // 5. 检查新密码是否与旧密码相同
    if (encoder.matches(dto.getNewPassword(), user.getPassword())) {
      throw new BizException(4008, "新密码不能与旧密码相同");
    }

    // 6. 检查新密码是否在历史密码中（最近5次）
    List<PasswordHistory> recentHistories = passwordHistoryMapper.selectRecentByUserId(
        userId, PASSWORD_HISTORY_LIMIT);
    String newPasswordHash = encoder.encode(dto.getNewPassword());
    for (PasswordHistory history : recentHistories) {
      if (encoder.matches(dto.getNewPassword(), history.getPasswordHash())) {
        throw new BizException(4009, "新密码不能与最近使用的密码相同");
      }
    }

    // 7. 保存当前密码到历史记录
    savePasswordHistory(userId, user.getPassword());

    // 8. 更新密码 - 使用 UpdateWrapper 显式更新 password 字段
    LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
    updateWrapper.eq(User::getId, userId)
        .set(User::getPassword, newPasswordHash);
    int rows = userMapper.update(null, updateWrapper);
    if (rows != 1) {
      throw new BizException(5002, "密码修改失败，请稍后重试");
    }

    // 9. 清理过期的历史密码记录（只保留最近N条）
    cleanupOldPasswordHistory(userId);
  }

  /**
   * 校验邀请码
   * 返回 base 部分，用于记录已使用
   */
  private String validateInviteCode(String code, Integer role) {
    if (code == null || code.isBlank()) {
      throw new BizException(4014, "注册该角色需要提供邀请码");
    }
    try {
      String[] parts = code.split("\\.");
      if (parts.length != 2) {
        throw new BizException(4014, "邀请码格式错误");
      }
      String base = parts[0];
      String sig = parts[1];

      // 验证签名（与前端算法保持一致：32位无符号累加）
      long h = 0L;
      for (int i = 0; i < base.length(); i++) {
        h = (h * 31 + (int) base.charAt(i)) & 0xffffffffL;
      }
      String expectedSig = Long.toHexString(h);
      if (!expectedSig.equalsIgnoreCase(sig)) {
        throw new BizException(4014, "邀请码无效");
      }

      // 检查是否已使用
      Long usedCount = usedInviteCodeMapper.selectCount(
          new LambdaQueryWrapper<UsedInviteCode>().eq(UsedInviteCode::getCode, base)
      );
      if (usedCount > 0) {
        throw new BizException(4014, "邀请码已被使用");
      }

      // 解析 Payload
      String json = new String(Base64.getDecoder().decode(base), StandardCharsets.UTF_8);
      JsonNode node = objectMapper.readTree(json);

      // 验证过期时间
      long exp = node.get("exp").asLong();
      long now = System.currentTimeMillis() / 1000;
      if (exp < now) {
        throw new BizException(4014, "邀请码已过期");
      }

      // 验证角色类型
      String kind = node.get("k").asText();
      String expectedKind = switch (role) {
        case 2 -> "admin";
        case 3 -> "sales";
        case 4 -> "branch";
        default -> "";
      };
      
      log.info("Invite code validation: kind={}, expectedKind={}", kind, expectedKind);

      if (!expectedKind.equals(kind)) {
        throw new BizException(4014, "邀请码角色类型不匹配");
      }

      return base;

    } catch (BizException e) {
      throw e;
    } catch (Exception e) {
      log.error("邀请码验证失败", e);
      throw new BizException(4014, "邀请码无效");
    }
  }

  /**
   * 保存密码历史记录
   */
  private void savePasswordHistory(Long userId, String passwordHash) {
    PasswordHistory history = new PasswordHistory();
    history.setUserId(userId);
    history.setPasswordHash(passwordHash);
    passwordHistoryMapper.insert(history);
  }

  /**
   * 清理过期的密码历史记录，只保留最近N条
   */
  private void cleanupOldPasswordHistory(Long userId) {
    List<PasswordHistory> allHistories = passwordHistoryMapper.selectRecentByUserId(
        userId, PASSWORD_HISTORY_LIMIT + 10); // 多查一些，确保能清理

    if (allHistories.size() > PASSWORD_HISTORY_LIMIT) {
      // 删除超出限制的记录
      List<PasswordHistory> toDelete = allHistories.subList(
          PASSWORD_HISTORY_LIMIT, allHistories.size());
      for (PasswordHistory history : toDelete) {
        passwordHistoryMapper.deleteById(history.getId());
      }
    }
  }

  @Override
  public void sendForgotPasswordCode(ForgotPasswordDTO dto) {
    // 检查邮箱是否存在
    User user = userMapper.selectOne(
        new LambdaQueryWrapper<User>()
            .eq(User::getEmail, dto.getEmail())
    );

    if (user == null) {
      // 为了安全，不提示邮箱不存在，统一返回成功
      log.warn("邮箱不存在，但返回成功以保护隐私: {}", dto.getEmail());
      return;
    }

    // 发送验证码
    verificationCodeService.sendPasswordResetCode(dto.getEmail());
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void resetPassword(ResetPasswordDTO dto) {
    // 1. 校验新密码和确认密码是否一致
    if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
      throw new BizException(4005, "新密码与确认密码不一致");
    }

    // 2. 校验新密码强度
    PasswordValidator.ValidationResult validationResult = PasswordValidator.validate(
        dto.getNewPassword(), null);
    if (!validationResult.isValid()) {
      throw new BizException(4004, validationResult.getFirstError());
    }

    // 3. 验证验证码
    boolean valid = verificationCodeService.verifyCode(
        dto.getEmail(), dto.getCode(), VerificationCodeServiceImpl.TYPE_PASSWORD_RESET);
    if (!valid) {
      throw new BizException(4010, "验证码无效或已过期");
    }

    // 4. 查询用户
    User user = userMapper.selectOne(
        new LambdaQueryWrapper<User>()
            .eq(User::getEmail, dto.getEmail())
    );

    if (user == null) {
      throw new BizException(4006, "用户不存在");
    }

    // 5. 检查新密码是否与旧密码相同
    if (encoder.matches(dto.getNewPassword(), user.getPassword())) {
      throw new BizException(4008, "新密码不能与旧密码相同");
    }

    // 6. 检查新密码是否在历史密码中
    List<PasswordHistory> recentHistories = passwordHistoryMapper.selectRecentByUserId(
        user.getId(), PASSWORD_HISTORY_LIMIT);
    for (PasswordHistory history : recentHistories) {
      if (encoder.matches(dto.getNewPassword(), history.getPasswordHash())) {
        throw new BizException(4009, "新密码不能与最近使用的密码相同");
      }
    }

    // 7. 保存当前密码到历史记录
    savePasswordHistory(user.getId(), user.getPassword());

    // 8. 更新密码 - 使用 UpdateWrapper 显式更新 password 字段
    String newPasswordHash = encoder.encode(dto.getNewPassword());
    LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
    updateWrapper.eq(User::getId, user.getId())
        .set(User::getPassword, newPasswordHash);
    int rows = userMapper.update(null, updateWrapper);
    if (rows != 1) {
      throw new BizException(5002, "密码重置失败，请稍后重试");
    }

    // 9. 使用验证码（标记为已使用）
    verificationCodeService.useCode(dto.getEmail(), dto.getCode(), 
        VerificationCodeServiceImpl.TYPE_PASSWORD_RESET);

    // 10. 清理过期的历史密码记录
    cleanupOldPasswordHistory(user.getId());
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void registerAdmin(AdminRegisterDTO dto) {
    // 1. 校验密码一致性
    if (!dto.getPassword().equals(dto.getConfirmPassword())) {
      throw new BizException(4005, "新密码与确认密码不一致");
    }

    // 2. 校验密码强度
    PasswordValidator.ValidationResult validationResult = PasswordValidator.validate(
        dto.getPassword(), dto.getAccount());
    if (!validationResult.isValid()) {
      throw new BizException(4004, validationResult.getFirstError());
    }

    // 3. 验证邮箱验证码
    boolean codeValid = verificationCodeService.verifyCode(
        dto.getEmail(), dto.getEmailCode(), VerificationCodeServiceImpl.TYPE_ADMIN_REGISTER);
    if (!codeValid) {
      throw new BizException(4010, "验证码无效或已过期");
    }

    // 4. 验证管理员邀请码
    String inviteCodeBase = validateInviteCode(dto.getQualificationCode(), 2); // 角色2 = 管理员

    // 5. 检查账号唯一性
    LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(User::getAccount, dto.getAccount());
    User exist = userMapper.selectOne(wrapper);
    if (exist != null) {
      throw new BizException(4003, "账号已存在");
    }

    // 6. 检查邮箱唯一性
    LambdaQueryWrapper<User> emailWrapper = new LambdaQueryWrapper<>();
    emailWrapper.eq(User::getEmail, dto.getEmail());
    Long emailCount = userMapper.selectCount(emailWrapper);
    if (emailCount > 0) {
      throw new BizException(4012, "该邮箱已被注册");
    }

    // 7. 创建管理员用户
    User user = new User();
    user.setAccount(dto.getAccount());
    user.setPassword(encoder.encode(dto.getPassword()));
    user.setEmail(dto.getEmail());
    user.setRole(2); // 管理员角色
    user.setStatus(1); // 已审批（管理员注册即生效）

    int rows = userMapper.insert(user);
    if (rows != 1) {
      throw new BizException(5001, "注册失败，请稍后重试");
    }

    // 8. 使用验证码和邀请码
    verificationCodeService.useCode(dto.getEmail(), dto.getEmailCode(), 
        VerificationCodeServiceImpl.TYPE_ADMIN_REGISTER);
    
    UsedInviteCode used = new UsedInviteCode();
    used.setCode(inviteCodeBase);
    used.setUserId(user.getId());
    usedInviteCodeMapper.insert(used);

    // 9. 记录初始密码
    savePasswordHistory(user.getId(), user.getPassword());
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void registerBranch(BranchRegisterDTO dto) {
    // 1. 校验密码一致性
    if (!dto.getPassword().equals(dto.getConfirmPassword())) {
      throw new BizException(4005, "新密码与确认密码不一致");
    }

    // 2. 校验密码强度
    PasswordValidator.ValidationResult validationResult = PasswordValidator.validate(
        dto.getPassword(), dto.getAccount());
    if (!validationResult.isValid()) {
      throw new BizException(4004, validationResult.getFirstError());
    }

    // 3. 验证邮箱验证码
    boolean codeValid = verificationCodeService.verifyCode(
        dto.getEmail(), dto.getEmailCode(), VerificationCodeServiceImpl.TYPE_REGISTER);
    if (!codeValid) {
      throw new BizException(4010, "验证码无效或已过期");
    }

    // 4. 检查账号唯一性
    LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(User::getAccount, dto.getAccount());
    User exist = userMapper.selectOne(wrapper);
    if (exist != null) {
      throw new BizException(4003, "账号已存在");
    }

    // 5. 检查邮箱唯一性
    LambdaQueryWrapper<User> emailWrapper = new LambdaQueryWrapper<>();
    emailWrapper.eq(User::getEmail, dto.getEmail());
    Long emailCount = userMapper.selectCount(emailWrapper);
    if (emailCount > 0) {
      throw new BizException(4012, "该邮箱已被注册");
    }

    // 6. 创建陵园管理员用户（待审批状态）
    User user = new User();
    user.setAccount(dto.getAccount());
    user.setPassword(encoder.encode(dto.getPassword()));
    user.setEmail(dto.getEmail());
    user.setPhone(dto.getContactPhone());
    user.setRole(4); // 陵园管理员角色
    user.setStatus(0); // 待审批

    int rows = userMapper.insert(user);
    if (rows != 1) {
      throw new BizException(5001, "注册失败，请稍后重试");
    }

    // 7. 创建陵园（待审批状态）
    Branch branch = new Branch();
    branch.setName(dto.getBranchName());
    branch.setAddress(dto.getAddress());
    branch.setRegion(dto.getRegion());
    branch.setRegulation(dto.getRegulation());
    branch.setTombstoneCount(dto.getTombstoneCount());
    branch.setContactPhone(dto.getContactPhone());
    branch.setContactPerson(dto.getContactPerson());
    branch.setManagerId(user.getId());
    branch.setStatus(0); // 待审批

    branchMapper.insert(branch);

    // 8. 关联用户和陵园
    user.setBranchId(branch.getId());
    userMapper.updateById(user);

    // 9. 创建用户-陵园-角色关联
    UserBranchRole ubr = new UserBranchRole();
    ubr.setUserId(user.getId());
    ubr.setBranchId(branch.getId());
    ubr.setRoleId(4);
    userBranchRoleMapper.insert(ubr);

    // 10. 使用验证码
    verificationCodeService.useCode(dto.getEmail(), dto.getEmailCode(), 
        VerificationCodeServiceImpl.TYPE_REGISTER);

    // 11. 记录初始密码
    savePasswordHistory(user.getId(), user.getPassword());
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void registerSalesperson(SalespersonRegisterDTO dto) {
    // 1. 校验密码一致性
    if (!dto.getPassword().equals(dto.getConfirmPassword())) {
      throw new BizException(4005, "新密码与确认密码不一致");
    }

    // 2. 校验密码强度
    PasswordValidator.ValidationResult validationResult = PasswordValidator.validate(
        dto.getPassword(), dto.getAccount());
    if (!validationResult.isValid()) {
      throw new BizException(4004, validationResult.getFirstError());
    }

    // 3. 验证邮箱验证码
    boolean codeValid = verificationCodeService.verifyCode(
        dto.getEmail(), dto.getEmailCode(), VerificationCodeServiceImpl.TYPE_REGISTER);
    if (!codeValid) {
      throw new BizException(4010, "验证码无效或已过期");
    }

    // 4. 验证邀请码（销售员）
    String inviteCodeBase = validateInviteCode(dto.getInviteCode(), 3);
    if (inviteCodeBase == null) {
      throw new BizException(4014, "邀请码无效");
    }

    // 5. 检查陵园是否存在
    Branch branch = branchMapper.selectById(dto.getBranchId());
    if (branch == null) {
      throw new BizException(4017, "陵园不存在");
    }
    if (branch.getStatus() != 1) {
      throw new BizException(4018, "该陵园尚未审批通过");
    }

    // 6. 检查账号唯一性
    LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(User::getAccount, dto.getAccount());
    User exist = userMapper.selectOne(wrapper);
    if (exist != null) {
      throw new BizException(4003, "账号已存在");
    }

    // 7. 检查邮箱唯一性
    LambdaQueryWrapper<User> emailWrapper = new LambdaQueryWrapper<>();
    emailWrapper.eq(User::getEmail, dto.getEmail());
    Long emailCount = userMapper.selectCount(emailWrapper);
    if (emailCount > 0) {
      throw new BizException(4012, "该邮箱已被注册");
    }

    // 8. 创建销售员用户
    User user = new User();
    user.setAccount(dto.getAccount());
    user.setPassword(encoder.encode(dto.getPassword()));
    user.setEmail(dto.getEmail());
    user.setRole(3); // 销售员角色
    user.setBranchId(dto.getBranchId()); // 绑定陵园
    user.setStatus(1); // 已审批（销售员注册即生效）

    int rows = userMapper.insert(user);
    if (rows != 1) {
      throw new BizException(5001, "注册失败，请稍后重试");
    }

    // 9. 创建用户-陵园-角色关联
    UserBranchRole ubr = new UserBranchRole();
    ubr.setUserId(user.getId());
    ubr.setBranchId(dto.getBranchId());
    ubr.setRoleId(3);
    userBranchRoleMapper.insert(ubr);

    // 10. 使用验证码和邀请码
    verificationCodeService.useCode(dto.getEmail(), dto.getEmailCode(), 
        VerificationCodeServiceImpl.TYPE_REGISTER);
    
    UsedInviteCode used = new UsedInviteCode();
    used.setCode(inviteCodeBase);
    usedInviteCodeMapper.insert(used);

    // 11. 记录初始密码
    savePasswordHistory(user.getId(), user.getPassword());
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void updateProfile(Long userId, UpdateProfileDTO dto) {
    User user = userMapper.selectById(userId);
    if (user == null) {
      throw new BizException(4006, "用户不存在");
    }

    // 更新邮箱（如果提供且与当前不同）
    if (dto.getEmail() != null && !dto.getEmail().equals(user.getEmail())) {
      // 检查新邮箱是否已被使用
      LambdaQueryWrapper<User> emailWrapper = new LambdaQueryWrapper<>();
      emailWrapper.eq(User::getEmail, dto.getEmail()).ne(User::getId, userId);
      Long emailCount = userMapper.selectCount(emailWrapper);
      if (emailCount > 0) {
        throw new BizException(4012, "该邮箱已被注册");
      }
      user.setEmail(dto.getEmail());
    }

    // 更新手机号（如果提供）
    if (dto.getPhone() != null) {
      user.setPhone(dto.getPhone());
    }

    // 更新语言/地区（如果提供）
    if (dto.getLocale() != null) {
      user.setLocale(dto.getLocale());
    }

    // 更新头像URL（如果提供）
    if (dto.getAvatarUrl() != null) {
      user.setAvatarUrl(dto.getAvatarUrl());
    }

    int rows = userMapper.updateById(user);
    if (rows != 1) {
      throw new BizException(5003, "更新个人信息失败，请稍后重试");
    }
  }
}
