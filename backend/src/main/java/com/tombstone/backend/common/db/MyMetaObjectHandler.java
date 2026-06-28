package com.tombstone.backend.common.db;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import java.time.OffsetDateTime;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

/**
 * 自动为含有 FieldFill 标注的时间字段填充值，避免数据库未设默认值导致插入失败。
 */
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

  @Override
  public void insertFill(MetaObject metaObject) {
    OffsetDateTime nowOffset = OffsetDateTime.now();

    // 为 createTime / updateTime 在插入时自动填充（实体属性名）
    this.strictInsertFill(metaObject, "createTime", OffsetDateTime.class, nowOffset);
    this.strictInsertFill(metaObject, "updateTime", OffsetDateTime.class, nowOffset);
  }

  @Override
  public void updateFill(MetaObject metaObject) {
    OffsetDateTime nowOffset = OffsetDateTime.now();

    // 为 updateTime 在更新时自动填充（实体属性名）
    // 使用 setFieldValByName 强制覆盖，因为 strictUpdateFill 如果字段已有值（如从DB查询出来的对象）则不会更新
    this.setFieldValByName("updateTime", nowOffset, metaObject);
  }
}