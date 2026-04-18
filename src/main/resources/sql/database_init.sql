-- ============================================
-- 数字化自习室管理系统 - 完整数据库初始化脚本
-- 包含：建表、索引、初始数据
-- 适用于全新部署，一键初始化
-- ============================================

CREATE DATABASE IF NOT EXISTS studyroom CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE studyroom;

-- 1. 用户表
CREATE TABLE IF NOT EXISTS user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码（加密）',
    phone VARCHAR(20) UNIQUE COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像URL',
    gender TINYINT DEFAULT 0 COMMENT '性别：0-未知，1-男，2-女',
    birthday DATE COMMENT '生日',
    balance DECIMAL(10,2) DEFAULT 0.00 COMMENT '账户余额',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    last_login_time TIMESTAMP NULL COMMENT '最后登录时间',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 2. 座位表
CREATE TABLE IF NOT EXISTS seat (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '座位ID',
    seat_number VARCHAR(50) NOT NULL UNIQUE COMMENT '座位编号',
    seat_name VARCHAR(100) NOT NULL COMMENT '座位名称',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '座位状态：0-空闲，1-已占用，2-维护中',
    type TINYINT NOT NULL DEFAULT 0 COMMENT '座位类型：0-普通座位，1-包间，2-讨论区',
    area VARCHAR(50) NOT NULL COMMENT '所属区域',
    description TEXT COMMENT '座位描述',
    price_per_hour DECIMAL(8,2) DEFAULT 0.00 COMMENT '每小时价格',
    is_enabled TINYINT DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='座位表';

-- 3. 套餐表
CREATE TABLE IF NOT EXISTS package (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '套餐ID',
    name VARCHAR(100) NOT NULL COMMENT '套餐名称',
    duration_minutes INT NOT NULL COMMENT '时长（分钟）',
    price DECIMAL(8,2) NOT NULL COMMENT '价格',
    discount DECIMAL(5,2) DEFAULT 1.00 COMMENT '折扣（1.00为原价）',
    description TEXT COMMENT '套餐描述',
    is_enabled TINYINT DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
    sort_order INT DEFAULT 0 COMMENT '排序',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='套餐表';

-- 4. 订单表（含乐观锁version和预约过期时间）
CREATE TABLE IF NOT EXISTS `order` (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '订单ID',
    order_number VARCHAR(50) NOT NULL UNIQUE COMMENT '订单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    seat_id BIGINT NOT NULL COMMENT '座位ID',
    package_id BIGINT NOT NULL COMMENT '套餐ID',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    paid_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '已支付金额',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '订单状态：0-待支付，1-已支付，2-使用中，3-已完成，4-已取消，5-已退款',
    payment_method TINYINT COMMENT '支付方式：1-微信，2-支付宝，3-余额',
    payment_time TIMESTAMP NULL COMMENT '支付时间',
    start_time TIMESTAMP NULL COMMENT '开始使用时间',
    end_time TIMESTAMP NULL COMMENT '结束时间',
    actual_end_time TIMESTAMP NULL COMMENT '实际结束时间',
    reservation_expire_time TIMESTAMP NULL COMMENT '预约过期时间（预约时间+15分钟）',
    actual_duration_minutes INT DEFAULT 0 COMMENT '实际使用时长（分钟）',
    refund_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '退款金额',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (seat_id) REFERENCES seat(id),
    FOREIGN KEY (package_id) REFERENCES package(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- 5. 座位使用记录表
CREATE TABLE IF NOT EXISTS seat_usage (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '使用记录ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    seat_id BIGINT NOT NULL COMMENT '座位ID',
    start_time TIMESTAMP NOT NULL COMMENT '开始时间',
    end_time TIMESTAMP COMMENT '结束时间',
    duration_minutes INT COMMENT '实际使用时长（分钟）',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-使用中，2-已结束',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (order_id) REFERENCES `order`(id),
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (seat_id) REFERENCES seat(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='座位使用记录表';

-- 6. 消息通知表
CREATE TABLE IF NOT EXISTS notification (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '通知ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    title VARCHAR(200) NOT NULL COMMENT '通知标题',
    content TEXT NOT NULL COMMENT '通知内容',
    type TINYINT NOT NULL DEFAULT 1 COMMENT '通知类型：1-系统通知，2-时长提醒，3-座位到期，4-订单通知',
    is_read TINYINT DEFAULT 0 COMMENT '是否已读：0-未读，1-已读',
    send_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    read_time TIMESTAMP NULL COMMENT '阅读时间',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (user_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息通知表';

-- 7. 管理员表
CREATE TABLE IF NOT EXISTS admin (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '管理员ID',
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码（加密）',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    role TINYINT DEFAULT 1 COMMENT '角色：1-普通管理员，2-超级管理员',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    last_login_time TIMESTAMP NULL COMMENT '最后登录时间',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员表';

-- 8. 系统配置表
CREATE TABLE IF NOT EXISTS system_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '配置ID',
    config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    config_value TEXT COMMENT '配置值',
    description VARCHAR(255) COMMENT '配置描述',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- 9. 操作日志表（含user_agent列）
CREATE TABLE IF NOT EXISTS operation_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
    user_id BIGINT COMMENT '用户ID',
    admin_id BIGINT COMMENT '管理员ID',
    operation VARCHAR(100) NOT NULL COMMENT '操作类型',
    description TEXT COMMENT '操作描述',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    user_agent VARCHAR(500) COMMENT '用户代理信息',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- ============================================
-- 索引
-- ============================================

-- 用户表索引
CREATE INDEX idx_user_username ON user(username);
CREATE INDEX idx_user_phone ON user(phone);
CREATE INDEX idx_user_status ON user(status);

-- 座位表索引
CREATE INDEX idx_seat_number ON seat(seat_number);
CREATE INDEX idx_seat_status ON seat(status);
CREATE INDEX idx_seat_area ON seat(area);
CREATE INDEX idx_seat_type ON seat(type);
CREATE INDEX idx_seat_enabled ON seat(is_enabled);

-- 套餐表索引
CREATE INDEX idx_package_enabled ON package(is_enabled);
CREATE INDEX idx_package_sort ON package(sort_order);

-- 订单表索引
CREATE INDEX idx_order_number ON `order`(order_number);
CREATE INDEX idx_order_user_id ON `order`(user_id);
CREATE INDEX idx_order_seat_id ON `order`(seat_id);
CREATE INDEX idx_order_status ON `order`(status);
CREATE INDEX idx_order_create_time ON `order`(create_time);
CREATE INDEX idx_order_version ON `order`(id, version);
CREATE INDEX idx_reservation_expire_time ON `order`(reservation_expire_time);

-- 座位使用记录表索引
CREATE INDEX idx_seat_usage_order_id ON seat_usage(order_id);
CREATE INDEX idx_seat_usage_user_id ON seat_usage(user_id);
CREATE INDEX idx_seat_usage_seat_id ON seat_usage(seat_id);
CREATE INDEX idx_seat_usage_status ON seat_usage(status);

-- 消息通知表索引
CREATE INDEX idx_notification_user_id ON notification(user_id);
CREATE INDEX idx_notification_type ON notification(type);
CREATE INDEX idx_notification_is_read ON notification(is_read);

-- 管理员表索引
CREATE INDEX idx_admin_username ON admin(username);
CREATE INDEX idx_admin_status ON admin(status);

-- 操作日志表索引
CREATE INDEX idx_operation_log_user_id ON operation_log(user_id);
CREATE INDEX idx_operation_log_admin_id ON operation_log(admin_id);
CREATE INDEX idx_operation_log_create_time ON operation_log(create_time);

-- ============================================
-- 初始数据
-- ============================================

-- 管理员账号（密码均为 123456，BCrypt 加密）
INSERT INTO admin (username, password, real_name, phone, email, role, status, create_time)
VALUES (
    'superadmin',
    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi',
    '超级管理员',
    '13800138000',
    'superadmin@example.com',
    2, 1, NOW()
)
ON DUPLICATE KEY UPDATE
    password = VALUES(password),
    real_name = VALUES(real_name),
    role = VALUES(role),
    status = VALUES(status);

INSERT INTO admin (username, password, real_name, phone, email, role, status, create_time)
VALUES (
    'admin',
    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi',
    '普通管理员',
    '13800138001',
    'admin@example.com',
    1, 1, NOW()
)
ON DUPLICATE KEY UPDATE
    password = VALUES(password),
    real_name = VALUES(real_name),
    role = VALUES(role),
    status = VALUES(status);

-- 默认套餐
INSERT INTO package (name, duration_minutes, price, description, sort_order) VALUES
('体验卡', 60, 6.00, '1小时体验，低门槛尝试', 1),
('基础卡', 120, 10.00, '2小时基础，日常轻度使用', 2),
('半日卡', 240, 18.00, '4小时半天，高效学习之选', 3),
('标准卡', 360, 25.00, '6小时全天，备考学生首选', 4),
('全日卡', 600, 38.00, '10小时深度学习，极致性价比', 5);

-- 系统配置
INSERT INTO system_config (config_key, config_value, description) VALUES
('system_name', '数字化自习室管理系统', '系统名称'),
('auto_release_minutes', '5', '超时自动释放时间（分钟）'),
('warning_minutes', '10', '时长不足提醒时间（分钟）'),
('max_booking_hours', '24', '最大预约时长（小时）');

-- 10. 模拟支付宝用户表
CREATE TABLE IF NOT EXISTS alipay_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '模拟支付宝用户ID',
    account VARCHAR(50) UNIQUE NOT NULL COMMENT '支付宝账号',
    payment_password VARCHAR(255) NOT NULL COMMENT '支付密码（BCrypt加密）',
    balance DECIMAL(10,2) DEFAULT 0.00 COMMENT '余额',
    nickname VARCHAR(50) COMMENT '昵称',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='模拟支付宝用户表';

-- 模拟支付宝用户索引
CREATE INDEX idx_alipay_user_account ON alipay_user(account);
CREATE INDEX idx_alipay_user_status ON alipay_user(status);

-- 模拟支付宝测试用户（支付密码均为 123456，账号=手机号）
-- 注意：实际用户的支付宝账户会在注册时自动创建（account=手机号）
-- 以下为手动测试数据，请替换为实际注册用户的手机号
INSERT INTO alipay_user (account, payment_password, balance, nickname, status) VALUES
('13800138000', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 1000.00, '测试用户1', 1),
('13800138001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 500.00, '测试用户2', 1);
