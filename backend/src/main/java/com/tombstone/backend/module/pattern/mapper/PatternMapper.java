package com.tombstone.backend.module.pattern.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tombstone.backend.module.pattern.entity.Pattern;
import org.apache.ibatis.annotations.Mapper;

/**
 * 这个类是：
 *
 * @author: eric zhang
 * @date: 2025/11/23
 * @version: 1.0
 */

/**
 * 图案表 Mapper
 * 自动生成 CRUD SQL，无需手写 XML
 */
@Mapper
public interface PatternMapper extends BaseMapper<Pattern> {
  // 如果以后有特别复杂的 SQL 再在这里写自定义方法 + XML
}

