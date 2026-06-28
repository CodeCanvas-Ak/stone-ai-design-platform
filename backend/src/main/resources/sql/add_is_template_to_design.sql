-- 添加 is_template 字段到 design 表
ALTER TABLE design ADD COLUMN IF NOT EXISTS is_template BOOLEAN DEFAULT FALSE;
CREATE INDEX IF NOT EXISTS idx_design_is_template ON design(is_template);

COMMENT ON COLUMN design.is_template IS '是否为设计模板';
