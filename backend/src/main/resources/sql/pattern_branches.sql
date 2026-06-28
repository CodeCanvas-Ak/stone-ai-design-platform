-- 图案分支关联表建表语句（素材陵园权限）
-- 表名：pattern_branches

CREATE TABLE IF NOT EXISTS pattern_branches (
    id BIGINT PRIMARY KEY,                  -- ID（雪花算法生成）
    pattern_id BIGINT NOT NULL,            -- 图案ID（外键关联 pattern.id）
    branch_id BIGINT NOT NULL,              -- 分支ID（外键关联 branches.id）
    UNIQUE(pattern_id, branch_id)          -- 唯一约束，防止重复
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_pattern_branches_pattern_id ON pattern_branches(pattern_id);
CREATE INDEX IF NOT EXISTS idx_pattern_branches_branch_id ON pattern_branches(branch_id);

-- 添加注释
COMMENT ON TABLE pattern_branches IS '图案分支关联表（素材陵园权限）';
COMMENT ON COLUMN pattern_branches.id IS '主键ID，雪花算法生成';
COMMENT ON COLUMN pattern_branches.pattern_id IS '图案ID，外键关联 pattern.id';
COMMENT ON COLUMN pattern_branches.branch_id IS '分支ID，外键关联 branches.id';

