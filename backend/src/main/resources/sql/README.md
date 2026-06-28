# 数据库建表语句

本目录包含各模块的 PostgreSQL 建表 SQL 语句。

## 使用说明

1. 按照模块顺序执行 SQL 文件
2. 建议先创建基础表（如 users、roles），再创建依赖表（如 orders、branches）

## 文件列表

- `orders.sql` - 订单表建表语句
- `roles.sql` - 角色表建表语句
- `branches.sql` - 分支（陵园）表建表语句
- `user_branch_roles.sql` - 用户分支角色关联表建表语句
- `pattern_branches.sql` - 图案分支关联表建表语句（素材陵园权限）

## 执行顺序

1. 先执行基础表：
   - `users` 表的建表语句（如果还没有创建）
   - `roles.sql` - 创建角色表并插入默认数据
   
2. 再执行依赖表：
   - `branches.sql` - 创建分支表
   - `orders.sql` - 创建订单表
   - `user_branch_roles.sql` - 创建用户分支角色关联表
   - `pattern_branches.sql` - 创建图案分支关联表

## 注意事项

- 大部分表使用雪花算法生成 ID，不需要自增序列（roles表除外，使用SERIAL）
- 时间字段使用 `TIMESTAMPTZ` 类型，支持时区
- 外键关系在应用层维护，数据库层面不强制外键约束（提升性能）
- roles表会自动插入默认的三种角色数据

