-- 密码历史记录表建表语句
-- 表名：password_history

CREATE TABLE IF NOT EXISTS password_history (
    id BIGINT PRIMARY KEY,                  -- ID（雪花算法生成）
    user_id BIGINT NOT NULL,                -- 用户ID（外键关联 users.id）
    password_hash VARCHAR(255) NOT NULL,    -- 密码哈希值（BCrypt加密后的密码）
    create_time TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP  -- 创建时间（密码使用时间）
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_password_history_user_id ON password_history(user_id);
CREATE INDEX IF NOT EXISTS idx_password_history_create_time ON password_history(create_time DESC);

-- 添加注释
COMMENT ON TABLE password_history IS '用户密码历史记录表（用于防止用户使用最近使用过的密码）';
COMMENT ON COLUMN password_history.id IS '主键ID，雪花算法生成';
COMMENT ON COLUMN password_history.user_id IS '用户ID，外键关联 users.id';
COMMENT ON COLUMN password_history.password_hash IS '密码哈希值，BCrypt加密后的密码';
COMMENT ON COLUMN password_history.create_time IS '创建时间，密码使用时间';

