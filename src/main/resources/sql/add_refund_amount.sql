-- 给已有数据库添加退款金额字段（新安装无需执行，database_init.sql 已包含）
ALTER TABLE `order` ADD COLUMN refund_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '退款金额' AFTER actual_duration_minutes;
