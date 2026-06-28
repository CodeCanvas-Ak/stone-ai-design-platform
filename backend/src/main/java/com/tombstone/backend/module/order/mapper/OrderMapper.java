package com.tombstone.backend.module.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tombstone.backend.module.order.entity.Order;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单表 Mapper
 *
 * @author: system
 * @date: 2025/01/XX
 * @version: 1.0
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {
  // 如果以后有特别复杂的 SQL 再在这里写自定义方法 + XML
}

