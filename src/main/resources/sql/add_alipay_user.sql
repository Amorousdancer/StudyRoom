-- 模拟支付宝用户表（在已有数据库上执行此迁移脚本）
-- 新部署请使用 database_init.sql，已包含此表
--
-- 规则：用户手机号即为支付宝账号，注册时自动创建
-- 所有测试账户支付密码均为 123456

USE studyroom;

CREATE TABLE IF NOT EXISTS alipay_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '模拟支付宝用户ID',
    account VARCHAR(50) UNIQUE NOT NULL COMMENT '支付宝账号（=用户手机号）',
    payment_password VARCHAR(255) NOT NULL COMMENT '支付密码（BCrypt加密）',
    balance DECIMAL(10,2) DEFAULT 0.00 COMMENT '余额',
    nickname VARCHAR(50) COMMENT '昵称',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='模拟支付宝用户表';

CREATE INDEX idx_alipay_user_account ON alipay_user(account);
CREATE INDEX idx_alipay_user_status ON alipay_user(status);

-- 为已存在的用户自动创建对应的支付宝账户（支付密码 123456）
-- 注意：如果用户没有手机号则跳过
INSERT INTO alipay_user (account, payment_password, balance, nickname, status)
SELECT phone, '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 1000.00, nickname, 1
FROM user
WHERE phone IS NOT NULL AND phone != ''
ON DUPLICATE KEY UPDATE balance = VALUES(balance);
