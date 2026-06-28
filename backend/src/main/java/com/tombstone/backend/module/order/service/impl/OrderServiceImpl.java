package com.tombstone.backend.module.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tombstone.backend.common.exception.BizException;
import com.tombstone.backend.module.order.dto.OrderDTO;
import com.tombstone.backend.module.order.dto.OrderQueryDTO;
import com.tombstone.backend.module.order.dto.OrderStatusUpdateDTO;
import com.tombstone.backend.module.order.entity.Order;
import com.tombstone.backend.module.order.mapper.OrderMapper;
import com.tombstone.backend.module.order.service.OrderService;
import com.tombstone.backend.module.user.entity.User;
import com.tombstone.backend.module.user.mapper.UserMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.stream.Collectors;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

import com.tombstone.backend.module.userbranchrole.mapper.UserBranchRoleMapper;
import com.tombstone.backend.module.userbranchrole.entity.UserBranchRole;

/**
 * 订单服务实现类
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

  private final OrderMapper orderMapper;
  private final UserMapper userMapper;
  private final UserBranchRoleMapper userBranchRoleMapper;

  @Override
  @Transactional(rollbackFor = Exception.class)
  public Long saveOrder(OrderDTO dto) {
    Order order;
    
    if (dto.getId() != null) {
      // 更新订单
      order = orderMapper.selectById(dto.getId());
      if (order == null) {
        throw new BizException(6001, "要更新的订单不存在");
      }

      // 检查订单状态，如果是生产中、已完成或已取消，且状态未发生变更，则禁止修改内容
      if ("production".equals(order.getStatus()) || "completed".equals(order.getStatus()) || "cancelled".equals(order.getStatus())) {
        boolean isStatusChanging = dto.getStatus() != null && !dto.getStatus().equals(order.getStatus());
        if (!isStatusChanging) {
          throw new BizException(6009, "订单已进入生产/完成阶段，无法修改订单内容");
        }
      }
    } else {
      // 新建订单
      order = new Order();
      // 新建订单默认状态为草稿
      if (dto.getStatus() == null || dto.getStatus().isEmpty()) {
        order.setStatus("draft");
      }
    }

    // 更新字段
    if (dto.getCustomerId() != null) {
      order.setCustomerId(dto.getCustomerId());
    }
    if (dto.getSalespersonId() != null) {
      order.setSalespersonId(dto.getSalespersonId());
    }
    if (StringUtils.hasText(dto.getContractNo())) {
      order.setContractNo(dto.getContractNo());
    }
    if (StringUtils.hasText(dto.getOrderDate())) {
      order.setOrderDate(dto.getOrderDate());
    }
    if (StringUtils.hasText(dto.getFamilyName())) {
      order.setFamilyName(dto.getFamilyName());
    }
    if (StringUtils.hasText(dto.getCustomerName())) {
      order.setCustomerName(dto.getCustomerName());
    }
    if (StringUtils.hasText(dto.getPhone())) {
      order.setPhone(dto.getPhone());
    }
    if (StringUtils.hasText(dto.getCemetery())) {
      order.setCemetery(dto.getCemetery());
    }
    if (StringUtils.hasText(dto.getGarden())) {
      order.setGarden(dto.getGarden());
    }
    if (StringUtils.hasText(dto.getLot())) {
      order.setLot(dto.getLot());
    }
    if (StringUtils.hasText(dto.getSpace())) {
      order.setSpace(dto.getSpace());
    }
    if (StringUtils.hasText(dto.getRow())) {
      order.setRow(dto.getRow());
    }
    if (StringUtils.hasText(dto.getItems())) {
      order.setItems(dto.getItems());
    }
    if (StringUtils.hasText(dto.getCarvingType())) {
      order.setCarvingType(dto.getCarvingType());
    }
    if (StringUtils.hasText(dto.getLetteringType())) {
      order.setLetteringType(dto.getLetteringType());
    }
    if (dto.getHighlighting() != null) {
      order.setHighlighting(dto.getHighlighting());
    }
    if (StringUtils.hasText(dto.getCameoSize())) {
      order.setCameoSize(dto.getCameoSize());
    }
    if (StringUtils.hasText(dto.getCameoType())) {
      order.setCameoType(dto.getCameoType());
    }
    if (dto.getHasPhoto() != null) {
      order.setHasPhoto(dto.getHasPhoto());
    }
    if (dto.getDesignId() != null) {
      order.setDesignId(dto.getDesignId());
    }
    if (dto.getTotalAmount() != null) {
      order.setTotalAmount(dto.getTotalAmount());
    }
    if (dto.getPaidAmount() != null) {
      order.setPaidAmount(dto.getPaidAmount());
    }
    if (StringUtils.hasText(dto.getStatus())) {
      order.setStatus(dto.getStatus());
    }
    if (dto.getNotes() != null) {
      order.setNotes(dto.getNotes());
    }

    int rows;
    if (dto.getId() != null) {
      rows = orderMapper.updateById(order);
    } else {
      rows = orderMapper.insert(order);
    }

    if (rows != 1) {
      throw new BizException(6002, "保存订单失败，请稍后重试");
    }

    return order.getId();
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void deleteOrder(Long id) {
    int rows = orderMapper.deleteById(id);
    if (rows != 1) {
      throw new BizException(6003, "要删除的订单不存在");
    }
  }

  @Override
  public Order getOrderById(Long id) {
    Order order = orderMapper.selectById(id);
    if (order == null) {
      throw new BizException(6004, "订单不存在");
    }
    return order;
  }

  @Override
  public List<Order> listOrders(OrderQueryDTO queryDTO, Long currentUserId) {
    if (currentUserId == null) {
      throw new BizException(4001, "未登录用户无法查看订单列表");
    }

    // 获取当前登录用户
    User currentUser = userMapper.selectById(currentUserId);
    if (currentUser == null) {
      throw new BizException(4001, "当前用户不存在");
    }
    Integer role = currentUser.getRole();

    LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();

    // 权限控制逻辑
    if (role == 1) { 
        // 普通客户：强制只能查看自己的订单
        // 忽略前端传来的 customerId/salespersonId，强制覆盖
        wrapper.eq(Order::getCustomerId, currentUserId);
    } else if (role == 3) {
        // 销售员：只能查看自己名下的客户的订单
        // 逻辑：找到自己管理的分支 -> 找到分支下的所有客户 -> 筛选这些客户的订单
        // 同时，也可以查看自己作为销售员的订单（虽然通常是一致的）
        
        // 1. 获取销售员绑定的所有分支
        List<UserBranchRole> salesRoles = userBranchRoleMapper.selectList(
            new LambdaQueryWrapper<UserBranchRole>()
                .eq(UserBranchRole::getUserId, currentUserId)
                .eq(UserBranchRole::getRoleId, 3) // 3=销售员
        );
        
        Set<Long> visibleCustomerIds = new HashSet<>();
        if (!salesRoles.isEmpty()) {
             List<Long> branchIds = salesRoles.stream().map(UserBranchRole::getBranchId).collect(Collectors.toList());
             List<UserBranchRole> customerRoles = userBranchRoleMapper.selectList(
                new LambdaQueryWrapper<UserBranchRole>()
                    .in(UserBranchRole::getBranchId, branchIds)
                    .eq(UserBranchRole::getRoleId, 1) // 1=普通用户
             );
             visibleCustomerIds.addAll(customerRoles.stream().map(UserBranchRole::getUserId).collect(Collectors.toSet()));
        }
        // 也可以看自己下的单（如果作为客户）
        visibleCustomerIds.add(currentUserId);
        
        // 应用筛选
        if (queryDTO.getCustomerId() != null) {
            // 如果前端指定了查某个客户，检查权限
            if (visibleCustomerIds.contains(queryDTO.getCustomerId())) {
                wrapper.eq(Order::getCustomerId, queryDTO.getCustomerId());
            } else {
                // 无权查看，返回空
                return List.of();
            }
        } else {
            // 没指定，查所有可见客户的订单
            if (!visibleCustomerIds.isEmpty()) {
                // 或者是该销售员负责的订单（即使客户不在其分支下？通常应该在）
                // 宽松一点：customer_id IN visible OR salesperson_id = current
                wrapper.and(w -> w.in(Order::getCustomerId, visibleCustomerIds)
                                  .or()
                                  .eq(Order::getSalespersonId, currentUserId));
            } else {
                // 没有任何客户，只能看自己作为销售员的单（如果有）
                wrapper.eq(Order::getSalespersonId, currentUserId);
            }
        }
    } else {
        // 管理员/超级用户：可以使用传入的筛选条件
        if (queryDTO.getCustomerId() != null) {
          wrapper.eq(Order::getCustomerId, queryDTO.getCustomerId());
        }
        if (queryDTO.getSalespersonId() != null) {
          wrapper.eq(Order::getSalespersonId, queryDTO.getSalespersonId());
        }
    }

    // 通用筛选条件
    if (StringUtils.hasText(queryDTO.getStatus())) {
      wrapper.eq(Order::getStatus, queryDTO.getStatus());
    }
    if (StringUtils.hasText(queryDTO.getContractNo())) {
      wrapper.like(Order::getContractNo, queryDTO.getContractNo());
    }
    if (StringUtils.hasText(queryDTO.getFamilyName())) {
      wrapper.like(Order::getFamilyName, queryDTO.getFamilyName());
    }
    if (StringUtils.hasText(queryDTO.getCemetery())) {
      wrapper.like(Order::getCemetery, queryDTO.getCemetery());
    }

    wrapper.orderByDesc(Order::getCreateTime);
    List<Order> orders = orderMapper.selectList(wrapper);

    // 批量填充客户和销售员用户名
    if (!orders.isEmpty()) {
      Set<Long> userIds = new HashSet<>();
      orders.forEach(o -> {
        if (o.getCustomerId() != null) userIds.add(o.getCustomerId());
        if (o.getSalespersonId() != null) userIds.add(o.getSalespersonId());
      });

      if (!userIds.isEmpty()) {
        List<User> users = userMapper.selectBatchIds(userIds);
        Map<Long, String> userMap = users.stream()
            .collect(Collectors.toMap(User::getId, User::getAccount));

        orders.forEach(o -> {
          if (o.getCustomerId() != null) {
            o.setCustomerAccount(userMap.get(o.getCustomerId()));
          }
          if (o.getSalespersonId() != null) {
            o.setSalespersonAccount(userMap.get(o.getSalespersonId()));
          }
        });
      }
    }

    return orders;
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void updateOrderStatus(Long orderId, OrderStatusUpdateDTO statusDTO, Long operatorId) {
    Order order = orderMapper.selectById(orderId);
    if (order == null) {
      throw new BizException(6004, "订单不存在");
    }

    String oldStatus = order.getStatus();
    order.setStatus(statusDTO.getStatus());

    int rows = orderMapper.updateById(order);
    if (rows != 1) {
      throw new BizException(6005, "更新订单状态失败，请稍后重试");
    }

    // TODO: 记录操作日志（如果需要）
    // logOrderAction(orderId, 'UPDATE_STATUS', operatorId, 'SALESPERSON', `From ${oldStatus} to ${statusDTO.getStatus()}`);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void submitOrder(Long orderId, Long customerId) {
    Order order = orderMapper.selectById(orderId);
    if (order == null) {
      throw new BizException(6004, "订单不存在");
    }

    // 验证订单属于该客户
    if (order.getCustomerId() == null || !order.getCustomerId().equals(customerId)) {
      throw new BizException(6006, "无权操作此订单");
    }

    // 验证订单状态为草稿
    if (!"draft".equals(order.getStatus())) {
      throw new BizException(6007, "只能提交草稿状态的订单");
    }

    // 自动分配销售员（简单逻辑：选择第一个销售员）
    // TODO: 可以优化为更智能的分配策略
    List<User> salespersons = userMapper.selectList(
        new LambdaQueryWrapper<User>()
            .eq(User::getRole, 2) // 假设角色2是销售员
            .last("LIMIT 1")
    );

    if (!salespersons.isEmpty()) {
      order.setSalespersonId(salespersons.get(0).getId());
    }

    order.setStatus("pending");
    int rows = orderMapper.updateById(order);
    if (rows != 1) {
      throw new BizException(6005, "提交订单失败，请稍后重试");
    }

    // TODO: 记录操作日志
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void sendOrderToSalesperson(Long orderId, Long salespersonId) {
    Order order = orderMapper.selectById(orderId);
    if (order == null) {
      throw new BizException(6004, "订单不存在");
    }

    // 验证销售员存在
    User salesperson = userMapper.selectById(salespersonId);
    if (salesperson == null) {
      throw new BizException(6008, "销售员不存在");
    }

    order.setSalespersonId(salespersonId);
    order.setStatus("pending");
    
    int rows = orderMapper.updateById(order);
    if (rows != 1) {
      throw new BizException(6005, "发送订单失败，请稍后重试");
    }
  }
}

