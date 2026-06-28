package com.tombstone.backend.module.design.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tombstone.backend.common.exception.BizException;
import com.tombstone.backend.module.design.dto.DesignDTO;
import com.tombstone.backend.module.design.dto.DesignUpdateDTO;
import com.tombstone.backend.module.design.entity.Design;
import com.tombstone.backend.module.design.mapper.DesignMapper;
import com.tombstone.backend.module.design.service.DesignService;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tombstone.backend.module.userbranchrole.mapper.UserBranchRoleMapper;
import com.tombstone.backend.module.userbranchrole.entity.UserBranchRole;
import com.tombstone.backend.module.user.mapper.UserMapper;
import com.tombstone.backend.module.user.entity.User;
import java.util.stream.Collectors;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 这个类是：
 *
 * @author: song sing
 * @date: 2025/11/23
 * @version: 1.0
 */

@Service
@RequiredArgsConstructor
public class DesignServiceImpl implements DesignService {

  private final DesignMapper designMapper;
  private final UserBranchRoleMapper userBranchRoleMapper;
  private final UserMapper userMapper;
  private final ObjectMapper objectMapper;

  @Override
  @Transactional(rollbackFor = Exception.class)
  public Long saveDesign(DesignDTO dto) {
    // 0. 查重：同一个 creatorId + name 视为重复设计
    Long duplicateCount =
        designMapper.selectCount(
            new LambdaQueryWrapper<Design>()
                .eq(Design::getCreatorId, dto.getCreatorId())
                .eq(Design::getName, dto.getName()));
    if (duplicateCount != null && duplicateCount > 0) {
      throw new BizException(5002, "该用户下已存在同名设计");
    }

    // 1. 创建设计对象
    Design design = new Design();
    design.setName(dto.getName());
    design.setCreatorId(dto.getCreatorId());
    design.setStatus(dto.getStatus() != null ? dto.getStatus() : "draft");
    design.setConfig(dto.getConfig());
    design.setIsTemplate(dto.getIsTemplate() != null ? dto.getIsTemplate() : false);

    // createdAt / updatedAt 自动由 MyBatis-Plus 填充，不用手动设置

    // 2. 入库
    int rows = designMapper.insert(design);
    if (rows != 1) {
      throw new BizException(5001, "保存设计失败，请稍后重试");
    }

    return design.getId();
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void deleteDesign(Long id) {
    int rows = designMapper.deleteById(id);
    if (rows != 1) {
      throw new BizException(5003, "要删除的设计不存在");
    }
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void updateDesign(DesignUpdateDTO dto) {
    Design existing = designMapper.selectById(dto.getId());
    if (existing == null) {
      throw new BizException(5004, "要更新的设计不存在");
    }

    // 按需更新字段（仅当前端传了非空值时才更新）
    if (dto.getName() != null) {
      existing.setName(dto.getName());
    }
    if (dto.getStatus() != null) {
      existing.setStatus(dto.getStatus());
    }
    if (dto.getConfig() != null) {
      existing.setConfig(dto.getConfig());
    }
    if (dto.getIsTemplate() != null) {
      existing.setIsTemplate(dto.getIsTemplate());
    }

    int rows = designMapper.updateById(existing);
    if (rows != 1) {
      throw new BizException(5005, "更新设计失败，请稍后重试");
    }
  }

  @Override
  public Design getDesignById(Long id) {
    Design design = designMapper.selectById(id);
    if (design == null) {
      throw new BizException(5006, "设计不存在");
    }
    return design;
  }

  @Override
  public List<Design> listDesigns(Long creatorId, Long currentUserId, Boolean isTemplate) {
    if (currentUserId == null) {
      throw new BizException(4001, "未登录用户无法查看设计列表");
    }

    // 获取当前用户角色
    User currentUser = userMapper.selectById(currentUserId);
    if (currentUser == null) {
      throw new BizException(4001, "当前用户不存在");
    }
    Integer role = currentUser.getRole();

    LambdaQueryWrapper<Design> wrapper = new LambdaQueryWrapper<>();
    // 列表查询返回必要字段，包括 config 以便提取缩略图
    wrapper.select(
        Design::getId,
        Design::getName,
        Design::getCreatorId,
        Design::getStatus,
       
        Design::getCreateTime,
        Design::getUpdateTime,
        Design::getIsTemplate
    );

    List<Design> resultList;

    // 如果查询的是模板，所有登录用户可见
    if (Boolean.TRUE.equals(isTemplate)) {
      wrapper.eq(Design::getIsTemplate, true);
      if (creatorId != null) {
        wrapper.eq(Design::getCreatorId, creatorId);
      }
      wrapper.orderByDesc(Design::getCreateTime);
      resultList = designMapper.selectList(wrapper);
    } else {
      // 查询普通设计（非模板） - 需要显示缩略图，所以要查 config
      // 重新构造 wrapper 包含 config
      wrapper = new LambdaQueryWrapper<>();
      wrapper.select(
          Design::getId,
          Design::getName,
          Design::getCreatorId,
          Design::getStatus,
          Design::getConfig, // 普通设计查询 config
          Design::getCreateTime,
          Design::getUpdateTime,
          Design::getIsTemplate
      );
      wrapper.eq(Design::getIsTemplate, false);

      // 权限逻辑控制
      if (role == 1) { 
        // 1. 普通客户：只能看自己的
        wrapper.eq(Design::getCreatorId, currentUserId);
      } else if (role == 3) { 
        // 2. 销售员：看自己名下的客户 + 自己的
        // 查找该销售员管理的所有客户ID
        // 1. 获取销售员绑定的所有分支
        List<UserBranchRole> salesRoles = userBranchRoleMapper.selectList(
            new LambdaQueryWrapper<UserBranchRole>()
                .eq(UserBranchRole::getUserId, currentUserId)
                .eq(UserBranchRole::getRoleId, 3) // 3=销售员
        );
        
        if (salesRoles.isEmpty()) {
            // 如果没有绑定分支，只能看自己的
            wrapper.eq(Design::getCreatorId, currentUserId);
        } else {
            List<Long> branchIds = salesRoles.stream().map(UserBranchRole::getBranchId).collect(Collectors.toList());
            
            // 2. 获取这些分支下的所有普通用户(Role=1)
            List<UserBranchRole> customerRoles = userBranchRoleMapper.selectList(
                new LambdaQueryWrapper<UserBranchRole>()
                    .in(UserBranchRole::getBranchId, branchIds)
                    .eq(UserBranchRole::getRoleId, 1) // 1=普通用户
            );
            
            Set<Long> visibleUserIds = customerRoles.stream().map(UserBranchRole::getUserId).collect(Collectors.toSet());
            // 加上自己
            visibleUserIds.add(currentUserId);
            
            // 3. 如果前端传了 creatorId，且在可见范围内，则过滤；否则显示所有可见的
            if (creatorId != null) {
                if (visibleUserIds.contains(creatorId)) {
                    wrapper.eq(Design::getCreatorId, creatorId);
                } else {
                    // 查了无权查看的用户，返回空
                    return List.of();
                }
            } else {
                wrapper.in(Design::getCreatorId, visibleUserIds);
            }
        }
      } else {
        // 3. 管理员/超级用户等：
        if (creatorId != null) {
          wrapper.eq(Design::getCreatorId, creatorId);
        }
        // 否则查看所有
      }

      wrapper.orderByDesc(Design::getCreateTime);
      resultList = designMapper.selectList(wrapper);
    }

    // 处理结果：对于非模板（查询了config的），提取缩略图并清空config以减少网络传输量
    if (resultList != null && !resultList.isEmpty() && !Boolean.TRUE.equals(isTemplate)) {
        for (Design design : resultList) {
            if (design.getConfig() != null) {
                try {
                    com.fasterxml.jackson.databind.JsonNode node = objectMapper.readTree(design.getConfig());
                    if (node.has("thumbnail")) {
                        design.setThumbnail(node.get("thumbnail").asText());
                    }
                } catch (Exception e) {
                    // ignore parse error, keep config as is or log it
                }
                // Clear config to avoid sending large data (Base64 images etc.)
                design.setConfig(null);
            }
        }
    }

    return resultList;
  }
}
