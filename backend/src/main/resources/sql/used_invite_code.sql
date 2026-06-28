-- 已使用的邀请码表
-- 表名：used_invite_code

CREATE TABLE IF NOT EXISTS used_invite_code (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(255) NOT NULL,
    user_id BIGINT,
    used_time TIMESTAMPTZ DEFAULT NOW()
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_used_invite_code_code ON used_invite_code(code);

-- 添加注释
COMMENT ON TABLE used_invite_code IS '已使用的邀请码表，用于防止重复使用';
COMMENT ON COLUMN used_invite_code.id IS '主键ID';
COMMENT ON COLUMN used_invite_code.code IS '邀请码（Base64部分）';
COMMENT ON COLUMN used_invite_code.user_id IS '使用者ID';
COMMENT ON COLUMN used_invite_code.used_time IS '使用时间';
