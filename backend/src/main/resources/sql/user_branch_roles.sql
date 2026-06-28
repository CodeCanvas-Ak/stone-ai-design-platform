-- 用户分支角色关联表建表语句
-- 表名：user_branch_roles

CREATE TABLE IF NOT EXISTS user_branch_roles (
    id BIGINT PRIMARY KEY,                  -- ID（雪花算法生成）
    user_id BIGINT NOT NULL,               -- 用户ID（外键关联 users.id）
    branch_id BIGINT NOT NULL,             -- 分支ID（外键关联 branches.id）
    role_id INT NOT NULL,                  -- 角色ID（外键关联 roles.id）
    UNIQUE(user_id, branch_id, role_id)    -- 唯一约束，防止重复
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_user_branch_roles_user_id ON user_branch_roles(user_id);
CREATE INDEX IF NOT EXISTS idx_user_branch_roles_branch_id ON user_branch_roles(branch_id);
CREATE INDEX IF NOT EXISTS idx_user_branch_roles_role_id ON user_branch_roles(role_id);

-- 添加注释
COMMENT ON TABLE user_branch_roles IS '用户分支角色关联表（跨分支授权）';
COMMENT ON COLUMN user_branch_roles.id IS '主键ID，雪花算法生成';
COMMENT ON COLUMN user_branch_roles.user_id IS '用户ID，外键关联 users.id';
COMMENT ON COLUMN user_branch_roles.branch_id IS '分支ID，外键关联 branches.id';
COMMENT ON COLUMN user_branch_roles.role_id IS '角色ID，外键关联 roles.id';

