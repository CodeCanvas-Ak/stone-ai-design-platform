-- 用户表添加字段
ALTER TABLE users ADD COLUMN IF NOT EXISTS status INTEGER DEFAULT 1;
ALTER TABLE users ADD COLUMN IF NOT EXISTS branch_id BIGINT;

-- 添加注释
COMMENT ON COLUMN users.status IS '用户状态：0-待审批，1-已审批，2-已拒绝';
COMMENT ON COLUMN users.branch_id IS '绑定陵园ID（销售员和陵园管理员需要）';

-- 陵园表添加字段
ALTER TABLE branches ADD COLUMN IF NOT EXISTS address VARCHAR(255);
ALTER TABLE branches ADD COLUMN IF NOT EXISTS tombstone_count INTEGER;
ALTER TABLE branches ADD COLUMN IF NOT EXISTS contact_phone VARCHAR(20);
ALTER TABLE branches ADD COLUMN IF NOT EXISTS contact_person VARCHAR(50);
ALTER TABLE branches ADD COLUMN IF NOT EXISTS status INTEGER DEFAULT 1;
ALTER TABLE branches ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP;

-- 添加注释
COMMENT ON COLUMN branches.address IS '详细地址';
COMMENT ON COLUMN branches.tombstone_count IS '墓碑数量';
COMMENT ON COLUMN branches.contact_phone IS '联系方式';
COMMENT ON COLUMN branches.contact_person IS '联系人';
COMMENT ON COLUMN branches.status IS '状态：0-待审批，1-已审批，2-已拒绝';

-- 更新现有用户状态（默认已审批）
UPDATE users SET status = 1 WHERE status IS NULL;

-- 更新现有陵园状态（默认已审批）
UPDATE branches SET status = 1 WHERE status IS NULL;

