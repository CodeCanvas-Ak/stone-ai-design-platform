package com.tombstone.backend.module.design.service;

import com.tombstone.backend.module.design.dto.DesignDTO;
import com.tombstone.backend.module.design.dto.DesignUpdateDTO;
import com.tombstone.backend.module.design.entity.Design;
import java.util.List;

/**
 * 这个类是：
 *
 * @author: song sing
 * @date: 2025/11/23
 * @version: 1.0
 */

public interface DesignService {

  /**
   * 保存设计
   *
   * @param dto 前端传来的设计数据
   */
  Long saveDesign(DesignDTO dto);

  /**
   * 删除设计
   *
   * @param id 设计主键ID
   */
  void deleteDesign(Long id);

  /**
   * 更新设计
   *
   * @param dto 前端传来的更新数据
   */
  void updateDesign(DesignUpdateDTO dto);

  /**
   * 根据ID查询设计
   *
   * @param id 设计主键ID
   * @return 设计实体
   */
  Design getDesignById(Long id);

  /**
   * 获取设计列表
   *
   * @param creatorId 创建者ID（可选）
   * @param currentUserId 当前用户ID
   * @param isTemplate 是否为模板（可选）
   * @return 设计列表
   */
  List<Design> listDesigns(Long creatorId, Long currentUserId, Boolean isTemplate);
}
