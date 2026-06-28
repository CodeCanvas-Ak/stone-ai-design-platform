-- 消息表建表语句
-- 表名：messages

CREATE TABLE IF NOT EXISTS messages (
    id BIGINT PRIMARY KEY,                 -- 雪花算法生成，非自增
    
    sender_id BIGINT NOT NULL,             -- 发送者ID（外键关联 users.id）
    receiver_id BIGINT NOT NULL,           -- 接收者ID（外键关联 users.id）
    
    content TEXT NOT NULL,                 -- 消息内容
    type VARCHAR(20) NOT NULL DEFAULT 'user_request',  -- 消息类型：user_request / sales_response / system_notice
    status VARCHAR(10) NOT NULL DEFAULT 'unread',      -- 消息状态：unread / read
    
    related_order_id BIGINT,               -- 关联的订单ID（可选）
    
    create_time TIMESTAMPTZ NOT NULL DEFAULT NOW(),  -- 创建时间
    update_time TIMESTAMPTZ NOT NULL DEFAULT NOW()   -- 更新时间
);

-- 创建索引以提升查询性能
CREATE INDEX IF NOT EXISTS idx_messages_sender_id ON messages(sender_id);
CREATE INDEX IF NOT EXISTS idx_messages_receiver_id ON messages(receiver_id);
CREATE INDEX IF NOT EXISTS idx_messages_status ON messages(status);
CREATE INDEX IF NOT EXISTS idx_messages_create_time ON messages(create_time);
CREATE INDEX IF NOT EXISTS idx_messages_related_order_id ON messages(related_order_id);

-- 添加注释说明
COMMENT ON TABLE messages IS '消息表';
COMMENT ON COLUMN messages.id IS '主键ID，雪花算法生成';
COMMENT ON COLUMN messages.sender_id IS '发送者ID，外键关联 users.id';
COMMENT ON COLUMN messages.receiver_id IS '接收者ID，外键关联 users.id';
COMMENT ON COLUMN messages.content IS '消息内容';
COMMENT ON COLUMN messages.type IS '消息类型：user_request / sales_response / system_notice';
COMMENT ON COLUMN messages.status IS '消息状态：unread / read';
COMMENT ON COLUMN messages.related_order_id IS '关联的订单ID（可选）';

