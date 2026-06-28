package com.tombstone.backend.module.design.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tombstone.backend.module.design.entity.Design;
import org.apache.ibatis.annotations.Mapper;
/**
 * 这个类是：
 *
 * @author: song sing
 * @date: 2025/11/23 14:30
 * @version: 1.0
 */

/**
 * 设计表 Mapper
 * 自动生成 CRUD SQL，无需手写 XML
 */
@Mapper
public interface DesignMapper extends BaseMapper<Design> {
  // 如果以后有特别复杂的 SQL 再在这里写自定义方法 + XML
}

