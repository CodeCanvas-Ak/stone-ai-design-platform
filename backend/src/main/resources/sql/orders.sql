-- 订单表建表语句
-- 表名：orders

CREATE TABLE IF NOT EXISTS orders (
    id BIGINT PRIMARY KEY,                 -- 雪花算法生成，非自增

    customer_id BIGINT,                    -- 客户ID（外键关联 users.id）
    salesperson_id BIGINT,                  -- 销售员ID（外键关联 users.id）
    
    contract_no VARCHAR(100) NOT NULL,     -- 合同号
    order_date VARCHAR(20),                 -- 订单日期
    
    family_name VARCHAR(100) NOT NULL,     -- 家族姓氏
    customer_name VARCHAR(100),            -- 客户姓名
    phone VARCHAR(40),                     -- 联系电话
    
    -- 位置信息
    cemetery VARCHAR(100),                 -- 陵园
    garden VARCHAR(50),                    -- 园区
    lot VARCHAR(50),                       -- 区域
    space VARCHAR(50),                     -- 墓位
    row VARCHAR(50),                       -- 排号
    
    items TEXT,                            -- 产品明细 JSON（包含 Tablet, Base, Vase, Bench 等）
    
    -- 工艺与刻字
    carving_type VARCHAR(20),              -- 雕刻类型：flat / shaped / other
    lettering_type VARCHAR(20),            -- 刻字工艺：u-sunk / v-sunk / other
    highlighting BOOLEAN DEFAULT FALSE,    -- 是否描金/黑
    
    -- 瓷像
    cameo_size VARCHAR(50),                -- 瓷像尺寸
    cameo_type VARCHAR(20),                 -- 瓷像类型：ceramic / stainless
    has_photo BOOLEAN DEFAULT FALSE,       -- 是否有照片
    
    design_id BIGINT,                      -- 关联的设计ID（外键关联 design.id）
    
    -- 财务
    total_amount DECIMAL(10, 2) NOT NULL DEFAULT 0,  -- 总金额
    paid_amount DECIMAL(10, 2) DEFAULT 0,  -- 已付金额
    
    status VARCHAR(20) NOT NULL DEFAULT 'draft',  -- 订单状态：draft / pending / processing / completed / cancelled
    
    notes TEXT,                            -- 特殊要求/备注
    
    create_time TIMESTAMPTZ NOT NULL DEFAULT NOW(),  -- 创建时间
    update_time TIMESTAMPTZ NOT NULL DEFAULT NOW()   -- 更新时间
);

-- 创建索引以提升查询性能
CREATE INDEX IF NOT EXISTS idx_orders_customer_id ON orders(customer_id);
CREATE INDEX IF NOT EXISTS idx_orders_salesperson_id ON orders(salesperson_id);
CREATE INDEX IF NOT EXISTS idx_orders_status ON orders(status);
CREATE INDEX IF NOT EXISTS idx_orders_contract_no ON orders(contract_no);
CREATE INDEX IF NOT EXISTS idx_orders_design_id ON orders(design_id);
CREATE INDEX IF NOT EXISTS idx_orders_create_time ON orders(create_time);

-- 添加注释说明
COMMENT ON TABLE orders IS '订单表';
COMMENT ON COLUMN orders.id IS '主键ID，雪花算法生成';
COMMENT ON COLUMN orders.customer_id IS '客户ID，外键关联 users.id';
COMMENT ON COLUMN orders.salesperson_id IS '销售员ID，外键关联 users.id';
COMMENT ON COLUMN orders.contract_no IS '合同号';
COMMENT ON COLUMN orders.order_date IS '订单日期';
COMMENT ON COLUMN orders.family_name IS '家族姓氏';
COMMENT ON COLUMN orders.customer_name IS '客户姓名';
COMMENT ON COLUMN orders.phone IS '联系电话';
COMMENT ON COLUMN orders.cemetery IS '陵园';
COMMENT ON COLUMN orders.garden IS '园区';
COMMENT ON COLUMN orders.lot IS '区域';
COMMENT ON COLUMN orders.space IS '墓位';
COMMENT ON COLUMN orders.row IS '排号';
COMMENT ON COLUMN orders.items IS '产品明细 JSON 字符串';
COMMENT ON COLUMN orders.carving_type IS '雕刻类型：flat / shaped / other';
COMMENT ON COLUMN orders.lettering_type IS '刻字工艺：u-sunk / v-sunk / other';
COMMENT ON COLUMN orders.highlighting IS '是否描金/黑';
COMMENT ON COLUMN orders.cameo_size IS '瓷像尺寸';
COMMENT ON COLUMN orders.cameo_type IS '瓷像类型：ceramic / stainless';
COMMENT ON COLUMN orders.has_photo IS '是否有照片';
COMMENT ON COLUMN orders.design_id IS '关联的设计ID，外键关联 design.id';
COMMENT ON COLUMN orders.total_amount IS '总金额';
COMMENT ON COLUMN orders.paid_amount IS '已付金额';
COMMENT ON COLUMN orders.status IS '订单状态：draft / pending / processing / completed / cancelled';
COMMENT ON COLUMN orders.notes IS '特殊要求/备注';
COMMENT ON COLUMN orders.create_time IS '创建时间';
COMMENT ON COLUMN orders.update_time IS '更新时间';

