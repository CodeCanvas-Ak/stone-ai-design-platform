-- 在 users 表中添加 avatar_url 字段
-- 用于存储用户头像的访问路径（存储在对象存储中的 URL）

ALTER TABLE users ADD COLUMN IF NOT EXISTS avatar_url VARCHAR(512) DEFAULT NULL;

-- 添加注释说明（PostgreSQL 语法）
COMMENT ON COLUMN users.avatar_url IS '用户头像URL，存储在对象存储（OBS/MinIO）中的访问路径';

