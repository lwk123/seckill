-- 创建秒杀数据库
CREATE DATABASE IF NOT EXISTS seckill_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE seckill_db;

-- 用户表
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username)
);

-- 商品表
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    original_price DECIMAL(10,2),
    stock INT NOT NULL DEFAULT 0,
    image_url VARCHAR(255),
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    status TINYINT DEFAULT 1 COMMENT '1:正常 2:下架 3:删除',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_time (start_time, end_time)
);

-- 秒杀商品表
CREATE TABLE seckill_products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    seckill_price DECIMAL(10,2) NOT NULL,
    stock_count INT NOT NULL,
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP NOT NULL,
    version BIGINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(id),
    INDEX idx_time (start_date, end_date)
);

-- 订单表
CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    order_price DECIMAL(10,2) NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    status TINYINT DEFAULT 1 COMMENT '1:待支付 2:已支付 3:已取消 4:已完成',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    pay_time TIMESTAMP NULL,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (product_id) REFERENCES products(id),
    INDEX idx_user (user_id),
    INDEX idx_status (status)
);

-- 秒杀订单表
CREATE TABLE seckill_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    seckill_id BIGINT NOT NULL,
    order_id BIGINT NOT NULL,
    status TINYINT DEFAULT 1 COMMENT '1:秒杀成功 2:已支付 3:已取消',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (seckill_id) REFERENCES seckill_products(id),
    FOREIGN KEY (order_id) REFERENCES orders(id),
    UNIQUE KEY uk_user_seckill (user_id, seckill_id)
);

-- 风控记录表
CREATE TABLE risk_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    risk_type VARCHAR(50) NOT NULL COMMENT '风险类型:高频请求、恶意抢购等',
    risk_level TINYINT NOT NULL COMMENT '风险等级:1-低 2-中 3-高',
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_risk (user_id, risk_type)
);

-- 插入测试数据
INSERT INTO users (username, password, email, phone) VALUES
('testuser', '$2a$10$rOzJqT7z7UQ7V7V7V7V7V.uV7V7V7V7V7V7V7V7V7V7V7V7V7V7', 'test@example.com', '13800138000');

INSERT INTO products (name, description, price, original_price, stock, image_url) VALUES
('iPhone 15 Pro', '最新款iPhone手机', 7999.00, 8999.00, 1000, '/images/iphone15.jpg'),
('华为Mate 60', '华为旗舰手机', 6999.00, 7999.00, 800, '/images/mate60.jpg'),
('小米14', '性价比旗舰手机', 3999.00, 4299.00, 1500, '/images/xiaomi14.jpg');

INSERT INTO seckill_products (product_id, seckill_price, stock_count, start_date, end_date) VALUES
(1, 6999.00, 100, '2024-01-01 10:00:00', '2024-01-01 12:00:00'),
(2, 5999.00, 80, '2024-01-01 14:00:00', '2024-01-01 16:00:00'),
(3, 3599.00, 120, '2024-01-01 18:00:00', '2024-01-01 20:00:00');