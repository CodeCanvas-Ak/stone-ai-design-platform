-- 角色表建表语句
-- 表名：roles

CREATE TABLE IF NOT EXISTS roles (
    id SERIAL PRIMARY KEY,                  -- 角色ID（自增）
    name VARCHAR(40) UNIQUE NOT NULL,       -- 角色名称（唯一）
    description TEXT                       -- 角色描述
);

-- 插入默认角色数据
INSERT INTO roles (id, name, description) VALUES
    (1, '普通用户', '普通用户角色'),
    (2, '管理员', '系统管理员角色'),
    (3, '销售员', '销售员角色'),
    (4, '陵园管理员', '陵园管理员角色'),
    (5, '超级用户', '超级用户（仅用于验证码管理，不可注册）')
ON CONFLICT (id) DO NOTHING;

-- 添加注释
COMMENT ON TABLE roles IS '系统角色表';
COMMENT ON COLUMN roles.id IS '角色ID，自增';
COMMENT ON COLUMN roles.name IS '角色名称，唯一';
COMMENT ON COLUMN roles.description IS '角色描述';

