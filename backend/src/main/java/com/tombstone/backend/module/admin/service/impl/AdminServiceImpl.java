package com.tombstone.backend.module.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tombstone.backend.common.exception.BizException;
import com.tombstone.backend.module.admin.dto.UserManageDTO;
import com.tombstone.backend.module.admin.service.AdminService;
import com.tombstone.backend.module.order.dto.OrderQueryDTO;
import com.tombstone.backend.module.branch.entity.Branch;
import com.tombstone.backend.module.branch.mapper.BranchMapper;
import com.tombstone.backend.module.branch.service.BranchService;
import com.tombstone.backend.module.design.entity.Design;
import com.tombstone.backend.module.design.mapper.DesignMapper;
import com.tombstone.backend.module.message.entity.Message;
import com.tombstone.backend.module.message.mapper.MessageMapper;
import com.tombstone.backend.module.order.entity.Order;
import com.tombstone.backend.module.order.mapper.OrderMapper;
import com.tombstone.backend.module.order.service.OrderService;
import com.tombstone.backend.module.pattern.entity.Pattern;
import com.tombstone.backend.module.pattern.mapper.PatternMapper;
import com.tombstone.backend.module.patternbranch.entity.PatternBranch;
import com.tombstone.backend.module.patternbranch.mapper.PatternBranchMapper;
import com.tombstone.backend.common.util.PasswordValidator;
import com.tombstone.backend.module.user.entity.PasswordHistory;
import com.tombstone.backend.module.user.entity.User;
import com.tombstone.backend.module.user.mapper.PasswordHistoryMapper;
import com.tombstone.backend.module.user.mapper.UserMapper;
import com.tombstone.backend.module.userbranchrole.entity.UserBranchRole;
import com.tombstone.backend.module.userbranchrole.mapper.UserBranchRoleMapper;
import java.util.List;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 管理员服务实现类
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

  private final UserMapper userMapper;
  private final OrderMapper orderMapper;
  private final PatternMapper patternMapper;
  private final PatternBranchMapper patternBranchMapper;
  private final OrderService orderService;
  private final PasswordHistoryMapper passwordHistoryMapper;
  private final UserBranchRoleMapper userBranchRoleMapper;
  private final DesignMapper designMapper;
  private final MessageMapper messageMapper;
  private final BranchService branchService;
  private final BranchMapper branchMapper;
  private final ObjectMapper objectMapper;
  private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

  // ========== 用户管理 ==========

  @Override
  @Transactional(rollbackFor = Exception.class)
  public Long createUser(UserManageDTO dto) {
    // 检查账号是否已存在
    Long count = userMapper.selectCount(
        new LambdaQueryWrapper<User>()
            .eq(User::getAccount, dto.getAccount())
    );
    if (count > 0) {
      throw new BizException(10001, "账号已存在");
    }

    // 密码校验
    if (StringUtils.hasText(dto.getPassword())) {
      PasswordValidator.ValidationResult validationResult = PasswordValidator.validate(
          dto.getPassword(), dto.getAccount());
      if (!validationResult.isValid()) {
        throw new BizException(10007, validationResult.getFirstError());
      }
    }

    User user = new User();
    user.setAccount(dto.getAccount());
    if (StringUtils.hasText(dto.getPassword())) {
      user.setPassword(encoder.encode(dto.getPassword()));
    }
    user.setEmail(dto.getEmail());
    user.setPhone(dto.getPhone());
    user.setLocale(dto.getLocale());
    user.setRole(dto.getRole() != null ? dto.getRole() : 1); // 默认为普通用户

    int rows = userMapper.insert(user);
    if (rows != 1) {
      throw new BizException(10002, "创建用户失败，请稍后重试");
    }

    // 记录初始密码到历史记录
    if (StringUtils.hasText(dto.getPassword())) {
      PasswordHistory history = new PasswordHistory();
      history.setUserId(user.getId());
      history.setPasswordHash(user.getPassword());
      passwordHistoryMapper.insert(history);
    }

    return user.getId();
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void updateUser(UserManageDTO dto) {
    if (dto.getId() == null) {
      throw new BizException(10003, "用户ID不能为空");
    }

    User user = userMapper.selectById(dto.getId());
    if (user == null) {
      throw new BizException(10004, "要更新的用户不存在");
    }

    // 如果账号变更，检查新账号是否已存在
    if (StringUtils.hasText(dto.getAccount()) && !dto.getAccount().equals(user.getAccount())) {
      Long count = userMapper.selectCount(
          new LambdaQueryWrapper<User>()
              .eq(User::getAccount, dto.getAccount())
      );
      if (count > 0) {
        throw new BizException(10001, "账号已存在");
      }
      user.setAccount(dto.getAccount());
    }

    if (StringUtils.hasText(dto.getPassword())) {
      // 密码校验
      PasswordValidator.ValidationResult validationResult = PasswordValidator.validate(
          dto.getPassword(), user.getAccount());
      if (!validationResult.isValid()) {
        throw new BizException(10007, validationResult.getFirstError());
      }
      
      // 检查新密码是否与旧密码相同
      if (encoder.matches(dto.getPassword(), user.getPassword())) {
        throw new BizException(10008, "新密码不能与旧密码相同");
      }
      
      // 保存当前密码到历史记录
      PasswordHistory history = new PasswordHistory();
      history.setUserId(user.getId());
      history.setPasswordHash(user.getPassword());
      passwordHistoryMapper.insert(history);
      
      // 更新密码
      user.setPassword(encoder.encode(dto.getPassword()));
    }
    if (StringUtils.hasText(dto.getEmail())) {
      user.setEmail(dto.getEmail());
    }
    if (StringUtils.hasText(dto.getPhone())) {
      user.setPhone(dto.getPhone());
    }
    if (StringUtils.hasText(dto.getLocale())) {
      user.setLocale(dto.getLocale());
    }
    if (dto.getRole() != null) {
      user.setRole(dto.getRole());
    }

    int rows = userMapper.updateById(user);
    if (rows != 1) {
      throw new BizException(10005, "更新用户失败，请稍后重试");
    }
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void deleteUser(Long id) {
    User user = userMapper.selectById(id);
    if (user == null) {
      throw new BizException(10006, "要删除的用户不存在");
    }

    // 0. 权限校验：管理员和超级用户不可删除
    if (user.getRole() == 2 || user.getRole() == 5) {
      throw new BizException(10009, "管理员和超级用户不可删除");
    }

    // 如果是陵园管理员 (Role=4)，级联删除其管理的陵园
    if (user.getRole() == 4) {
      LambdaQueryWrapper<Branch> branchWrapper = new LambdaQueryWrapper<>();
      branchWrapper.eq(Branch::getManagerId, id);
      List<Branch> managedBranches = branchMapper.selectList(branchWrapper);
      
      for (Branch branch : managedBranches) {
        // 调用 BranchService 删除陵园，以确保触发陵园删除的级联逻辑（如删除关联的 PatternBranch 等）
        // 如果 BranchService.deleteBranch 没有处理全部级联，可能需要补充
        branchService.deleteBranch(branch.getId());
      }
    }

    // 1. 删除用户分支角色关联
    userBranchRoleMapper.delete(new LambdaQueryWrapper<UserBranchRole>().eq(UserBranchRole::getUserId, id));

    // 2. 删除密码历史记录
    passwordHistoryMapper.delete(new LambdaQueryWrapper<PasswordHistory>().eq(PasswordHistory::getUserId, id));

    // 3. 删除订单
    // 删除作为客户的订单
    orderMapper.delete(new LambdaQueryWrapper<Order>().eq(Order::getCustomerId, id));

    // 删除作为销售的订单 (根据需求：当销售员被删除的时候，所有订单也消失)
    orderMapper.delete(new LambdaQueryWrapper<Order>().eq(Order::getSalespersonId, id));

    // 4. 删除用户创建的设计
    designMapper.delete(new LambdaQueryWrapper<Design>().eq(Design::getCreatorId, id));

    // 5. 删除用户相关消息（发送或接收）
    messageMapper.delete(new LambdaQueryWrapper<Message>()
        .eq(Message::getSenderId, id)
        .or()
        .eq(Message::getReceiverId, id));

    // 6. 删除用户上传的素材（Pattern）
    // 先查找用户上传的所有素材ID
    List<Pattern> userPatterns = patternMapper.selectList(new LambdaQueryWrapper<Pattern>().eq(Pattern::getCreatedBy, id));
    if (!userPatterns.isEmpty()) {
      List<Long> patternIds = userPatterns.stream().map(Pattern::getId).toList();
      
      // 6.1 删除素材与陵园的关联 (PatternBranch)
      patternBranchMapper.delete(new LambdaQueryWrapper<PatternBranch>().in(PatternBranch::getPatternId, patternIds));
      
      // 6.2 删除素材本身
      patternMapper.deleteBatchIds(patternIds);
    }

    // 7. 删除用户
    int rows = userMapper.deleteById(id);
    if (rows != 1) {
      throw new BizException(10006, "要删除的用户不存在");
    }
  }

  @Override
  public List<User> listAllUsers() {
    return userMapper.selectList(null);
  }

  @Override
  public User getUserById(Long id) {
    User user = userMapper.selectById(id);
    if (user == null) {
      throw new BizException(10007, "用户不存在");
    }
    return user;
  }

  // ========== 订单管理 ==========

  @Override
  public List<Order> listAllOrders(OrderQueryDTO queryDTO, Long currentUserId) {
    return orderService.listOrders(queryDTO, currentUserId);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void updateOrderStatus(Long orderId, String status) {
    Order order = orderMapper.selectById(orderId);
    if (order == null) {
      throw new BizException(6004, "订单不存在");
    }
    order.setStatus(status);
    int rows = orderMapper.updateById(order);
    if (rows != 1) {
      throw new BizException(6005, "更新订单状态失败，请稍后重试");
    }
  }

  // ========== 模板管理 ==========

  @Override
  @Transactional(rollbackFor = Exception.class)
  public Long createTemplate(Pattern pattern) {
    int rows = patternMapper.insert(pattern);
    if (rows != 1) {
      throw new BizException(10008, "创建模板失败，请稍后重试");
    }
    return pattern.getId();
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void updateTemplate(Pattern pattern) {
    if (pattern.getId() == null) {
      throw new BizException(10009, "模板ID不能为空");
    }
    int rows = patternMapper.updateById(pattern);
    if (rows != 1) {
      throw new BizException(10010, "更新模板失败，请稍后重试");
    }
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void deleteTemplate(Long id) {
    int rows = patternMapper.deleteById(id);
    if (rows != 1) {
      throw new BizException(10011, "要删除的模板不存在");
    }
  }

  @Override
  public List<Pattern> listAllTemplates() {
    return patternMapper.selectList(null);
  }

  // ========== 邀请码管理 ==========

  @Override
  public String generateInviteCode(String roleType, int days) {
    if (!List.of("admin", "sales", "branch").contains(roleType)) {
      throw new BizException(4000, "无效的角色类型");
    }
    
    try {
      long exp = (System.currentTimeMillis() / 1000) + (days * 86400L);
      ObjectNode node = objectMapper.createObjectNode();
      node.put("exp", exp);
      node.put("k", roleType);
      // 添加随机串，与前端保持一致
      node.put("n", java.util.UUID.randomUUID().toString().substring(0, 6));
      
      String json = objectMapper.writeValueAsString(node);
      String base = Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
      
      // 计算签名
      long h = 0L;
      for (int i = 0; i < base.length(); i++) {
        h = (h * 31 + (int) base.charAt(i)) & 0xffffffffL;
      }
      String sig = Long.toHexString(h);
      
      return base + "." + sig;
    } catch (Exception e) {
      throw new BizException(5000, "生成邀请码失败");
    }
  }
}

