-- 分支表建表语句
-- 表名：branches

CREATE TABLE IF NOT EXISTS branches (
    id BIGINT PRIMARY KEY,                  -- 分支ID（雪花算法生成）
    name VARCHAR(120) NOT NULL,            -- 名称
    region VARCHAR(120),                    -- 地区
    regulation TEXT,                       -- 规则
    manager_id BIGINT,                     -- 管理员ID（外键关联 users.id）
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()  -- 创建时间
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_branches_manager_id ON branches(manager_id);
CREATE INDEX IF NOT EXISTS idx_branches_name ON branches(name);

-- 添加注释
COMMENT ON TABLE branches IS '陵园/分支表';
COMMENT ON COLUMN branches.id IS '分支ID，雪花算法生成';
COMMENT ON COLUMN branches.name IS '分支名称';
COMMENT ON COLUMN branches.region IS '地区';
COMMENT ON COLUMN branches.regulation IS '规则';
COMMENT ON COLUMN branches.manager_id IS '管理员ID，外键关联 users.id';
COMMENT ON COLUMN branches.created_at IS '创建时间';

